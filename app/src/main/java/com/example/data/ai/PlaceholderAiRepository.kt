package com.example.data.ai

import com.example.data.DiscoveryCategory
import com.example.data.OcrTargetLanguage
import com.example.data.ReferenceLink
import com.example.data.ScanMode
import com.example.data.local.ChatMessageEntity
import com.example.data.local.DiscoveryEntity
import kotlinx.coroutines.delay

/**
 * Transparent sample implementation used when Firebase (and therefore Gemini via Firebase AI Logic)
 * is not enabled. Never fabricates certainty as a live scan result.
 */
class PlaceholderAiRepository : AiRepository {

    override val isLiveAiEnabled: Boolean = false

    override suspend fun analyzeImage(
        imageRef: String,
        mode: ScanMode,
        targetLanguage: OcrTargetLanguage
    ): Result<DiscoveryAnalysisPayload> {
        // Brief realistic delay so the optical scanning feedback is perceptible
        delay(900L)

        val payload = when (mode) {
            ScanMode.OCR -> DiscoveryAnalysisPayload(
                title = "نتيجة قراءة نص تجريبية (OCR)",
                englishName = "Sample OCR Preview",
                category = DiscoveryCategory.OCR,
                scanMode = ScanMode.OCR,
                summary = "هذه استجابة تجريبية توضّح شكل عرض استخراج النصوص والترجمة والشرح في تطبيق «اعرف – E3REF». للحصول على قراءة فعلية لنصوص صورتك بالذكاء الاصطناعي يجب تفعيل Firebase AI Logic.",
                historyText = "تُمكّن تقنيات التعرّف البصري على الحروف (OCR) الهواتف الذكية من تحويل النصوص داخل الصور إلى نصوص رقمية قابلة للنسخ والترجمة والشرح الفوري.",
                usesText = "استخراج نصوص اللافتات، الكتب، قوائم الطعام، العبوات، والنشرات الإرشادية وترجمتها إلى اللغة المختارة (${targetLanguage.labelAr}).",
                characteristics = listOf(
                    "اللغة المستهدفة للترجمة: ${targetLanguage.labelAr}",
                    "حالة التحليل: نموذج تجريبي (يتطلب Firebase للتحليل الفعلي)",
                    "يمكنك نسخ النص المستخرج ومشاركته مع الأصدقاء"
                ),
                funFacts = listOf(
                    "عند التصوير بزاوية مستقيمة وإضاءة متوازنة ترتفع دقة استخراج الحروف بشكل ملحوظ.",
                    "الذكاء الاصطناعي يراعي السياق المحيط لتفسير الاختصارات والرموز الفنية."
                ),
                extractedText = "«العلم نور والجهل ظلام» — نموذج نص تجريبي\nKnowledge illuminates the path.",
                translatedText = when (targetLanguage) {
                    OcrTargetLanguage.AR -> "المعرفة تُنير الطريق — (ترجمة تجريبية)"
                    OcrTargetLanguage.EN -> "Knowledge is light, and ignorance is darkness — (Sample translation)"
                    OcrTargetLanguage.FR -> "La connaissance est une lumière — (Traduction d'exemple)"
                },
                ocrNotes = "ملاحظة أمانة علمية: هذا النص مثال تجريبي لعرض الواجهة وليس مستخرجاً من وحدات البكسل الفعلية لصورتك، لأن التحليل المباشر عبر Gemini غير مفعّل بعد.",
                confidencePercent = 52,
                confidenceLabel = "معاينة تجريبية",
                uncertaintyNote = "لا يمكن التأكد من محتوى الصورة الحقيقي في وضع المعاينة بدون تفعيل Firebase AI Logic. يرجى التحقق دائماً من المصادر.",
                references = listOf(
                    ReferenceLink(
                        title = "تعرّف ضوئي على المحارف – ويكيبيديا",
                        url = "https://ar.wikipedia.org/wiki/%D8%AA%D8%B9%D8%B1%D9%81_%D8%B6%D9%88%D8%A6%D9%8A_%D8%B9%D9%84%D9%89_%D8%A7%D9%84%D9%85%D8%AD%D8%A7%D8%B1%D9%81",
                        sourceName = "Wikipedia"
                    ),
                    ReferenceLink(
                        title = "Optical character recognition – Britannica",
                        url = "https://www.britannica.com/technology/optical-character-recognition",
                        sourceName = "Britannica"
                    )
                ),
                suggestedQuestions = listOf(
                    "كيف أحصل على أفضل دقة عند تصوير المستندات؟",
                    "هل يدعم التطبيق ترجمة النصوص الأجنبية إلى العربية؟",
                    "كيف أفعّل التعرّف البصري الحقيقي؟"
                ),
                isSampleResponse = true
            )

            ScanMode.OBJECT -> DiscoveryAnalysisPayload(
                title = "عنصر بصري – معاينة تجريبية",
                englishName = "Sample Visual Discovery",
                category = DiscoveryCategory.SCIENCE,
                scanMode = ScanMode.OBJECT,
                summary = "تم حفظ صورتك بنجاح! تعرض هذه البطاقة نموذجاً منظّماً للمعلومات والمصادر التي يقدّمها «اعرف – E3REF». للحصول على تعرّف حقيقي على الشيء المصوّر دون تخمين، يجب ربط التطبيق بخدمة Gemini عبر Firebase AI Logic.",
                historyText = "تعتمد أنظمة الرؤية الحاسوبية الحديثة على تحليل الألوان والأشكال والنقوش والملمس ومقارنتها بمعارف عالمية موثّقة لتقديم شرح دقيق وأمين.",
                usesText = "بمجرد تفعيل التحليل المباشر، سيحدّد التطبيق اسم العنصر الفعلي، تاريخه، استخداماته، خصائصه، ويوضّح مستوى الثقة ومصادره القابلة للفتح.",
                characteristics = listOf(
                    "حالة الذكاء الاصطناعي: معاينة تجريبية محلية",
                    "سياسة الأمانة: لا نُخمّن هوية الصورة عند غياب المحرك السحابي",
                    "الحفظ: تُحفظ الصورة والاكتشاف محلياً على جهازك فقط"
                ),
                funFacts = listOf(
                    "يستطيع التحليل البصري الذكي التمييز بين النباتات، اللوحات الفنية، الأطعمة، الأجهزة، والمعالم التاريخية.",
                    "تُعرض درجة الثقة بوضوح لتعرف متى تحتاج إلى التقاط زاوية أوضح."
                ),
                extractedText = "",
                translatedText = "",
                ocrNotes = "",
                confidencePercent = 48,
                confidenceLabel = "معاينة تجريبية",
                uncertaintyNote = "مهم: تم عرض بيانات تجريبية هنا لأن تفعيل Firebase مرفوض حالياً. التطبيق لا يخترع هوية للصورة عندما لا يستطيع تحليلها فعلياً.",
                references = listOf(
                    ReferenceLink(
                        title = "رؤية حاسوبية – ويكيبيديا العربية",
                        url = "https://ar.wikipedia.org/wiki/%D8%B1%D8%A4%D9%8A%D8%A9_%D8%AD%D8%A7%D8%B3%D9%88%D8%A8%D9%8A%D8%A9",
                        sourceName = "Wikipedia"
                    ),
                    ReferenceLink(
                        title = "Computer vision – Encyclopaedia Britannica",
                        url = "https://www.britannica.com/technology/artificial-intelligence",
                        sourceName = "Britannica"
                    )
                ),
                suggestedQuestions = listOf(
                    "كيف يمكنني تحسين وضوح الصورة قبل التحليل؟",
                    "ما هي فئات الأشياء التي يستطيع اعرف اكتشافها؟",
                    "لماذا تظهر درجة الثقة منخفضة هنا؟"
                ),
                isSampleResponse = true
            )
        }

        return Result.success(payload)
    }

