package com.inkora.app;

import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.text.InputType;
import android.text.format.Formatter;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

/** User-initiated APK updates from a public GitHub Releases repository. */
final class AppUpdater {
    private static final String REPO_PREF = "updates.githubRepository";
    private static final String DEFAULT_REPO = "rripiiu/inkora-releases";
    private static final int MAX_RELEASE_BYTES = 1024 * 1024;
    private static final long MAX_APK_BYTES = 512L * 1024 * 1024;
    private final MainActivity activity;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private volatile boolean closed;
    private boolean handedToInstaller;
    private File verifiedApk;
    private EditText repository;
    private TextView status, notes;
    private ProgressBar progress;
    private android.widget.FrameLayout downloadArea;
    private View check, action, browserAction;
    private LinearLayout body;

    AppUpdater(MainActivity activity) { this.activity = activity; }

    @SuppressWarnings("deprecation")
    static String version(Context context) {
        try { return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException e) { throw new IllegalStateException(e); }
    }

    void show() {
        body = activity.vertical();
        activity.pad(body, 12);
        body.addView(activity.muted(tr("Installed version ", "الإصدار المثبّت ") + version(activity), 14));
        activity.space(body, 12);
        body.addView(activity.label(tr("GitHub Releases repository", "مستودع الإصدارات على GitHub"), 14));
        repository = HigControls.field(activity, activity.design);
        repository.setSingleLine(true);
        repository.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        repository.setHint("owner/repository");
        repository.setText(activity.prefs.getString(REPO_PREF, DEFAULT_REPO));
        body.addView(repository);
        activity.space(body, 12);
        check = activity.button(tr("Check for updates", "تحقّق الآن"), this::checkForUpdate);
        body.addView(check);
        status = activity.muted(tr("Enter the public repository used to publish INKORA APKs.",
            "أدخل المستودع العام الذي تُنشر فيه إصدارات إنكورا."), 14);
        body.addView(status);
        notes = activity.label("", 14);
        notes.setVisibility(View.GONE);
        body.addView(notes);
        progress = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setVisibility(View.GONE);
        body.addView(progress);
        downloadArea=new android.widget.FrameLayout(activity);
        downloadArea.setVisibility(View.GONE);
        body.addView(downloadArea,new LinearLayout.LayoutParams(-1,activity.dp(52)));
        Dialog dialog = activity.dialog().setTitle(tr("App updates", "تحديثات التطبيق")).setView(body).show();
        dialog.setOnDismissListener(d -> {
            closed = true;
            worker.shutdownNow();
            if (!handedToInstaller && verifiedApk != null) verifiedApk.delete();
        });
    }

    private void checkForUpdate() {
        String repo = repository.getText().toString().trim();
        if (!repo.matches("[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9][A-Za-z0-9_.-]{0,99}")) {
            status.setText(tr("Enter a GitHub repository as owner/repository.",
                "أدخل مستودع GitHub بصيغة owner/repository."));
            return;
        }
        activity.prefs.edit().putString(REPO_PREF, repo).apply();
        if (!handedToInstaller && verifiedApk != null) verifiedApk.delete();
        verifiedApk = null;
        handedToInstaller = false;
        setAction(null, null);
        setBrowserAction(null);
        notes.setVisibility(View.GONE);
        busy(true, tr("Checking for updates…", "جارٍ التحقق من التحديثات…"));
        worker.execute(() -> {
            try {
                Release release = fetchRelease(repo);
                post(() -> showRelease(release));
            } catch (Exception e) {
                post(() -> busy(false, tr("Could not check the latest release. Check the repository and connection.",
                    "تعذّر التحقق من أحدث إصدار. تأكّد من المستودع والاتصال.")));
            }
        });
    }

    private void showRelease(Release release) {
        if (compareVersions(release.version, version(activity)) <= 0) {
            busy(false, tr("You already have the latest version.", "لديك أحدث إصدار."));
            return;
        }
        busy(false, tr("Update available ", "تحديث متوفر ") + release.version + " · " +
            Formatter.formatFileSize(activity, release.size));
        if (!release.notes.trim().isEmpty()) {
            notes.setText(release.notes);
            notes.setVisibility(View.VISIBLE);
        }
        setAction(tr("Download update", "تنزيل التحديث"), () -> download(release));
        setBrowserAction(release);
    }

