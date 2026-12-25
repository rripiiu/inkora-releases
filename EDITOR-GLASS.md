# Editor glass

The floating pen toolbar and the editor title/page capsule share this material in portrait, landscape and Split View. The title's animated geometry supplies the outline and sampling rectangle for every frame. The pen toolbar keeps its existing position, layout and hit targets. Its outline radius is interpolated during its existing expand/collapse fade.

| Mode | Minimum API | Blur | Sample scale | Edge |
|---|---:|---:|---:|---|
| Liquid Glass | 31 | 8 dp | 0.33 | AGSL refraction and subtle dispersion from API 33 |
| Frosted Glass | 31 | 16 dp | 0.25 | Directional highlight |
| Solid | 26 | — | — | Opaque theme surface |

Frosted is the default when the Android version supports RenderEffect. The preference is read when the editor opens. Unsupported live drawing falls back to the theme surface. When shader creation fails, Liquid keeps blur and a rim. Tint starts at 40% and is strengthened when the page and app theme have opposing luminance or when viewing imported content.

The editor host records its document branch in a shared RenderNode during drawing. The document and the visible glass surfaces reuse its display list. Each surface uses a padded low-resolution RenderNode tile positioned in host coordinates. Icons and text render after the sampled layer. Solid bypasses capture and the editor releases temporary layers when it leaves the screen. The pen-input path has no capture call.

BitChord 1.10.1 Blue was reviewed as a reference, including its MainActivity, liquid-glass and selection-pill integrations, layer recording, blur, refraction, highlight and Haze configuration. INKORA uses its native Android Views. It adapts the signed-distance and circle-mapping portions of Kyant0/backdrop's Apache-2.0 shader in `GlassLens.java`. The attribution and full license are in `app/src/main/assets/licenses/` and are packaged in the APK.