    override suspend fun askFollowUp(
        discovery: DiscoveryEntity,
        history: List<ChatMessageEntity>,
        question: String
    ): Result<String> {
        delay(550L)
        val q = question.trim()
        val reply = buildString {
            append("[رد تجريبي — يتطلب تفعيل Firebase AI Logic للتحليل المباشر عبر Gemini]\n\n")
            when {
                q.contains("ثقة") || q.contains("دقة") -> {
                    append("تظهر درجة الثقة الحالية لـ «${discovery.title}» عند ${discovery.confidencePercent}%. ")
                    append("ولتحسين الدقة عند استخدام المحرك المباشر: احرص على إضاءة طبيعية واضحة، اقترب من العنصر دون ضبابية، وجنّب الانعكاسات القوية على الزجاج أو الورق اللامع.")
                }
                q.contains("تفعيل") || q.contains("firebase") || q.contains("فايربيس") -> {
                    append("لتحويل المساعد الذكي والتعرّف بالكاميرا إلى تحليل حقيقي عبر Gemini في تطبيقات أندرويد داخل AI Studio، يلزم الموافقة على إعداد Firebase AI Logic.")
                }
                q.contains("تاريخ") || q.contains("أصل") -> {
                    append("بخصوص «${discovery.title}»: ${discovery.historyText}")
                }
                q.contains("استخدام") || q.contains("فائدة") -> {
                    append("أبرز استخدامات «${discovery.title}»: ${discovery.usesText}")
                }
                q.contains("مصادر") || q.contains("مراجع") -> {
                    append("يمكنك مراجعة المصادر القابلة للفتح أسفل بطاقة «${discovery.title}» للتحقق مباشرة من المعلومات عبر المواقع الموثوقة.")
                }
                else -> {
                    append("سؤالك حول «${discovery.title}»: «$q».\n")
                    append("في الوضع التجريبي الحالي أعتمد فقط على الملخص المحفوظ: ${discovery.summary}")
                }
            }
        }
        return Result.success(reply)
    }
}