    private void download(Release release) {
        setAction(null, null);
        setBrowserAction(null);
        ((android.view.ViewGroup)progress.getParent()).removeView(progress);
        downloadArea.addView(progress,new android.widget.FrameLayout.LayoutParams(-1,activity.dp(8),android.view.Gravity.CENTER));
        downloadArea.setVisibility(View.VISIBLE);
        busy(true, tr("Downloading update…", "جارٍ تنزيل التحديث…"));
        worker.execute(() -> {
            File partial = null, staged = null;
            boolean downloaded = false;
            try {
                File directory = new File(activity.getCacheDir(), "app-updates");
                if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Cache unavailable");
                File[] old = directory.listFiles();
                long cutoff = System.currentTimeMillis() - 86_400_000L;
                if (old != null) for (File file : old) {
                    if (file.lastModified() < cutoff) file.delete();
                }
                String name = "inkora-" + UUID.randomUUID();
                File temporary = new File(directory, name);
                if (!temporary.mkdir()) throw new IOException("Cache unavailable");
                partial = new File(temporary, "INKORA-" + release.version + ".apk");
                staged = new File(directory, name + ".apk");
                downloadWithFallback(release, partial);
                downloaded = true;
                post(() -> {
                    status.setText(tr("Verifying the APK…", "جارٍ التحقق من ملف التحديث…"));
                    progress.setIndeterminate(true);
                });
                checkPackage(partial, release.version);
                if (closed || !partial.renameTo(staged)) throw new IOException("Cannot stage APK");
                File ready = staged;
                staged = null;
                activity.runOnUiThread(() -> {
                    if (closed) { ready.delete(); return; }
                    verifiedApk = ready;
                    busy(false, tr("Update verified and ready to install.", "تم التحقق من التحديث وهو جاهز للتثبيت."));
                    setAction(tr("Install update", "تثبيت التحديث"), this::install);
                });
            } catch (Exception e) {
                String failure = downloaded ? tr("The APK could not be verified or staged for installation.",
                    "تعذّر التحقق من ملف التحديث أو تجهيزه للتثبيت.") : tr(
                    "The APK download did not complete.", "لم يكتمل تنزيل ملف التحديث.");
                android.util.Log.w("InkoraUpdates", "Update failed: " + e.getClass().getSimpleName()
                    + (e instanceof UpdateFailure ? ": " + e.getMessage() : ""));
                post(() -> {
                    busy(false, failure);
                    setAction(tr("Retry download", "إعادة محاولة التنزيل"), () -> download(release));
                    setBrowserAction(release);
                });
            } finally {
                if (partial != null) {
                    partial.delete();
                    partial.getParentFile().delete();
                }
                if (staged != null) staged.delete();
            }
        });
    }

    private static final class UpdateFailure extends IOException {
        UpdateFailure(String reason) { super(reason); }
    }

    private void downloadWithFallback(Release release, File target) throws Exception {
        try {
            downloadBytes(release, release.url, target);
        } catch (IOException first) {
            if (closed) throw first;
            post(() -> {
                status.setText(tr("Trying the GitHub asset endpoint…", "جارٍ تجربة مسار تنزيل GitHub البديل…"));
                progress.setIndeterminate(true);
            });
            downloadBytes(release, release.assetUrl, target);
        }
    }

