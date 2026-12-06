package com.example.data.rag

import com.example.data.model.CardioAssessmentDoc

enum class RecommendationCategory(val labelMn: String) {
    NUTRITION("Шим тэжээл ба хооллолт"),
    PHYSICAL_ACTIVITY("Идэвхтэй хөдөлгөөн"),
    BLOOD_PRESSURE("Даралт хяналт"),
    SMOKING("Тамхинаас татгалзах"),
    ALCOHOL("Архины хэрэглээний мэдээлэл"),
    LIFESTYLE("Эрүүл амьдралын хэв маяг"),
    MEDICAL_CONSULTATION("Эмчийн зөвлөгөө ба яаралтай тусламж")
}

data class KnowledgeDoc(
    val id: String,
    val titleMn: String,
    val organizationMn: String,
    val category: RecommendationCategory,
    val summaryMn: String,
    val whyItMattersMn: String,
    val practicalStepsMn: List<String>,
    val keywords: List<String>,
    val sourceUrl: String
)

/**
 * Curated RAG Knowledge Base containing 22 public cardiovascular prevention documents
 * from the World Health Organization (WHO / ДЭМБ) and the Mongolian Ministry of Health (ЭМЯ / НЭМҮТ).
 */
object CardioKnowledgeBase {

    val documents: List<KnowledgeDoc> = listOf(
        KnowledgeDoc(
            id = "who_cvd_overview",
            titleMn = "Зүрх судасны өвчлөлөөс урьдчилан сэргийлэх үндсэн зарчим",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.LIFESTYLE,
            summaryMn = "Зүрх судасны өвчлөлийн ихэнх тохиолдлыг тамхи татахгүй байх, давс болон ханасан өөх тосыг багасгах, жимс ногоо түлхүү хэрэглэх, тогтмол хөдөлгөөн хийх замаар бууруулах боломжтой.",
            whyItMattersMn = "ДЭМБ-ын мэдээллээр зүрх судасны өвчин нь дэлхий дахинд нас баралтын тэргүүлэх шалтгаан хэвээр байгаа бөгөөд эрт илрүүлэлт, амьдралын хэв маягийн өөрчлөлт хамгийн үр дүнтэй хамгаалалт болдог.",
            practicalStepsMn = listOf(
                "Даралт, холестерин, цусан дахь сахарын үзүүлэлтээ жилд дор хаяж 1–2 удаа шалгуулах",
                "Өдөр бүр 30 минут эрчимтэй алхах эсвэл дунд зэргийн хөдөлгөөн хийх",
                "Эмчийн заавар болон урьдчилан сэргийлэх үзлэгийг алгасахгүй байх"
            ),
            keywords = listOf("зүрх", "судас", "эрсдэл", "урьдчилан сэргийлэх", "дэмб", "үр дүн", "хамгаалах"),
            sourceUrl = "https://www.who.int/health-topics/cardiovascular-diseases"
        ),
        KnowledgeDoc(
            id = "who_hearts_package",
            titleMn = "ДЭМБ-ын HEARTS багц: Анхан шатны зүрх судасны хяналт",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.MEDICAL_CONSULTATION,
            summaryMn = "HEARTS техникийн багц нь эрүүл амьдралын хэв маягийн зөвлөгөө, цусны даралт ба чихрийн шижингийн хяналт, эрсдэлийн үнэлгээг анхан шатны тусламжид нэгтгэдэг.",
            whyItMattersMn = "Хувь хүн зөвхөн нэг үзүүлэлтээр бус даралт, нас, жин, бодисын солилцооны нийлбэр нөлөөгөөр эмчид хандаж үнэлүүлэх нь чухал.",
            practicalStepsMn = listOf(
                "Өрх, сумын эрүүл мэндийн төвд даралт болон анхан шатны шинжилгээ тогтмол өгөх",
                "Өөрийн даралтын тэмдэглэл хөтөлж эмчид үзүүлэхдээ авч очих",
                "Дураар эм уухгүй, мэргэжлийн эмчийн зөвлөгөөг дагах"
            ),
            keywords = listOf("эмч", "үнэлгээ", "hearts", "хяналт", "зөвлөгөө", "анхаарах"),
            sourceUrl = "https://www.who.int/publications/i/item/9789240001367"
        ),
        KnowledgeDoc(
            id = "who_hypertension_guide",
            titleMn = "Артерийн даралт ихсэх эмгэгийн тухай мэдлэг",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.BLOOD_PRESSURE,
            summaryMn = "Цусны даралт 140/90 мм.муб болон түүнээс дээш тогтмол гарах нь артерийн гипертензи буюу даралт ихсэлтийн шинж тэмдэг байж болно.",
            whyItMattersMn = "Даралт ихсэх нь олон жил шинж тэмдэггүй явагддаг тул 'чимээгүй аюул' гэж нэрлэгддэг ба зүрх, тархи, бөөрний судсанд ачаалал үүсгэдэг.",
            practicalStepsMn = listOf(
                "Даралтаа хэмжихийн өмнө 5 минут тайван сууж амрах",
                "Өглөө ба орой тогтмол цагт хоёр удаа хэмжиж дундаж утгыг тэмдэглэх",
                "Систолын даралт ≥140 эсвэл диастолын даралт ≥90 давтагдвал эмчид хандах"
            ),
            keywords = listOf("даралт", "систол", "диастол", "гипертензи", "140", "90", "хэмжих", "ap_hi", "ap_lo"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/hypertension"
        ),
        KnowledgeDoc(
            id = "moh_mn_hypertension",
            titleMn = "Монгол Улсын ЭМЯ: Артерийн гипертензийг эрт илрүүлэх зөвлөмж",
            organizationMn = "Эрүүл мэндийн яам (ЭМЯ)",
            category = RecommendationCategory.BLOOD_PRESSURE,
            summaryMn = "Монгол насанд хүрэгчдийн дунд давсны өндөр хэрэглээ болон цаг агаарын эрс тэс нөхцөл даралт хэлбэлзэхэд нөлөөлдөг тул тогтмол хяналт зайлшгүй шаардлагатай.",
            whyItMattersMn = "Монгол Улсад зүрх судасны өвчлөл, тархины цус харвалтын тохиолдлыг бууруулахад даралтыг эрт илрүүлж хянах нь тэргүүлэх зорилт юм.",
            practicalStepsMn = listOf(
                "Гэрийн нөхцөлд бугуйны бус бугалганы автомат даралтын аппарат ашиглах",
                "Давстай цай, давсалсан мах болон боловсруулсан хүнсээ багасгах",
                "Хүйтний улиралд дулаан хувцаслаж даралтын хэлбэлзлээс сэргийлэх"
            ),
            keywords = listOf("монгол", "эмя", "даралт", "цай", "давс", "хяналт", "гипертензи"),
            sourceUrl = "https://moh.gov.mn"
        ),
        KnowledgeDoc(
            id = "ncph_mn_salt_reduction",
            titleMn = "НЭМҮТ: Давсны хэрэглээг өдөрт 5 граммаас хэтрүүлэхгүй байх",
            organizationMn = "НЭМҮТ (Нийгмийн эрүүл мэндийн үндэсний төв)",
            category = RecommendationCategory.NUTRITION,
            summaryMn = "Өдөр тутмын хоол хүнс болон сүүтэй цайн дахь давсны хэмжээг багасгах нь цусны даралтыг бууруулах хамгийн энгийн арга юм.",
            whyItMattersMn = "НЭМҮТ-ийн судалгаагаар Монголчуудын давсны хэрэглээ ДЭМБ-ын зөвлөмж болох 5 граммаас 2 дахин их байдаг нь даралт ихсэх гол шалтгаан болдог.",
            practicalStepsMn = listOf(
                "Сүүтэй цайг давсгүй уух дадалд аажмаар шилжих",
                "Хоол хийхэд давсны оронд сармис, сонгино, гоньд, ногоон амтлагч ашиглах",
                "Хиам, лаазалсан бүтээгдэхүүн, бэлэн гоймонгийн хэрэглээг хязгаарлах"
            ),
            keywords = listOf("давс", "цай", "хоол", "шим тэжээл", "нэмүт", "даралт", "натри"),
            sourceUrl = "https://ncph.gov.mn"
        ),
        KnowledgeDoc(
            id = "who_sodium_intake",
            titleMn = "ДЭМБ-ын натри буюу давсны хэрэглээний удирдамж",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.NUTRITION,
            summaryMn = "Насанд хүрэгчид өдөрт 2 граммаас бага натри буюу 5 граммаас бага (1 цайны халбага) давс хэрэглэхийг зөвлөдөг.",
            whyItMattersMn = "Илүүдэл натри нь биед шингэн хуримтлуулж, цусны эзэлхүүн болон судасны хананы даралтыг шууд нэмэгдүүлдэг.",
            practicalStepsMn = listOf(
                "Хүнсний бүтээгдэхүүний шошгон дээрх натри/давсны агууламжийг шалгах",
                "Ширээн дээр давсны сав тавихгүй байх",
                "Калигаар баялаг шинэ ногоо, жимс, буурцагт ургамал түлхүү идэх"
            ),
            keywords = listOf("натри", "давс", "шошго", "жимс", "ногоо", "кали", "дэмб"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/salt-reduction"
        ),
        KnowledgeDoc(
            id = "who_healthy_diet",
            titleMn = "Зүрхэнд ээлтэй эрүүл хооллолтын зарчим",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.NUTRITION,
            summaryMn = "Өөх тос, транс өөх, нэмэлт чихэр багатай, эслэг болон ханаагүй өөх тосоор баялаг хооллолт нь цусан дахь өөх тос ба сахарыг тэнцвэржүүлнэ.",
            whyItMattersMn = "Ханасан өөх тос болон транс өөх нь муу холестериныг (LDL) өсгөж судсанд өөхөн товруу үүсэх нөхцөлийг бүрдүүлдэг.",
            practicalStepsMn = listOf(
                "Өдөрт дор хаяж 400 гр буюу 5 нэгж шинэ жимс, хүнсний ногоо идэх",
                "Өөхтэй махны оронд өөхгүй мах, загас, тахиа, буурцаг сонгох",
                "Шарсан хуурсан хоол болон чихэрлэг хийжүүлсэн ундаанаас татгалзах"
            ),
            keywords = listOf("хоол", "жимс", "ногоо", "өөх", "холестерин", "сахар", "жин", "бжи"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/healthy-diet"
        ),
        KnowledgeDoc(
            id = "who_cholesterol_lipids",
            titleMn = "Холестерин яагаад чухал вэ? Цусан дахь өөх тосны ойлголт",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.NUTRITION,
            summaryMn = "Холестерин нь эс болон даавар нийлэгжилтэд хэрэгтэй ч илүүдэл нь артерийн судасны дотор хананд хуримтлагдаж судас нарийсгах эрсдэлтэй.",
            whyItMattersMn = "Өндөр холестерин нь ихэвчлэн гаднаа зовиур өгдөггүй тул цусны шинжилгээгээр л илэрч, зүрхний шигдээс болон харвалтын эрсдэлтэй холбогддог.",
            practicalStepsMn = listOf(
                "Ханасан өөх (мал, цөцгийн тос, өөхтэй мах) ба транс өөхөөс зайлсхийх",
                "Овъёос, бүхэл үр тариа, самар, олив болон рапсын тос хэрэглэх",
                "Холестерины түвшин 2 эсвэл 3 гарсан бол эмчид хандаж липидийн нарийвчилсан шинжилгээ өгөх"
            ),
            keywords = listOf("холестерин", "өөх тос", "судас", "товруу", "ldl", "шинжилгээ"),
            sourceUrl = "https://www.who.int/data/gho/indicator-metadata-registry/imr-details/3236"
        ),
        KnowledgeDoc(
            id = "who_glucose_diabetes",
            titleMn = "Цусан дахь сахар (Глюкоз) ба зүрх судасны хамаарал",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.NUTRITION,
            summaryMn = "Цусан дахь глюкоз удаан хугацаанд өндөр байх нь цусны судсыг гэмтээж, зүрх судасны эмгэгийн магадлалыг эрс нэмэгдүүлдэг.",
            whyItMattersMn = "Сахрын илүүдэл ба чихрийн шижингийн урьтал байдал нь даралт ихсэх, холестерин өсөхтэй хавсарч зүрхэнд давхар ачаалал өгдөг.",
            practicalStepsMn = listOf(
                "Чихэрлэг ундаа, амттан, цагаан гурилан бүтээгдэхүүнийг хязгаарлах",
                "Өлөн үеийн цусан дахь сахрын хэмжээг тогтмол хянах",
                "Хоол идсэний дараа 15–20 минут алхах нь сахарын огцом өсөлтийг бууруулна"
            ),
            keywords = listOf("сахар", "глюкоз", "чихрийн шижин", "инсулин", "амттан", "gluc"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/diabetes"
        ),
        KnowledgeDoc(
            id = "who_physical_activity",
            titleMn = "ДЭМБ: Насанд хүрэгчдийн хөдөлгөөний зөвлөмж (150–300 минут)",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.PHYSICAL_ACTIVITY,
            summaryMn = "18–64 насны болон 65+ насанд хүрэгчид долоо хоногт дор хаяж 150–300 минут дунд зэргийн аэроб хөдөлгөөн хийхийг ДЭМБ зөвлөдөг.",
            whyItMattersMn = "Тогтмол хөдөлгөөн нь зүрхний булчинг чангаруулж, даралтыг бууруулж, сайн холестерин (HDL)-ийг нэмэгдүүлж, стресс тайлдаг.",
            practicalStepsMn = listOf(
                "Долоо хоногийн 5 өдөр, өдөрт 30 минут хурдан алхах эсвэл дугуй унах",
                "Суугаа ажилтай бол цаг тутам 5 минут босож сунгалт хийх",
                "Долоо хоногт 2 удаа булчин чангалах хөнгөн дасгал нэмэх"
            ),
            keywords = listOf("хөдөлгөөн", "дасгал", "алхалт", "спорт", "150 минут", "идэвхтэй", "active"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/physical-activity"
        ),
        KnowledgeDoc(
            id = "moh_mn_active_lifestyle",
            titleMn = "ЭМЯ ба НЭМҮТ: Хөдөлгөөний хомсдолоос сэргийлэх алхмууд",
            organizationMn = "ЭМЯ / НЭМҮТ",
            category = RecommendationCategory.PHYSICAL_ACTIVITY,
            summaryMn = "Өдөр тутмын алхалтын тоог нэмэгдүүлэх, лифтний оронд шатаар өгсөх зэрэг энгийн дадал нь зүрхний эрсдэлийг бууруулна.",
            whyItMattersMn = "Хотжилт болон суугаа ажлын хэв маягаас үүдэн 30–60 насны иргэдийн дунд хөдөлгөөний хомсдол өндөр байна.",
            practicalStepsMn = listOf(
                "Ажил, гэр хоёрын хооронд 1–2 буудал алхаж хэвших",
                "Өвлийн улиралд гэртээ эсвэл зааланд хөнгөн аэробик, сунгалт хийх",
                "Хэт их ачаалал авахаас өмнө зүрхний цохилт ба биеийн байдлаа ажиглах"
            ),
            keywords = listOf("эмя", "нэмүт", "хөдөлгөөн", "алхах", "шатаар", "суугаа"),
            sourceUrl = "https://ncph.gov.mn"
        ),
        KnowledgeDoc(
            id = "who_obesity_bmi",
            titleMn = "Биеийн жингийн индекс (БЖИ) ба хэвлийн таргалалт",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.LIFESTYLE,
            summaryMn = "БЖИ 25.0–29.9 бол илүүдэл жин, 30.0 ба түүнээс дээш бол таргалалт гэж үздэг бөгөөд Ази гаралтай хүмүүст бэлхүүсний тойрог мөн чухал үзүүлэлт болдог.",
            whyItMattersMn = "Илүүдэл жин нь цусны даралт, холестерин болон чихрийн шижин үүсэх эрсдэлийг зэрэг нэмэгдүүлдэг.",
            practicalStepsMn = listOf(
                "Жингээ огцом биш, долоо хоногт 0.5 кг орчмоор аажмаар бууруулах",
                "Оройн хоолыг унтахаас 3 цагийн өмнө хөнгөн идэх",
                "Тавагны тал хувийг хүнсний ногоогоор бүрдүүлэх"
            ),
            keywords = listOf("жин", "бжи", "bmi", "өндөр", "таргалалт", "илүүдэл жин"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/obesity-and-overweight"
        ),
        KnowledgeDoc(
            id = "who_tobacco_heart",
            titleMn = "Тамхи татах ба зүрх судасны эрсдэл",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.SMOKING,
            summaryMn = "Тамхинд агуулагдах никотин болон угаарын хий нь цусны судсыг агшааж, хүчилтөрөгчийн хангамжийг бууруулж, бүлэн үүсэх магадлалыг өсгөдөг.",
            whyItMattersMn = "Тамхи татах нь залуу болон дунд насныханд зүрхний титэм судасны өвчин үүсгэх хамгийн хүчтэй сэргийлж болох шалтгаан юм.",
            practicalStepsMn = listOf(
                "Тамхинаас гарах тодорхой өдрийг товлож гэр бүл, найз нөхдөдөө мэдэгдэх",
                "Тамхи татах хүсэл төрөх үед гүнзгий амьсгал авах, ус уух, алхах",
                "Дам тамхидалтаас гэр бүл, хүүхдүүдээ хамгаалах"
            ),
            keywords = listOf("тамхи", "никотин", "утаа", "гарч", "татгалзах", "smoke"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/tobacco"
        ),
        KnowledgeDoc(
            id = "moh_mn_tobacco_control",
            titleMn = "Монгол Улсын Тамхины хяналтын мэдээлэл ба дэмжлэг",
            organizationMn = "ЭМЯ / НЭМҮТ",
            category = RecommendationCategory.SMOKING,
            summaryMn = "Тамхинаас гарсны дараах эхний 1 жилд зүрхний титэм судасны өвчний эрсдэл тал хувиар буурдаг болохыг олон улсын судалгаа харуулжээ.",
            whyItMattersMn = "Электрон тамхи болон утаат тамхи аль аль нь никотин агуулдаг тул зүрхний цохилт ба даралтыг нэмэгдүүлдэг.",
            practicalStepsMn = listOf(
                "Өрхийн эмнэлэг болон сэтгэл зүйн зөвлөгөөний үйлчилгээ авах",
                "Тамхи татахыг өдөөдөг кофе, архи зэрэг зуршлыг түр хязгаарлах",
                "Никотин орлуулах эмчилгээ шаардлагатай эсэхийг эмчээс асуух"
            ),
            keywords = listOf("тамхи", "электрон тамхи", "эмя", "гарах", "зөвлөгөө"),
            sourceUrl = "https://moh.gov.mn"
        ),
        KnowledgeDoc(
            id = "who_alcohol_cardio",
            titleMn = "Согтууруулах ундаа ба зүрх судасны эрүүл мэнд",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.ALCOHOL,
            summaryMn = "Согтууруулах ундааг хэтрүүлэн хэрэглэх нь цусны даралтыг өсгөж, зүрхний хэм алдагдал болон зүрхний булчингийн сулрал үүсгэдэг.",
            whyItMattersMn = "ДЭМБ-аас эрүүл мэндэд эрсдэлгүй согтууруулах ундааны хэмжээ гэж байхгүйг сануулж, хэрэглээг аль болох бууруулахыг зөвлөдөг.",
            practicalStepsMn = listOf(
                "Согтууруулах ундаанаас бүрэн татгалзах эсвэл баяр ёслолоор ч хязгаарлах",
                "Архи уусны дараах даралт огцом өсөлтөөс болгоомжлох",
                "Даралтны эм ууж байгаа бол согтууруулах ундаа огт хэрэглэхгүй байх"
            ),
            keywords = listOf("архи", "согтууруулах ундаа", "хэм алдагдал", "даралт", "alco"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/alcohol"
        ),
        KnowledgeDoc(
            id = "moh_mn_alcohol_prevention",
            titleMn = "НЭМҮТ: Архины хор хөнөөлөөс сэргийлэх мэдээлэл",
            organizationMn = "НЭМҮТ",
            category = RecommendationCategory.ALCOHOL,
            summaryMn = "Бага хэмжээний архи ч элэг болон бодисын солилцоонд нөлөөлж, цусанд триглицерид буюу өөх тосны хэмжээг ихэсгэдэг.",
            whyItMattersMn = "Хоёрдогч даралт ихсэлт болон тархины харвалтын эрсдэлийг бууруулахад согтууруулах ундааг багасгах нь шууд нөлөөлнө.",
            practicalStepsMn = listOf(
                "Долоо хоногт архигүй өдрүүдийг тогтмол хадгалах буюу бүрэн зогсоох",
                "Халуун цай, жимсний шүүс, цэвэр усаар орлуулах",
                "Хэрэв хэрэглээгээ хянахад хүндрэлтэй бол мэргэжлийн тусламж авах"
            ),
            keywords = listOf("архи", "нэмүт", "триглицерид", "элэг", "зүрх"),
            sourceUrl = "https://ncph.gov.mn"
        ),
        KnowledgeDoc(
            id = "who_sleep_stress",
            titleMn = "Стресс ба нойрны чанар зүрхэнд хэрхэн нөлөөлдөг вэ?",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.LIFESTYLE,
            summaryMn = "Архаг стресс ба дутуу нойр нь кортизол, адреналин дааврыг ихэсгэж, зүрхний цохилт ба даралтыг удаан хугацаанд өндөр байлгадаг.",
            whyItMattersMn = "Насанд хүрэгчид хоногт 7–8 цаг чанартай унтах нь даралтыг шөнийн цагаар байгалийн жамаар буурахад тусалдаг.",
            practicalStepsMn = listOf(
                "Өдөр бүр тогтсон цагт унтаж, сэрэх хуваарь баримтлах",
                "Унтахаас 1 цагийн өмнө гар утас, дэлгэцийн хэрэглээг багасгах",
                "Гүнзгий амьсгал авах, байгальд алхах зэргээр стрессээ тайлах"
            ),
            keywords = listOf("нойр", "стресс", "амрах", "ядрах", "хэмнэл", "амьдралын хэв маяг"),
            sourceUrl = "https://www.who.int/news-room/questions-and-answers/item/stress"
        ),
        KnowledgeDoc(
            id = "who_emergency_symptoms",
            titleMn = "Яаралтай тусламж дуудах шинж тэмдэг (103)",
            organizationMn = "ДЭМБ (WHO) / ЭМЯ",
            category = RecommendationCategory.MEDICAL_CONSULTATION,
            summaryMn = "Цээжний голд шахах мэт өвдөлт, зүүн гар руу эсвэл эрүү рүү дамжих өвдөлт, гэнэт амьсгал давчдах, нүүр муруйх, хэл ээдрэх шинж илэрвэл яаралтай 103 дуудна уу.",
            whyItMattersMn = "Зүрхний шигдээс болон тархины харвалтын үед минутаар хэмжигдэх хугацаа амь насыг авардаг. ML загвар яаралтай байдлыг оношилж чадахгүй.",
            practicalStepsMn = listOf(
                "Цээжээр 10–15 минутаас дээш өвдөх, хүйтэн хөлс гарах үед шууд 103 залгах",
                "Гэнэт нүүрний нэг тал унжих, гар сулрах, яриа ойлгомжгүй болох үед яаралтай эмнэлэгт хандах",
                "Өөрөө машин барьж эмнэлэг рүү явахгүй байх"
            ),
            keywords = listOf("яаралтай", "103", "цээж өвдөх", "амьсгал", "харвалт", "шигдээс", "шинж тэмдэг"),
            sourceUrl = "https://www.who.int/news-room/fact-sheets/detail/cardiovascular-diseases-(cvds)"
        ),
        KnowledgeDoc(
            id = "moh_mn_preventive_checkup",
            titleMn = "Монгол Улс: Эрт илрүүлэг, урьдчилан сэргийлэх үзлэг",
            organizationMn = "Эрүүл мэндийн яам (ЭМЯ)",
            category = RecommendationCategory.MEDICAL_CONSULTATION,
            summaryMn = "30–60 насны иргэд харьяа эрүүл мэндийн байгууллагаараа дамжуулан үнэ төлбөргүй эрт илрүүлгийн багцад хамрагдаж даралт, сахар, өөх тосоо шалгуулах боломжтой.",
            whyItMattersMn = "Олон нийтэд чиглэсэн эрт илрүүлэг нь зүрх судасны эмгэгийг хүндрэл гарахаас өмнө илрүүлж хянах хамгийн бодит боломж юм.",
            practicalStepsMn = listOf(
                "Өрх болон сумын эмнэлэгтээ очиж эрт илрүүлгийн цаг авах",
                "Шинжилгээний өмнө 8–12 цаг өлөн байж сахар, холестериноо зөв хэмжүүлэх",
                "Хариугаа эмчтэй хамт уншиж, жилийн төлөвлөгөө гаргах"
            ),
            keywords = listOf("эрт илрүүлэг", "эмя", "шинжилгээ", "өрхийн эмч", "үзлэг", "30", "60"),
            sourceUrl = "https://moh.gov.mn"
        ),
        KnowledgeDoc(
            id = "who_ml_vs_clinical",
            titleMn = "AI ба ML үнэлгээ болон эмчийн оношийн ялгаа",
            organizationMn = "Зүрхээ мэд ЭМ-ийн боловсрол / ДЭМБ",
            category = RecommendationCategory.MEDICAL_CONSULTATION,
            summaryMn = "Машин сургалтын (ML) загвар нь статистик өгөгдөл дээр тулгуурлан ангиллын магадлалыг тооцоолдог туслах хэрэгсэл бөгөөд эмчийн эмнэлзүйн оношийг орлохгүй.",
            whyItMattersMn = "Зүрхний ЭКГ, эхокардиографи болон нарийвчилсан шинжилгээг зөвхөн эмч үнэлж эцсийн онош, эмчилгээг тогтооно.",
            practicalStepsMn = listOf(
                "ML загварын үр дүнг зөвхөн өөрийн эрүүл мэндийн анхаарах цэгийг харахад ашиглах",
                "Хэрэв үзүүлэлтүүд өндөр гарвал дотрын болон зүрхний эмчид үзүүлэх",
                "Эмчийн бичсэн эмийг дур мэдэн зогсоохгүй, солихгүй байх"
            ),
            keywords = listOf("ml", "ai", "онош", "таамаглал", "ялгаа", "үр дүн", "shap"),
            sourceUrl = "https://www.who.int/publications/i/item/9789240029200"
        ),
        KnowledgeDoc(
            id = "who_hydration_summer_winter",
            titleMn = "Шингэний хэрэглээ ба судасны эрүүл мэнд",
            organizationMn = "ДЭМБ (WHO)",
            category = RecommendationCategory.LIFESTYLE,
            summaryMn = "Өдөр бүр хангалттай цэвэр ус уух нь цусны зуурамтгай чанарыг хэвийн хадгалж, чихэрлэг ундааны хэрэглээг орлоход тусална.",
            whyItMattersMn = "Шингэн дутагдах эсвэл чихэрлэг ундаа хэтрүүлэн уух нь бодисын солилцоо болон цусны эргэлтэд сөрөг нөлөөтэй.",
            practicalStepsMn = listOf(
                "Чихэрлэг ундаа, жүүсний оронд цэвэр ус ууж хэвших",
                "Бөөр болон зүрхний дутагдалтай бол шингэний хэмжээг эмчтэйгээ зөвшилцөх",
                "Өглөө сэрсний дараа 1 аяга бүлээн ус уух"
            ),
            keywords = listOf("ус", "шингэн", "ундаа", "эрүүл хэв маяг", "цус"),
            sourceUrl = "https://www.who.int/health-topics/nutrition"
        ),
        KnowledgeDoc(
            id = "who_age_30_60_prevention",
            titleMn = "30–60 насны иргэдэд зориулсан зүрх хамгаалах төлөвлөгөө",
            organizationMn = "ДЭМБ (WHO) / ЭМЯ",
            category = RecommendationCategory.LIFESTYLE,
            summaryMn = "Дунд нас бол зүрх судасны эрсдэлийг эрт эргүүлж, эрүүл насжилтыг бий болгох хамгийн чухал алтан үе юм.",
            whyItMattersMn = "30–60 насанд ажил амьдралын ачаалал ихсэхийн зэрэгцээ даралт, сахар, жин аажмаар өсөх хандлагатай байдаг.",
            practicalStepsMn = listOf(
                "30+ насанд суурь даралт, жин, сахарын үзүүлэлтээ мэддэг байх",
                "40+ насанд липид болон зүрхний бичлэгийг тогтмол хийлгэх",
                "Гэр бүлээрээ эрүүл хооллолт, идэвхтэй амралтыг хэвшүүлэх"
            ),
            keywords = listOf("нас", "30", "40", "50", "60", "дунд нас", "төлөвлөгөө"),
            sourceUrl = "https://www.who.int/westernpacific/health-topics/cardiovascular-diseases"
        )
    )

    fun findById(id: String): KnowledgeDoc? = documents.firstOrNull { it.id == id }

    /**
     * Hybrid RAG retrieval: matches Mongolian/English query terms + boosts documents
     * aligned with the user's current cardiovascular assessment indicators when consented.
     */
    fun retrieveRelevantDocs(
        query: String,
        assessment: CardioAssessmentDoc?,
        includeAssessmentBoost: Boolean,
        topK: Int = 4
    ): List<KnowledgeDoc> {
        val tokens = query.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 }

        val scored = documents.map { doc ->
            var score = 0.0
            val searchable = (doc.titleMn + " " + doc.summaryMn + " " + doc.keywords.joinToString(" ")).lowercase()

            for (token in tokens) {
                if (doc.keywords.any { it.contains(token) || token.contains(it) }) {
                    score += 4.0
                } else if (searchable.contains(token)) {
                    score += 2.0
                }
            }

            if (includeAssessmentBoost && assessment != null) {
                if (assessment.systolicBp >= 130 || assessment.diastolicBp >= 85) {
                    if (doc.category == RecommendationCategory.BLOOD_PRESSURE) score += 2.5
                }
                if (assessment.cholesterolLevel >= 2 && doc.id == "who_cholesterol_lipids") {
                    score += 3.0
                }
                if (assessment.glucoseLevel >= 2 && doc.id == "who_glucose_diabetes") {
                    score += 3.0
                }
                if (assessment.smoking == 1L && doc.category == RecommendationCategory.SMOKING) {
                    score += 2.5
                }
                if (assessment.alcohol == 1L && doc.category == RecommendationCategory.ALCOHOL) {
                    score += 2.0
                }
                if (assessment.active == 0L && doc.category == RecommendationCategory.PHYSICAL_ACTIVITY) {
                    score += 2.5
                }
                if (assessment.bmi >= 25.0 && doc.id == "who_obesity_bmi") {
                    score += 2.0
                }
                if (query.contains("үр дүн", ignoreCase = true) || query.contains("анхаарах", ignoreCase = true)) {
                    if (doc.id == "who_ml_vs_clinical" || doc.id == "who_cvd_overview") score += 3.0
                }
            }

            doc to score
        }

        val ranked = scored.sortedByDescending { it.second }.map { it.first }
        return ranked.take(topK)
    }

    fun personalizedOrder(assessment: CardioAssessmentDoc?): List<KnowledgeDoc> {
        if (assessment == null) return documents
        return documents.sortedByDescending { doc ->
            var priority = 0
            if ((assessment.systolicBp >= 130 || assessment.diastolicBp >= 85) &&
                doc.category == RecommendationCategory.BLOOD_PRESSURE
            ) priority += 5
            if (assessment.cholesterolLevel >= 2 && doc.id == "who_cholesterol_lipids") priority += 5
            if (assessment.glucoseLevel >= 2 && doc.id == "who_glucose_diabetes") priority += 5
            if (assessment.smoking == 1L && doc.category == RecommendationCategory.SMOKING) priority += 5
            if (assessment.alcohol == 1L && doc.category == RecommendationCategory.ALCOHOL) priority += 4
            if (assessment.active == 0L && doc.category == RecommendationCategory.PHYSICAL_ACTIVITY) priority += 4
            if (assessment.bmi >= 25.0 && doc.id == "who_obesity_bmi") priority += 4
            if (assessment.predictedClass == 1L && doc.category == RecommendationCategory.MEDICAL_CONSULTATION) priority += 3
            priority
        }
    }
}
