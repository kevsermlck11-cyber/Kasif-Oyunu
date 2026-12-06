package com.example.data

import com.example.model.BiomeType
import com.example.model.Direction
import com.example.model.LandmarkType
import com.example.model.NatureToolType
import com.example.model.Quest
import com.example.model.WorldLandmark
import kotlin.math.abs
import kotlin.math.hypot

object WorldMapData {

    const val START_X = 0.48f
    const val START_Y = 0.78f
    const val TREASURE_X = 0.26f
    const val TREASURE_Y = 0.28f
    const val INTERACTION_RADIUS = 0.068f

    val quests: List<Quest> = listOf(
        // Ana Hikaye 1: Karınca Yuvası (Başlangıçtan Kuzeyde)
        Quest(
            id = "main_1_anthill",
            title = "Büyük Karınca Yuvası",
            isMainStory = true,
            stageOrder = 1,
            storyIntro = "Pıtır heyecanla kanat çırptı: 'Bak Efe! Orman patikasının kenarında dev bir karınca yuvası var. Büyütecini çıkarıp toprağı ve yuva kapısını inceleyelim!'",
            natureLesson = "Karıncalar soğuk kuzey rüzgârından korunmak için toprağı Kuzey tarafına yığar, yuva kapısını sıcak Güney'e açar.",
            questionPrompt = "Büyüteçle gördüğün bu yığma toprak yığını hangi yönü gösterir?",
            correctDirection = Direction.KUZEY,
            successMessage = "Harika gözlem! Karınca yuvasının toprak yığını Kuzey'i gösterdi.",
            nextMapClue = "Haritana dokun! Güneş Saati Çayırı buranın DOĞU tarafında. Çiçekli çayıra doğru yürü!",
            toolType = NatureToolType.ANTHILL_MAGNIFIER,
            badgeId = "badge_ant_friend",
            badgeTitle = "Karınca Dostu",
            badgeDescription = "Karınca yuvasının toprak yığınına bakarak Kuzey'i buldun.",
            rewardStars = 2,
            posX = 0.45f,
            posY = 0.50f
        ),
        // Ana Hikaye 2: Güneşin Yönü (Karınca yuvasının Doğusunda)
        Quest(
            id = "main_2_sun",
            title = "Güneş Saati Çayırı",
            isMainStory = true,
            stageOrder = 2,
            storyIntro = "Rengârenk kır çiçeklerinin ortasındaki taş gölge çubuğuna ulaştın! Güneşin gün içindeki hareketini izleyerek yönümüzü belirleyelim.",
            natureLesson = "Güneş sabah Doğu'dan doğar, akşam Batı'dan batar. Öğle vaktinde ise çubuğun gölgesi Kuzey'i gösterir!",
            questionPrompt = "Sabah güneşi her zaman hangi yönden doğar?",
            correctDirection = Direction.DOGU,
            successMessage = "Süpersin! Güneşin doğduğu yön Doğu, battığı yön ise Batı'dır.",
            nextMapClue = "Akşam oluyor! Yıldızlı Tepe Gözlemevi bulunduğun çayırın KUZEY tarafında!",
            toolType = NatureToolType.SUN_SHADOW_DIAL,
            badgeId = "badge_sun_watcher",
            badgeTitle = "Güneş Gözlemcisi",
            badgeDescription = "Güneşin doğuşu ve gölge boyuyla yönünü buldun.",
            rewardStars = 2,
            posX = 0.76f,
            posY = 0.50f
        ),
        // Ana Hikaye 3: Kutup Yıldızı (Çayırın Kuzeyinde)
        Quest(
            id = "main_3_polaris",
            title = "Yıldızlı Tepe Gözlemevi",
            isMainStory = true,
            stageOrder = 3,
            storyIntro = "Kayalık tepeye tırmandın! Gece gökyüzü ışıl ışıl. Dürbününü kaydırarak Büyük Ayı'yı ve parlayan Kutup Yıldızı'nı bul.",
            natureLesson = "Kutup Yıldızı (Demirkazık) geceleri gökyüzünde yerini hiç değiştirmez ve daima Kuzey yönünü gösterir.",
            questionPrompt = "Dürbünde parlayan Kutup Yıldızı hangi yönü gösterir?",
            correctDirection = Direction.KUZEY,
            successMessage = "Muhteşem! Kutup Yıldızı sayesinde Kuzey'i şaşmadan buldun.",
            nextMapClue = "Son adım! Büyük Hazine Sandığı Yıldızlı Tepe'nin BATI tarafındaki Gizli Orman Kovuğu'nda!",
            toolType = NatureToolType.POLARIS_TELESCOPE,
            badgeId = "badge_star_finder",
            badgeTitle = "Yıldız Rehberi",
            badgeDescription = "Dürbünle Kutup Yıldızı'nı bulup gece yönünü tayin ettin.",
            rewardStars = 3,
            posX = 0.70f,
            posY = 0.25f
        ),
        // Serbest Görev 1: Yosunlu Ağaç
        Quest(
            id = "free_moss_tree",
            title = "Yosunlu Çınar Ağacı",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Ormanın derinliğinde gövdesi yemyeşil yosunlarla kaplı yaşlı bir çınar ağacı buldun.",
            natureLesson = "Ağaç gövdelerinin güneş az gören nemli tarafında yosunlar daha çok büyür; bu taraf genellikle Kuzey'dir.",
            questionPrompt = "Ağaçların ve kayaların yosun tutan tarafı hangi yönü gösterir?",
            correctDirection = Direction.KUZEY,
            successMessage = "Tebrikler! Yosunlu ağaç gövdesinin Kuzey'e baktığını öğrendin.",
            nextMapClue = "Serbest görevi tamamladın! Adadaki diğer doğa ipuçlarını veya ana hazineyi aramaya devam edebilirsin.",
            toolType = NatureToolType.MOSS_CLEANER,
            badgeId = "badge_moss_scout",
            badgeTitle = "Orman İzcisi",
            badgeDescription = "Ağaç yosunlarına bakarak Kuzey'i keşfettin.",
            rewardStars = 2,
            posX = 0.28f,
            posY = 0.44f
        ),
        // Serbest Görev 2: Sabah Güneşi Kayalığı
        Quest(
            id = "free_morning_sun",
            title = "Sabah Güneşi Kayalığı",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Doğu sahilindeki çiçekli kıyıda sabah güneşinin denizden yükselişini izliyorsun.",
            natureLesson = "Sabah sağ kolunu güneşin doğduğu Doğu'ya uzatırsan, önün Kuzey'i gösterir!",
            questionPrompt = "Sabah güneşi doğarken yüzümüzü güneşe dönersek baktığımız yön nedir?",
            correctDirection = Direction.DOGU,
            successMessage = "Harikasın! Sabah güneşi Doğu yönünü gösterir.",
            nextMapClue = "Yeni bir yıldız kazandın! Haritana bakıp başka serbest görevlere veya hazineye gidebilirsin.",
            toolType = NatureToolType.SUN_SHADOW_DIAL,
            badgeId = "badge_sunrise_explorer",
            badgeTitle = "Gün Doğumu Kaşifi",
            badgeDescription = "Sabah güneşinin yönünü okuyarak Doğu'yu işaretledin.",
            rewardStars = 2,
            posX = 0.78f,
            posY = 0.70f
        ),
        // Serbest Görev 3: Minik Karınca Kolonisi
        Quest(
            id = "free_anthill_south",
            title = "Minik Karınca Kolonisi",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Güneybatı orman patikasında çalışkan karıncaların giriş kapısını inceliyorsun.",
            natureLesson = "Karınca yuvalarının toprak yığını Kuzey'e, karıncaların girip çıktığı açık kapısı ise Güney'e bakar.",
            questionPrompt = "Karınca yuvasının açık giriş kapısı hangi yöne bakar?",
            correctDirection = Direction.GUNEY,
            successMessage = "Bravo! Karıncalar sıcak Güney yönüne bakan kapıyı kullanır.",
            nextMapClue = "Karınca kolonisinden 2 yıldız kazandın! Yola devam et.",
            toolType = NatureToolType.ANTHILL_MAGNIFIER,
            badgeId = "badge_south_keeper",
            badgeTitle = "Güney Gözcüsü",
            badgeDescription = "Karınca yuvasının giriş kapısının Güney'e baktığını buldun.",
            rewardStars = 2,
            posX = 0.35f,
            posY = 0.58f
        ),
        // Serbest Görev 4: Gün Batımı Koyu
        Quest(
            id = "free_evening_cove",
            title = "Gün Batımı Koyu",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Batı kıyısındaki yüksek burunda güneş denizin üzerine doğru yavaşça alçalıyor.",
            natureLesson = "Akşam vakti güneşin battığı ufuk çizgisi her zaman Batı yönünü gösterir.",
            questionPrompt = "Güneş akşamları hangi yönden batar?",
            correctDirection = Direction.BATI,
            successMessage = "Doğru bildin! Akşam güneşin battığı taraf Batı'dır.",
            nextMapClue = "Harika iş çıkardın! Haritanda parlayan diğer noktalara göz atabilirsin.",
            toolType = NatureToolType.SUN_SHADOW_DIAL,
            badgeId = "badge_sunset_sailor",
            badgeTitle = "Gün Batımı Kaptanı",
            badgeDescription = "Akşam güneşinin Batı'dan battığını doğruladın.",
            rewardStars = 2,
            posX = 0.16f,
            posY = 0.56f
        ),
        // Serbest Görev 5: Kutup Taşı Anıtı
        Quest(
            id = "free_star_stone",
            title = "Kutup Taşı Anıtı",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Adanın kuzeyindeki kayalık mağara önündeki eski taş anıtı yıldızlara bakarak hizalayalım.",
            natureLesson = "Bulutsuz gecelerde Büyük Ayı'nın uç yıldızları bizi doğrudan Kutup Yıldızı'na, yani Kuzey'e götürür.",
            questionPrompt = "Gece gökyüzünde yolunu kaybeden bir kaşif Kutup Yıldızı'nı bulursa hangi yönü bulmuş olur?",
            correctDirection = Direction.KUZEY,
            successMessage = "Tebrikler! Kutup Taşı Anıtı Kuzey'e kilitlendi.",
            nextMapClue = "Kuzey sırtı görevi tamamlandı! Yıldızlar seninle.",
            toolType = NatureToolType.POLARIS_TELESCOPE,
            badgeId = "badge_north_master",
            badgeTitle = "Kutup Yıldızı Ustası",
            badgeDescription = "Kutup Yıldızı'yla gece yön bulma görevini tamamladın.",
            rewardStars = 2,
            posX = 0.54f,
            posY = 0.24f
        )
    )