    private void downloadBytes(Release release, URL url, File target) throws Exception {
        HttpsURLConnection connection = connect(url, "application/octet-stream");
        String type = connection.getContentType();
        if (type != null && (type.startsWith("application/json") || type.startsWith("text/"))) {
            connection.disconnect();
            throw new UpdateFailure("Unexpected response content type");
        }
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = connection.getInputStream(); FileOutputStream output = new FileOutputStream(target)) {
            byte[] buffer = new byte[65536];
            long total = 0;
            int lastProgress = -1;
            for (int count; (count = input.read(buffer)) != -1;) {
                if (closed) throw new IOException("Cancelled");
                total += count;
                if (total > release.size) throw new UpdateFailure("Unexpected APK size");
                output.write(buffer, 0, count);
                digest.update(buffer, 0, count);
                int percent = (int) (100 * total / release.size);
                if (percent != lastProgress) {
                    lastProgress = percent;
                    long downloadedBytes=total;
                    post(() -> {
                        progress.setIndeterminate(false);
                        progress.setProgress(percent);
                        status.setText(tr("Downloading · ","جارٍ التنزيل · ")+
                            android.text.format.Formatter.formatFileSize(activity,downloadedBytes)+" / "+
                            android.text.format.Formatter.formatFileSize(activity,release.size));
                    });
                }
            }
            if (total != release.size) throw new UpdateFailure("Incomplete APK");
            if (!release.sha256.isEmpty() && !release.sha256.equals(hex(digest.digest()))) {
                throw new UpdateFailure("APK digest mismatch");
            }
        } finally { connection.disconnect(); }
    }

    @SuppressWarnings("deprecation")
    private void checkPackage(File file, String releaseVersion) throws Exception {
        PackageManager manager = activity.getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28 ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES;
        PackageInfo installed = manager.getPackageInfo(activity.getPackageName(), flags);
        PackageInfo apk = manager.getPackageArchiveInfo(file.getAbsolutePath(), flags);
        if (apk == null || !installed.packageName.equals(apk.packageName)
                || !releaseVersion.equals(apk.versionName) || code(apk) <= code(installed)
                || !sameSigners(signers(installed), signers(apk))) {
            throw new UpdateFailure("Unexpected APK package, version or signing certificate");
        }
    }

    @SuppressWarnings("deprecation")
    private static long code(PackageInfo info) {
        return Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
    }

    @SuppressWarnings("deprecation")
    private static Signature[] signers(PackageInfo info) {
        if (Build.VERSION.SDK_INT < 28) return info.signatures;
        return info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners();
    }

    private static boolean sameSigners(Signature[] installed, Signature[] update) {
        return installed != null && installed.length > 0 && update != null
            && installed.length == update.length && Arrays.asList(installed).containsAll(Arrays.asList(update));
    }

    private void install() {
        if (verifiedApk == null || !verifiedApk.isFile()) return;
        try {
            if (!activity.getPackageManager().canRequestPackageInstalls()) {
                status.setText(tr("Allow INKORA to install updates, then return and tap Install update.",
                    "اسمح لإنكورا بتثبيت التحديثات، ثم ارجع واضغط تثبيت التحديث."));
                activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.fromParts("package", activity.getPackageName(), null)));
                return;
            }
            Uri apk = new Uri.Builder().scheme("content").authority(activity.getPackageName() + ".updates")
                .appendPath(verifiedApk.getName()).build();
            Intent intent = new Intent(Intent.ACTION_VIEW).setDataAndType(apk, UpdateApkProvider.TYPE)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            activity.startActivity(intent);
            handedToInstaller = true;
        } catch (ActivityNotFoundException | SecurityException e) {
            status.setText(tr("Android could not open the installer.", "تعذّر فتح مثبّت أندرويد."));
        }
    }

    private record Release(String version, URL url, URL assetUrl, long size, String sha256, String notes) {}

    private static Release fetchRelease(String repo) throws Exception {
        URL endpoint = new URL("https://api.github.com/repos/" + repo + "/releases/latest");
        HttpsURLConnection connection = connect(endpoint, "application/vnd.github+json");
        JSONObject json;
        try (InputStream input = connection.getInputStream()) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int count; (count = input.read(buffer)) != -1;) {
                if (bytes.size() + count > MAX_RELEASE_BYTES) throw new IOException("Release too large");
                bytes.write(buffer, 0, count);
            }
            json = new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8));
        } finally { connection.disconnect(); }
        String tag = json.getString("tag_name");
        if (!tag.matches("v?[0-9]{1,6}(\\.[0-9]{1,6}){2}")) throw new IOException("Invalid release tag");
        String version = tag.startsWith("v") ? tag.substring(1) : tag;
        String expected = "INKORA-" + version + ".apk";
        JSONArray assets = json.getJSONArray("assets");
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.getJSONObject(i);
            if (!expected.equals(asset.optString("name"))) continue;
            URL url = new URL(asset.getString("browser_download_url"));
            long size = asset.getLong("size");
            if (!url.toExternalForm().equalsIgnoreCase("https://github.com/" + repo + "/releases/download/" +
                    tag + "/" + expected) || size <= 0 || size > MAX_APK_BYTES) {
                throw new IOException("Invalid APK asset");
            }
            String digest = asset.optString("digest", "").toLowerCase(Locale.ROOT);
            if (digest.equals("null")) digest = "";
            if (!digest.isEmpty() && !digest.matches("sha256:[a-f0-9]{64}")) throw new IOException("Invalid APK digest");
            String notes = json.optString("body", "");
            long assetId = asset.getLong("id");
            if (assetId <= 0) throw new IOException("Invalid asset identifier");
            URL assetUrl = new URL("https://api.github.com/repos/" + repo + "/releases/assets/" + assetId);
            return new Release(version, url, assetUrl, size, digest.isEmpty() ? "" : digest.substring(7),
                notes.length() > 600 ? notes.substring(0, 600) + "…" : notes);
        }
        throw new IOException("Missing matching APK");
    }

    private static HttpsURLConnection connect(URL url, String accept) throws IOException {
        for (int redirects = 0; redirects <= 4; redirects++) {
            String host = url.getHost().toLowerCase(Locale.ROOT);
            if (!"https".equals(url.getProtocol()) || url.getUserInfo() != null
                    || (url.getPort() != -1 && url.getPort() != 443)
                    || !(host.equals("api.github.com") || host.equals("github.com") ||
                    host.equals("release-assets.githubusercontent.com") ||
                    host.equals("objects.githubusercontent.com") ||
                    host.equals("github-releases.githubusercontent.com") ||
                    host.equals("github-production-release-asset-2e65be.s3.amazonaws.com"))) {
                throw new UpdateFailure("Unexpected update host");
            }
            HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
            try {
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(45000);
                connection.setRequestProperty("Accept", accept);
                connection.setRequestProperty("User-Agent", "INKORA-Updater");
                int status = connection.getResponseCode();
                if (status == 200) return connection;
                String location = connection.getHeaderField("Location");
                if (status >= 300 && status < 400 && location != null) url = new URL(url, location);
                else throw new UpdateFailure("HTTP " + status);
            } catch (IOException failure) {
                connection.disconnect();
                throw failure;
            }
            connection.disconnect();
        }
        throw new UpdateFailure("Too many redirects");
    }

    static int compareVersions(String a, String b) {
        String[] left = a.split("\\."), right = b.split("\\.");
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            int next = i < left.length ? Integer.parseInt(left[i]) : 0;
            int current = i < right.length ? Integer.parseInt(right[i]) : 0;
            if (next != current) return Integer.compare(next, current);
        }
        return 0;
    }

    private static String hex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) result.append(Character.forDigit((b & 255) >>> 4, 16))
            .append(Character.forDigit(b & 15, 16));
        return result.toString();
    }

    private void setAction(String label, Runnable click) {
        if(action!=null)downloadArea.removeView(action);
        action=label==null?null:activity.button(label,click);
        if(action!=null)downloadArea.addView(action,new android.widget.FrameLayout.LayoutParams(-1,-1));
        downloadArea.setVisibility(action!=null||progress.getParent()==downloadArea&&progress.isShown()?View.VISIBLE:View.GONE);
    }

    private void setBrowserAction(Release release) {
        if (browserAction != null) body.removeView(browserAction);
        browserAction = null;
        if (release == null) return;
        browserAction = activity.button(tr("Download in browser", "التنزيل عبر المتصفح"), () -> {
            try {
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(release.url.toExternalForm())));
            } catch (ActivityNotFoundException | SecurityException e) {
                status.setText(tr("Could not open a browser.", "تعذّر فتح المتصفح."));
            }
        });
        body.addView(browserAction);
    }

    private void busy(boolean running, String message) {
        status.setText(message);
        progress.setVisibility(running ? View.VISIBLE : View.GONE);
        progress.setIndeterminate(running);
        check.setEnabled(!running);
        repository.setEnabled(!running);
    }

    private void post(Runnable update) {
        activity.runOnUiThread(() -> { if (!closed) update.run(); });
    }

    private String tr(String en, String ar) { return activity.tr(en, ar); }
}
