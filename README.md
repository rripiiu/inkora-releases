# INKORA · إنكورا

**أفكارك، مساحتك. · Your ideas, your space.**

إنكورا تطبيق Android لتدوين الملاحظات بخط اليد، وتنظيم الدفاتر، وقراءة ملفات PDF والتعليق عليها، والدراسة. يدعم العربية من اليمين إلى اليسار والإنجليزية، مع واجهة للهواتف والأجهزة اللوحية.

[أحدث إصدار / Latest release](https://github.com/rripiiu/inkora-releases/releases/latest) · [جميع الإصدارات / All releases](https://github.com/rripiiu/inkora-releases/releases) · [الدعم / Support](https://github.com/rripiiu/inkora-releases/issues) · [English](#english)

## الميزات

| المجال | التفاصيل |
| --- | --- |
| المكتبة | دفاتر ومجلدات، أغلفة وقوالب ورق، عرض شبكي أو قائمة، بحث وفرز، مفضلة وتثبيت، وأرشيف وسلة. |
| الكتابة والرسم | أقلام وفرش متعددة، إعدادات مستقلة لخانات الأقلام السريعة، اختيار اللون والسماكة والشفافية، ممحاة وتحديد، تراجع وإعادة، وأدوات للأشكال والقياس. يعتمد دعم الضغط والميل على الجهاز والقلم. |
| المحرّر | شريط أدوات عائم، تبويبات، مصغّرات، تكبير وتمرير، وضع التركيز، وعرض مستندين جنبًا إلى جنب. |
| ملفات PDF | الاستيراد والقراءة، تحديد النص وتظليله، التعليقات بخط اليد، واستخراج النص من الصفحات المصوّرة. |
| الدراسة | مؤقت تركيز، بطاقات مراجعة واختبارات، مهام ومواعيد، وحاسبة وتسجيل صوتي. |
| المظهر | ثيمات النظام والفاتح والداكن وAMOLED، لون تمييز قابل للتخصيص، وإعدادات الحركة والقلم والإيماءات. يمكن اختيار مظهر الورقة بصورة مستقلة عن ثيم الواجهة. |
| البيانات | تخزين محلي للدفاتر، نسخ احتياطي واستعادة وتصدير، ومزامنة عند إعداد الحساب والاتصال. |

## ترجمة PDF

أضيفت الترجمة من الإنجليزية إلى العربية في [الإصدار 0.9.38](https://github.com/rripiiu/inkora-releases/releases/tag/v0.9.38).

1. في **PDF قابل للتحديد**، حدّد النص الإنجليزي واختر **ترجمة**.
2. في **PDF ممسوح ضوئيًا**، حدّد المنطقة واختر **استخراج وترجمة**. راجع النص وصحّحه قبل اختيار **ترجمة إلى العربية**.
3. اقرأ النتيجة داخل القارئ. اختر **عرض النص الأصلي** للمقارنة أو **نسخ الترجمة** لنسخ العربية وحدها كنص عادي قابل للصق والتعديل.

يستخدم التطبيق Tesseract لاستخراج النص محليًا وGoogle ML Kit للترجمة على الجهاز. قد يتطلب أول استخدام تنزيل نموذج اللغة. تختلف دقة الاستخراج حسب وضوح الصفحة. اختبار تنزيل النموذج والترجمة في وضع الطيران على MatePad SE 11 وGalaxy S24 FE ما زال بانتظار تجربة مباشرة.

## التنزيل والتثبيت والتحديث

1. افتح [أحدث إصدار](https://github.com/rripiiu/inkora-releases/releases/latest) ونزّل ملف APK الموقّع من قسم **Assets**.
2. افتح الملف لإكمال التثبيت. إذا طلب Android إذن التثبيت من المصدر الذي فتح الملف، امنح الإذن لذلك المصدر.
3. للتحقق من التحديثات داخل إنكورا، افتح **الإعدادات ← حول إنكورا ← تحديثات التطبيق ← تحقّق الآن**.

الحد الأدنى **Android 8.0 (API 26)**. معرّف الحزمة **com.inkora.app**. يمكن تثبيت الإصدار الموقّع بالشهادة نفسها فوق النسخة الحالية إذا كان رقم البناء أحدث.

## البدء والبيانات

- أنشئ دفترًا من المكتبة، واختر الغلاف والورق، ثم اكتب بالقلم أو استخدم أدوات الرسم.
- استورد PDF للقراءة أو إضافة التعليقات. استخدم العرض المنقسم لعرض مستند مرجعي بجانب دفتر الملاحظات.
- افتح قسم الدراسة لإعداد جلسة تركيز أو مراجعة البطاقات ومتابعة المهام.
- يعمل تدوين الملاحظات محليًا. تحتاج المزامنة وتنزيل التحديثات وتنزيل نموذج الترجمة إلى اتصال عند استخدامها.
- استخدم النسخ الاحتياطي عند نقل الدفاتر إلى جهاز آخر. يمكنك قراءة الترجمة داخل القارئ ولصقها في دفتر إذا اخترت نسخها.

## الإصدارات والدعم

هذا المستودع قناة توزيع ملفات APK الموقّعة وملاحظات الإصدارات. تعرض صفحة كل إصدار سجل التغييرات والملفات المتاحة في **Assets**.

عند [الإبلاغ عن مشكلة](https://github.com/rripiiu/inkora-releases/issues/new)، اذكر إصدار إنكورا وطراز الجهاز وإصدار Android وخطوات إعادة المشكلة والنتيجة المتوقعة. في مشكلات PDF، اذكر إن كان النص قابلًا للتحديد أو الصفحة ممسوحة ضوئيًا. أرفق مثالًا خاليًا من المعلومات الشخصية إن أمكن.

## English

INKORA is an Android workspace for handwritten notes, notebook organization, PDF reading and annotation, and study. It supports English (LTR) and Arabic (RTL) on phones and tablets.

- **Library:** notebooks, folders, covers, grid and list layouts, search, sorting, favorites, pinning, archive, and trash.
- **Editor:** pens and brushes, independent quick-pen settings, erasing, selection, shapes and measurement, undo and redo, tabs, floating tools, thumbnails, focus mode, and split view.
- **PDF:** import, read, select and highlight text, annotate with ink, and extract text from scanned areas.
- **Study:** focus timer, flashcards, quizzes, tasks, deadlines, calculator, and audio recording.
- **Appearance and data:** System, Light, Dark, and AMOLED themes, customizable accent, local notebooks, backup and restore, export, and optional account sync.

**PDF translation:** Select English text and choose **Translate**. For scans, select a region and choose **Extract & translate**, then review the extracted text before translating. View the original or copy the Arabic result as plain text. OCR runs locally through Tesseract. On-device translation uses Google ML Kit and may require a first-use model download. Model downloads and airplane-mode translation on MatePad SE 11 and Galaxy S24 FE await device testing.

**Install and update:** Download the signed APK from [the latest release](https://github.com/rripiiu/inkora-releases/releases/latest) under **Assets**. Requires Android 8.0 (API 26) or later. To check from within the app, open **Settings → About INKORA → App updates → Check now**.

**Support:** [Open an issue](https://github.com/rripiiu/inkora-releases/issues/new) with the app version, device model, Android version, steps to reproduce, and expected behavior. For PDF issues, mention whether the file has selectable text or scanned pages.
