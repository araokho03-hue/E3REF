package com.example.data.local

import com.example.R
import com.example.data.DiscoveryCategory
import com.example.data.JsonListCodec
import com.example.data.ReferenceLink
import com.example.data.ScanMode
import com.example.data.TrendingTopic

object StarterDiscoveries {

    fun trendingTopics(): List<TrendingTopic> = listOf(
        TrendingTopic(
            id = "petra",
            title = "البتراء الأثرية",
            subtitle = "معلم تاريخي • الأردن",
            category = DiscoveryCategory.LANDMARK,
            imageRes = R.drawable.img_sample_petra,
            scanMode = ScanMode.OBJECT
        ),
        TrendingTopic(
            id = "astrolabe",
            title = "الأسطرلاب العربي",
            subtitle = "آلة فلكية وتاريخ العلوم",
            category = DiscoveryCategory.HISTORY,
            imageRes = R.drawable.img_sample_astrolabe,
            scanMode = ScanMode.OBJECT
        ),
        TrendingTopic(
            id = "lotus",
            title = "زهرة اللوتس",
            subtitle = "نبات مائي • علم النبات",
            category = DiscoveryCategory.NATURE,
            imageRes = R.drawable.img_sample_lotus,
            scanMode = ScanMode.OBJECT
        ),
        TrendingTopic(
            id = "ocr_sample",
            title = "استخراج النصوص",
            subtitle = "جرّب وضع OCR للترجمة",
            category = DiscoveryCategory.OCR,
            imageRes = R.drawable.img_hero_discover,
            scanMode = ScanMode.OCR
        )
    )