    val questById: Map<String, Quest> = quests.associateBy { it.id }

    val landmarks: List<WorldLandmark> = buildList {
        add(
            WorldLandmark(
                id = "start_camp",
                x = START_X,
                y = START_Y,
                title = "Başlangıç Kampı",
                biome = BiomeType.KUMSAL,
                landmarkType = LandmarkType.START_CAMP
            )
        )
        add(
            WorldLandmark(
                id = "treasure_chest",
                x = TREASURE_X,
                y = TREASURE_Y,
                title = "Gizli Orman Hazinesi",
                biome = BiomeType.ORMAN,
                landmarkType = LandmarkType.TREASURE_CHEST
            )
        )
        quests.forEach { q ->
            val type = when (q.id) {
                "main_1_anthill" -> LandmarkType.ANTHILL_MAIN
                "main_2_sun" -> LandmarkType.SUN_MEADOW_MAIN
                "main_3_polaris" -> LandmarkType.POLARIS_PEAK_MAIN
                "free_moss_tree" -> LandmarkType.MOSS_TREE_FREE
                "free_morning_sun" -> LandmarkType.MORNING_SUN_FREE
                "free_anthill_south" -> LandmarkType.ANTHILL_FREE
                "free_evening_cove" -> LandmarkType.EVENING_COVE_FREE
                else -> LandmarkType.STAR_STONE_FREE
            }
            add(
                WorldLandmark(
                    id = q.id,
                    x = q.posX,
                    y = q.posY,
                    title = q.title,
                    biome = describeBiomeAt(q.posX, q.posY),
                    landmarkType = type,
                    questId = q.id
                )
            )
        }
    }

