package com.inkora.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.Trace;
import android.util.LruCache;

import com.inkora.ink.PageRenderWindow;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.function.BooleanSupplier;

/** A pane-local, byte-bounded cache of committed page composites. Never used for export. */
final class NotebookPagePreviews {
    // One background producer across the app, even when panes both need previews.
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(job ->
        new Thread(() -> {
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND);
            job.run();
        }, "INKORA page preview"));

    private final InkView view;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ImageStore assets;
    private final android.util.SparseIntArray failed = new android.util.SparseIntArray();
    private final InkView renderer;
    private final LruCache<Integer, Preview> cache;
    private final RectF bounds = new RectF();
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private boolean busy;
    private volatile boolean closed;
    private volatile int revision;
    private volatile PageRenderWindow wanted = PageRenderWindow.empty();

    NotebookPagePreviews(InkView view, MainActivity activity) {
        this.view = view;
        assets = activity.imageStore;
        Notebook model = new Notebook("scroll-preview", "");
        model.paperMode = 1;
        renderer = new InkView(activity, model, () -> {});
        boolean split = activity.workspace != null && activity.workspace.split();
        int budgetMiB = activity.memoryPressure ? 4 : split ? 8 : UiPerformance.high(activity) ? 13 : 19;
        cache = new LruCache<Integer, Preview>(budgetMiB * 1024 * 1024) {
            @Override protected int sizeOf(Integer page, Preview preview) {
                int metadata = 512 + 8 * (preview.strokes.size() + preview.text.size() + preview.images.size());
                return metadata + (preview.bitmap == null ? 256 * 1024 : preview.bitmap.getAllocationByteCount());
            }
        };
    }

    private static final class Preview {
        final int page, paper, template, revision, resolution;
        final float width, height;
        final boolean adaptive;
        final List<Notebook.Stroke> source, strokes;
        final List<TextObject> text;
        final List<ImageObject> images;
        Bitmap bitmap;

        Preview(InkView view, int page, int resolution, int revision) {
            this.page = page;
            this.revision = revision;
            this.resolution = resolution;
            paper = view.paperColor(page);
            template = view.book.templateFor(page);
            width = view.paperW;
            height = view.paperH;
            adaptive = view.book.adaptive;
            source = view.book.pages.get(page);
            strokes = new ArrayList<>(source);
            text = snapshot(view.book.texts.get(page));
            images = snapshot(view.book.images.get(page));
        }

        private static <T> List<T> snapshot(List<T> data) {
            return data == null ? Collections.emptyList() : new ArrayList<>(data);
        }

        boolean matches(InkView view) {
            return page < view.book.pages.size() && source == view.book.pages.get(page)
                && width == view.paperW && height == view.paperH && adaptive == view.book.adaptive
                && paper == view.paperColor(page) && template == view.book.templateFor(page);
        }

        boolean sameContent(InkView view) {
            List<TextObject> currentText = view.book.texts.get(page);
            List<ImageObject> currentImages = view.book.images.get(page);
            return strokes.equals(source) && text.equals(currentText == null
                ? Collections.emptyList() : currentText) && images.equals(currentImages == null
                ? Collections.emptyList() : currentImages);
        }
    }

    void refresh() {
        revision++;
        failed.clear();
        for (Preview preview : cache.snapshot().values()) {
            if (!preview.matches(view) || !preview.sameContent(view)) cache.remove(preview.page);
        }
    }

    void invalidatePage(int page) {
        revision++;
        cache.remove(page);
        failed.delete(page);
    }

    void pause() { wanted = PageRenderWindow.empty(); }

    void clear() {
        closed = true;
        pause();
        cache.evictAll();
    }

    boolean draw(Canvas canvas, int page, double projectedEdge, boolean moving) {
        Preview preview = ready(page);
        if (preview == null || preview.bitmap == null
                || !PageRenderWindow.canDisplay(preview.resolution, projectedEdge, moving)) return false;
        bounds.set(0, 0, preview.width, preview.height);
        canvas.drawBitmap(preview.bitmap, null, bounds, paint);
        return true;
    }

    private Preview ready(int page) {
        Preview preview = cache.get(page);
        if (preview != null && !preview.matches(view)) {
            cache.remove(page);
            return null;
        }
        return preview;
    }

    void request(PageRenderWindow window, double projectedEdge, int maximum) {
        wanted = window;
        if (closed || busy || window.first() > window.last()) return;
        int resolution = PageRenderWindow.quality(projectedEdge, maximum);
        if (!PageRenderWindow.canDisplay(resolution, projectedEdge, true)) return;

        int first = window.first(), last = window.last(), center = window.center();
        float scale = resolution / Math.max(view.paperW, view.paperH);
        int estimated = (int) Math.ceil(view.paperW * scale)
            * (int) Math.ceil(view.paperH * scale) * 4 + 4096;
        // Keep enough room for the visible set before warming a neighbor.
        int remaining = cache.maxSize();
        for (int distance = 0; center - distance >= first || center + distance <= last; distance++) {
            int before = center - distance, after = center + distance;
            if (before >= first && hasContent(before)) {
                if (remaining < estimated || queue(before, resolution)) return;
                remaining -= estimated;
            }
            if (distance > 0 && after <= last && hasContent(after)) {
                if (remaining < estimated || queue(after, resolution)) return;
                remaining -= estimated;
            }
        }
        int near = window.neighbor();
        if (near >= 0 && remaining >= estimated && hasContent(near)) queue(near, resolution);
    }

    private boolean hasContent(int page) {
        List<?> text = view.book.texts.get(page), images = view.book.images.get(page);
        return !view.book.pages.get(page).isEmpty()
            || text != null && !text.isEmpty() || images != null && !images.isEmpty();
    }

    private boolean obsolete(Preview preview) {
        return closed || preview.revision != revision || !wanted.wants(preview.page);
    }

    private boolean queue(int page, int resolution) {
        Preview cached = ready(page);
        if ((cached != null && cached.resolution >= resolution) || failed.get(page, 0) >= resolution)
            return false;
        List<ImageObject> images = view.book.images.get(page);
        List<Bitmap> decoded = new ArrayList<>();
        float scale = resolution / Math.max(view.paperW, view.paperH);
        long bytes = 0;
        if (images != null) {
            for (ImageObject image : images) {
                // Reuse the editor's images, including when the first pen stroke replaces a preview.
                Bitmap asset = assets.getForComposite(image.asset, ImageStore.displayCap(image, scale), view::redrawLoadedAsset);
                if (asset == null) return false;
                bytes += asset.getAllocationByteCount();
                if (bytes > 8 * 1024 * 1024) return false;
                decoded.add(asset);
            }
        }
        Preview preview = new Preview(view, page, resolution, revision);
        busy = true;
        WORKER.execute(() -> {
            Trace.beginSection("INKORA preview worker");
            try {
                if (!obsolete(preview)) render(preview, decoded);
            } catch (RuntimeException | OutOfMemoryError failure) {
                discard(preview);
            } finally {
                renderer.professional.clear();
                renderer.boundsCache.clear();
                renderer.eraseMasks.clear();
                Trace.endSection();
            }
            main.post(() -> complete(preview));
        });
        return true;
    }

    private void complete(Preview preview) {
        busy = false;
        if (obsolete(preview) || !preview.matches(view) || !preview.sameContent(view)) {
            discard(preview);
        } else {
            if (preview.bitmap != null) cache.put(preview.page, preview);
            else {
                if (failed.size() >= 24) failed.clear();
                failed.put(preview.page, preview.resolution);
            }
        }
        if (!closed && view.isAttachedToWindow() && wanted.first() <= wanted.last())
            view.postInvalidateOnAnimation();
    }

    private static void discard(Preview preview) {
        if (preview.bitmap != null) {
            // Only unpublished images can be recycled. RenderThread may still hold a displayed one.
            preview.bitmap.recycle();
            preview.bitmap = null;
        }
    }

    private void render(Preview preview, List<Bitmap> decoded) {
        renderer.book.paper = preview.paper;
        renderer.book.adaptive = preview.adaptive;
        float scale = preview.resolution / Math.max(preview.width, preview.height);
        Bitmap bitmap = Bitmap.createBitmap(Math.max(1, (int) Math.ceil(preview.width * scale)),
            Math.max(1, (int) Math.ceil(preview.height * scale)), Bitmap.Config.ARGB_8888);
        preview.bitmap = bitmap;
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(scale, scale);
        canvas.clipRect(0, 0, preview.width, preview.height);
        PaperTemplates.draw(canvas, preview.width, preview.height, preview.template, preview.paper);
        Paint imagePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        for (int index = 0; index < preview.images.size(); index++) {
            if (obsolete(preview)) return;
            ImageObject object = preview.images.get(index);
            Bitmap image = decoded.get(index);
            object.draw(canvas, image, imagePaint);
            object.drawInk(canvas, renderer, image);
        }
        HighlighterLayer.committed(renderer, canvas, untilCanceled(preview.strokes, () -> obsolete(preview)), 0);
        for (TextObject object : preview.text) {
            if (obsolete(preview)) return;
            object.draw(canvas, renderer.displayInk(object.color));
        }
    }

    private static <T> Iterable<T> untilCanceled(List<T> list, BooleanSupplier canceled) {
        return () -> new Iterator<T>() {
            private final Iterator<T> source = list.iterator();
            public boolean hasNext() { return !canceled.getAsBoolean() && source.hasNext(); }
            public T next() { return source.next(); }
        };
    }
}
