# Host PDF extraction smoke test

Native Android UI and rendering require device/emulator tests. This independent JVM
smoke fixture uses minimal Android API compatibility shims for logging, assets,
path construction and rectangular geometry; it runs the same bundled PDFBox-Android
library and PdfTextLayer implementation against host-fixture.pdf.

The fixture contains English words, Unicode check mark, visual-order Arabic text
with a Unicode mapping, and a rotated second PDF page. PdfHostSmoke asserts
extracted logical text, exact selected word range, and nearest word hit geometry.
The shim classes are **test only** and must never be compiled into the APK.

Run from the workspace with the Android SDK stub jar, compiled app classes,
PDFBox and OCR jars, and a copied set of PDFBox AAR assets in
android-tools/build-v9171/pack/assets. Compile the files in this directory with
Java 8 target (ECJ can compile against the SDK stub bootclasspath). On runtime
classpath, put the compiled shim classes ahead of the Android stub jar.
Supply this directory's host-fixture.pdf as the argument to PdfHostSmoke.