    fun isPointWalkable(x: Float, y: Float): Boolean {
        // Outer elliptical island boundary
        val nx = (x - 0.50f) / 0.40f
        val ny = (y - 0.49f) / 0.39f
        if (nx * nx + ny * ny > 1.0f) return false

        // Southwest turquoise bay cove
        if (x in 0.14f..0.41f && y in 0.64f..0.85f) return false

        // Central lily-pad pond
        val px = (x - 0.58f) / 0.075f
        val py = (y - 0.45f) / 0.095f
        if (px * px + py * py <= 1.0f) return false

        return true
    }

    fun describeBiomeAt(x: Float, y: Float): BiomeType {
        if (!isPointWalkable(x, y)) return BiomeType.SU
        return when {
            y <= 0.31f && x >= 0.44f -> BiomeType.TEPE
            y >= 0.66f || x <= 0.19f -> BiomeType.KUMSAL
            x >= 0.65f -> BiomeType.CAYIR
            else -> BiomeType.ORMAN
        }
    }

    fun findNearestLandmark(x: Float, y: Float, maxRadius: Float = INTERACTION_RADIUS): WorldLandmark? {
        return landmarks
            .map { it to hypot(it.x - x, it.y - y) }
            .filter { (_, dist) -> dist <= maxRadius }
            .minByOrNull { (_, dist) -> dist }
            ?.first
    }

    fun getRelativeDirectionHint(fromX: Float, fromY: Float, toX: Float, toY: Float): String {
        val dx = toX - fromX
        val dy = toY - fromY
        if (hypot(dx, dy) < 0.05f) return "Tam hedefin üzerindesin!"

        val vertical = when {
            dy < -0.06f -> "Kuzey"
            dy > 0.06f -> "Güney"
            else -> ""
        }
        val horizontal = when {
            dx > 0.06f -> "Doğu"
            dx < -0.06f -> "Batı"
            else -> ""
        }

        // If one axis is strongly dominant, highlight the primary direction for 2nd graders
        return when {
            vertical.isNotEmpty() && horizontal.isNotEmpty() -> {
                if (abs(dy) > abs(dx) * 1.9f) {
                    "$vertical yönünde"
                } else if (abs(dx) > abs(dy) * 1.9f) {
                    "$horizontal yönünde"
                } else {
                    "$vertical-$horizontal yönünde"
                }
            }
            vertical.isNotEmpty() -> "$vertical yönünde"
            horizontal.isNotEmpty() -> "$horizontal yönünde"
            else -> "Çok yakınında!"
        }
    }
}