    fun initialEntities(): List<DiscoveryEntity> {
        val now = System.currentTimeMillis()
        return listOf(
            DiscoveryEntity(
                title = "الخزنة – مدينة البتراء",
                englishName = "Al-Khazneh, Petra",
                categoryId = DiscoveryCategory.LANDMARK.id,
                scanModeId = ScanMode.OBJECT.id,
                summary = "أشهر واجهة أثرية في مدينة البتراء الوردية جنوب الأردن، نُحتت بالكامل داخل الصخر الرملي الأحمر في عهد المملكة النبطية، وتمزج بين العمارة الهلنستية والنبطية القديمة.",
                historyText = "يُرجّح أن الخزنة أُنشئت في القرن الأول الميلادي كضريح ملكي للملك النبطي الحارث الرابع. وقد أُدرجت البتراء ضمن قائمة التراث العالمي لليونسكو عام 1985 واختيرت من عجائب الدنيا السبع الجديدة عام 2007.",
                usesText = "يُعتقد أنها استُخدمت تاريخياً كضريح ملكي أو معبد احتفالي، وهي اليوم من أبرز المعالم الثقافية والسياحية لدراسة هندسة نحت الصخور وأنظمة جمع المياه عند الأنباط.",
                characteristicsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "الارتفاع: نحو 39.5 متراً والعرض نحو 25.3 متراً",
                        "المادة: صخر رملي طبيعي غني بأكاسيد الحديد يمنحه اللون الوردي",
                        "الطراز: مزيج نبطي وهلنستي بأعمدة كورنثية متناسقة",
                        "الدقة: نُحتت من الأعلى إلى الأسفل لتقليل أخطاء الحفر"
                    )
                ),
                funFactsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "الجرّة الحجرية في قمة الواجهة ليست مجوفة كما تقول الأسطورة، بل منحوتة من كتلة صخرية صلبة.",
                        "أصل التسمية المحلية (الخزنة) جاء من اعتقاد قديم بأن القراصنة أو الفراعنة أخفوا كنزاً داخلها.",
                        "يمر الزائر للوصول إليها عبر شق صخري طبيعي ضيق يُعرف باسم السيق يمتد لأكثر من كيلومتر."
                    )
                ),
                extractedText = "",
                translatedText = "",
                ocrNotes = "",
                confidencePercent = 94,
                confidenceLabel = "ثقة عالية",
                uncertaintyNote = "هذه البطاقة مثال تعليمي محفوظ محلياً لتجربة عرض المعالم التاريخية.",
                referencesJson = JsonListCodec.encodeReferences(
                    listOf(
                        ReferenceLink(
                            title = "Petra – UNESCO World Heritage Centre",
                            url = "https://whc.unesco.org/en/list/326/",
                            sourceName = "UNESCO"
                        ),
                        ReferenceLink(
                            title = "البتراء – ويكيبيديا العربية",
                            url = "https://ar.wikipedia.org/wiki/%D8%A7%D9%84%D8%A8%D8%AA%D8%B1%D8%A7%D8%A1",
                            sourceName = "Wikipedia"
                        ),
                        ReferenceLink(
                            title = "Al-Khazneh – Encyclopaedia Britannica",
                            url = "https://www.britannica.com/place/Petra-ancient-city-Jordan",
                            sourceName = "Britannica"
                        )
                    )
                ),
                suggestedQuestionsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "كيف بنى الأنباط نظام جمع المياه في البتراء؟",
                        "لماذا تبدو صخور البتراء بألوان مختلفة طوال اليوم؟",
                        "ما سبب اختيار الخزنة لتكون في نهاية السيق الضيق؟"
                    )
                ),
                imageRef = "drawable://img_sample_petra",
                isFavorite = true,
                isSampleResponse = true,
                createdAt = now - 3_600_000L
            ),
            DiscoveryEntity(
                title = "الأسطرلاب العربي القديم",
                englishName = "Planispheric Brass Astrolabe",
                categoryId = DiscoveryCategory.HISTORY.id,
                scanModeId = ScanMode.OBJECT.id,
                summary = "آلة فلكية دقيقة ثنائية الأبعاد تحاكي حركة السماء والنجوم، طوّرها العلماء العرب والمسلمون بشكل مذهل حتى أصبحت بمثابة حاسوب فلكي محمول لقياس الوقت والمواضع الجغرافية.",
                historyText = "تعود جذور الفكرة إلى العصر الإغريقي، لكن ذروة تطور الأسطرلاب ودقته كانت في بغداد وقرطبة ودمشق والقاهرة بين القرنين التاسع والخامس عشر الميلاديين. اشتهرت أسماء لامعة مثل الفزاري ومريم الإسطرلابية والزرقالي في صناعته وتطويره.",
                usesText = "استُخدم لتحديد مواقع الشمس والنجوم، حساب أوقات الصلاة والقبلة، معرفة شروق وغروب الشمس، وقياس ارتفاع الجبال والمباني، فضلاً عن دوره الحيوي في الملاحة البحرية والبرية.",
                characteristicsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "الخامة التقليدية: نحاس أصفر محفور يدوياً بدقة عالية",
                        "العنكبوت (الشبكة): قرص مثقّب يحدد مواقع أشهر النجوم",
                        "الصفائح: أقراص قابلة للتبديل حسب خط عرض المدينة",
                        "العضادة: مسطرة دوّارة في الخلف لقياس زاوية ارتفاع الأجرام"
                    )
                ),
                funFactsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "الأسطرلاب الواحد يستطيع حل أكثر من 300 مسألة فلكية ورياضية مباشرة دون أوراق.",
                        "سُمّي بـ (ذات الصفائح) نظراً لتعدد الأقراص المحفورة داخل تجويفه المركزي."
                    )
                ),
                extractedText = "صنعه أحمد – بغداد / درجات الأفق والسمت",
                translatedText = "نقوش عربية قديمة تحدد أرقام الدرجات وأسماء البروج الفلكية (توضيح تجريبي).",
                ocrNotes = "قراءة النقوش الأثرية تتطلب عادة إضاءة متوازنة وصورة عالية الوضوح بسبب الخط الكوفي أو النسخي الدقيق.",
                confidencePercent = 88,
                confidenceLabel = "ثقة عالية",
                uncertaintyNote = "بطاقة مثال محفوظة محلياً لتوضيح تحليل القطع المتحفية والأدوات التاريخية.",
                referencesJson = JsonListCodec.encodeReferences(
                    listOf(
                        ReferenceLink(
                            title = "أسطرلاب – ويكيبيديا العربية",
                            url = "https://ar.wikipedia.org/wiki/%D8%A3%D8%B3%D8%B7%D8%B1%D9%84%D8%A7%D8%A8",
                            sourceName = "Wikipedia"
                        ),
                        ReferenceLink(
                            title = "Astrolabes – British Museum Collection",
                            url = "https://www.britishmuseum.org/collection",
                            sourceName = "British Museum"
                        ),
                        ReferenceLink(
                            title = "Astrolabe – Encyclopaedia Britannica",
                            url = "https://www.britannica.com/science/astrolabe-instrument",
                            sourceName = "Britannica"
                        )
                    )
                ),
                suggestedQuestionsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "كيف يحدد الأسطرلاب وقت الصلاة بدقة؟",
                        "من هي مريم الإسطرلابية وما أبرز إنجازاتها؟",
                        "ما الفرق بين الأسطرلاب الكروي والمسطح؟"
                    )
                ),
                imageRef = "drawable://img_sample_astrolabe",
                isFavorite = true,
                isSampleResponse = true,
                createdAt = now - 8_400_000L
            ),
            DiscoveryEntity(
                title = "زهرة اللوتس المقدسة",
                englishName = "Sacred Lotus (Nelumbo nucifera)",
                categoryId = DiscoveryCategory.NATURE.id,
                scanModeId = ScanMode.OBJECT.id,
                summary = "نبات مائي معمّر يتميّز بأزهاره الوردية أو البيضاء الكبيرة وأوراقه العائمة الطاردة للماء والأوساخ، وهو رمز عالمي للنقاء والتجدد في العديد من الثقافات.",
                historyText = "تعود أصول زهرة اللوتس إلى جنوب وشرق آسيا وشمال شرق أستراليا، وقد عُرفت في الفنون المصرية القديمة والآسيوية منذ آلاف السنين. وتشتهر بظاهرة حيوية فريدة تُسمى (تأثير اللوتس).",
                usesText = "تُستخدم لأغراض الزينة في البرك والحدائق المائية، كما تُؤكل بذورها وجذورها المطهوة في بعض المطابخ الآسيوية، واستُلهمت من سطح أوراقها تقنيات طلاء ذاتية التنظيف ومواد مقاومة للماء.",
                characteristicsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "الاسم العلمي: Nelumbo nucifera",
                        "الخاصية الفيزيائية: سطح ميكروني يمنع التصاق القطرات والغبار",
                        "البيئة المفضلة: مياه هادئة عذبة وأشعة شمس مباشرة",
                        "صمود البذور: سُجلت بذور أنبتت بعد مئات السنين من السكون"
                    )
                ),
                funFactsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "تنغلق بتلات اللوتس ليلاً وتنفتح مجدداً مع شروق الشمس في دورة يومية منتظمة.",
                        "تستطيع الزهرة توليد حرارة داخلية طفيفة لتنظيم درجتها وجذب الملقحات."
                    )
                ),
                extractedText = "",
                translatedText = "",
                ocrNotes = "",
                confidencePercent = 91,
                confidenceLabel = "ثقة عالية",
                uncertaintyNote = "بطاقة مثال محفوظة محلياً لتجربة تصنيف النباتات والمعلومات البيئية.",
                referencesJson = JsonListCodec.encodeReferences(
                    listOf(
                        ReferenceLink(
                            title = "Nelumbo nucifera – Kew Royal Botanic Gardens",
                            url = "https://powo.science.kew.org/taxon/urn:lsid:ipni.org:names:605428-1",
                            sourceName = "Kew Gardens"
                        ),
                        ReferenceLink(
                            title = "لوطس (نبات) – ويكيبيديا العربية",
                            url = "https://ar.wikipedia.org/wiki/%D9%86%D9%8A%D9%84%D9%88%D9%85%D8%A8%D9%88_%D8%AC%D9%88%D8%B2%D9%8A",
                            sourceName = "Wikipedia"
                        )
                    )
                ),
                suggestedQuestionsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "ما هو تأثير اللوتس المستخدم في الصناعات الحديثة؟",
                        "ما الفرق بين اللوتس وزنبق الماء (Water Lily)؟",
                        "هل تحتاج زهرة اللوتس إلى رعاية خاصة في المنازل؟"
                    )
                ),
                imageRef = "drawable://img_sample_lotus",
                isFavorite = false,
                isSampleResponse = true,
                createdAt = now - 18_000_000L
            ),
            DiscoveryEntity(
                title = "تحليل عدسة وبوصلة – نموذج OCR",
                englishName = "Optical Lens & Compass Dial",
                categoryId = DiscoveryCategory.OCR.id,
                scanModeId = ScanMode.OCR.id,
                summary = "نموذج توضيحي لقدرات استخراج النصوص والرموز من الصور (OCR)، مثل درجات الاتجاه على البوصلات واللافتات العلمية والأجهزة البصرية.",
                historyText = "تطوّرت تقنية التعرّف البصري على الحروف (OCR) من أنظمة مسح المستندات المطبوعة إلى نماذج ذكية تفهم الخطوط المختلفة والرموز المطبوعة في البيئات الطبيعية.",
                usesText = "قراءة اللافتات السياحية بلغات أجنبية، استخراج أرقام الطرازات من الأجهزة، نسخ الفقرات من الكتب، وترجمة قوائم الطعام والنشرات الطبية بسرعة.",
                characteristicsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "استخراج النصوص المطبوعة والعلامات المختصرة (N / NE / 30°)",
                        "ترجمة فورية للغة المستهدفة في الإعدادات",
                        "شرح السياق العلمي للرموز والاختصارات"
                    )
                ),
                funFactsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "الرمز N يشير إلى الشمال الجغرافي أو المغناطيسي بزاوية 0° أو 360°، بينما NE يشير إلى الشمال الشرقي عند 45°."
                    )
                ),
                extractedText = "N • 30° • NE • 60° • E",
                translatedText = "شمال • 30 درجة • شمال شرق • 60 درجة • شرق",
                ocrNotes = "مثال تجريبي: عند تفعيل Firebase AI Logic ستتم قراءة النصوص الفعلية من أي صورة تلتقطها مباشرة.",
                confidencePercent = 72,
                confidenceLabel = "ثقة متوسطة",
                uncertaintyNote = "درجة الثقة متوسطة لأن الصورة لا تحتوي على نص واضح بالكامل وتظهر أجزاء من الأرقام في زاوية مائلة.",
                referencesJson = JsonListCodec.encodeReferences(
                    listOf(
                        ReferenceLink(
                            title = "تعرّف ضوئي على المحارف – ويكيبيديا",
                            url = "https://ar.wikipedia.org/wiki/%D8%AA%D8%B9%D8%B1%D9%81_%D8%B6%D9%88%D8%A6%D9%8A_%D8%B9%D9%84%D9%89_%D8%A7%D9%84%D9%85%D8%AD%D8%A7%D8%B1%D9%81",
                            sourceName = "Wikipedia"
                        ),
                        ReferenceLink(
                            title = "Compass – Encyclopaedia Britannica",
                            url = "https://www.britannica.com/technology/compass-navigational-instrument",
                            sourceName = "Britannica"
                        )
                    )
                ),
                suggestedQuestionsJson = JsonListCodec.encodeStrings(
                    listOf(
                        "كيف تُقرأ درجات السمت على البوصلة؟",
                        "ما أفضل إضاءة لتصوير النصوص الصغيرة بدقة عالية؟"
                    )
                ),
                imageRef = "drawable://img_hero_discover",
                isFavorite = false,
                isSampleResponse = true,
                createdAt = now - 36_000_000L
            )
        )
    }
}
