package com.example.data

import com.example.model.BiomeType
import com.example.model.Direction
import com.example.model.LandmarkType
import com.example.model.MapTile
import com.example.model.NatureToolType
import com.example.model.Quest

object WorldMapData {

    const val GRID_SIZE = 8
    const val START_X = 3
    const val START_Y = 6
    const val TREASURE_X = 1
    const val TREASURE_Y = 1

    val quests: List<Quest> = listOf(
        // Ana Hikaye Görevi 1: Karınca Yuvası
        Quest(
            id = "main_1_anthill",
            title = "Büyük Karınca Yuvası",
            isMainStory = true,
            stageOrder = 1,
            storyIntro = "Pıtır heyecanla kanat çırptı: 'Bak Efe! Orman girişinde dev bir karınca yuvası var. Büyütecini çıkarıp toprağı ve yuva ağzını inceleyelim!'",
            natureLesson = "Karıncalar soğuk kuzey rüzgârından korunmak için toprağı Kuzey tarafına yığar, yuva kapısını sıcak Güney'e açar.",
            questionPrompt = "Büyüteçle gördüğün bu yığma toprak yığını hangi yönü gösterir?",
            correctDirection = Direction.KUZEY,
            successMessage = "Harika gözlem! Karınca yuvasının toprak yığını Kuzey'i gösterdi.",
            nextMapClue = "Haritana dokun! Güneş Saati Çayırı buranın DOĞU tarafında. Doğuya doğru yürü!",
            toolType = NatureToolType.ANTHILL_MAGNIFIER,
            badgeId = "badge_ant_friend",
            badgeTitle = "Karınca Dostu",
            badgeDescription = "Karınca yuvasının toprak yığınına bakarak Kuzey'i buldun.",
            rewardStars = 2,
            tileX = 3,
            tileY = 4
        ),
        // Ana Hikaye Görevi 2: Güneşin Yönü
        Quest(
            id = "main_2_sun",
            title = "Güneş Saati Çayırı",
            isMainStory = true,
            stageOrder = 2,
            storyIntro = "Güneşli çayırdaki taş gölge çubuğuna ulaştın! Güneşin gün içindeki hareketini izleyerek yönümüzü kesinleştirelim.",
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
            tileX = 6,
            tileY = 4
        ),
        // Ana Hikaye Görevi 3: Kutup Yıldızı
        Quest(
            id = "main_3_polaris",
            title = "Yıldızlı Tepe Gözlemevi",
            isMainStory = true,
            stageOrder = 3,
            storyIntro = "Yıldızlı Tepe'ye tırmandın! Gece gökyüzü ışıl ışıl. Dürbününü kaydırarak Büyük Ayı'yı ve parlayan Kutup Yıldızı'nı bul.",
            natureLesson = "Kutup Yıldızı (Demirkazık) geceleri gökyüzünde yerini hiç değiştirmez ve daima Kuzey yönünü gösterir.",
            questionPrompt = "Dürbünde parlayan Kutup Yıldızı hangi yönü gösterir?",
            correctDirection = Direction.KUZEY,
            successMessage = "Muhteşem! Kutup Yıldızı sayesinde Kuzey'i şaşmadan buldun.",
            nextMapClue = "Son adım! Büyük Hazine Sandığı Yıldızlı Tepe'nin BATI tarafındaki Gizli Koy'da!",
            toolType = NatureToolType.POLARIS_TELESCOPE,
            badgeId = "badge_star_finder",
            badgeTitle = "Yıldız Rehberi",
            badgeDescription = "Dürbünle Kutup Yıldızı'nı bulup gece yönünü tayin ettin.",
            rewardStars = 3,
            tileX = 6,
            tileY = 1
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
            tileX = 1,
            tileY = 5
        ),
        // Serbest Görev 2: Sabah Güneşi Kayalığı
        Quest(
            id = "free_morning_sun",
            title = "Sabah Güneşi Kayalığı",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Doğu sahilindeki kayalıklarda sabah güneşinin denizden yükselişini izliyorsun.",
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
            tileX = 5,
            tileY = 6
        ),
        // Serbest Görev 3: Minik Karınca Kolonisi
        Quest(
            id = "free_anthill_south",
            title = "Minik Karınca Kolonisi",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Kuzeybatı ormanında çalışkan karıncaların giriş kapısını inceliyorsun.",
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
            tileX = 1,
            tileY = 3
        ),
        // Serbest Görev 4: Gün Batımı Koyu
        Quest(
            id = "free_evening_cove",
            title = "Gün Batımı Koyu",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Batı kıyısında güneş denizin üzerine doğru yavaşça alçalıyor.",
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
            tileX = 0,
            tileY = 4
        ),
        // Serbest Görev 5: Kutup Taşı Anıtı
        Quest(
            id = "free_star_stone",
            title = "Kutup Taşı Anıtı",
            isMainStory = false,
            stageOrder = 0,
            storyIntro = "Serbest Görev! Adanın en kuzey sırtındaki eski taş anıtı yıldızlara bakarak hizalayalım.",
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
            tileX = 4,
            tileY = 0
        )
    )

    val questById: Map<String, Quest> = quests.associateBy { it.id }

    fun createWorldGrid(): List<List<MapTile>> {
        val waterCoords = setOf(
            0 to 0, 7 to 0, 0 to 7, 7 to 7,
            2 to 2, 4 to 3, 4 to 5
        )
        val questByCoord = quests.associateBy { it.tileX to it.tileY }

        return List(GRID_SIZE) { y ->
            List(GRID_SIZE) { x ->
                val coord = x to y
                val quest = questByCoord[coord]
                val biome = when {
                    coord in waterCoords -> BiomeType.SU
                    y <= 1 -> BiomeType.TEPE
                    y >= 6 || x == 0 -> BiomeType.KUMSAL
                    x >= 5 -> BiomeType.CAYIR
                    else -> BiomeType.ORMAN
                }
                val landmark = when {
                    x == START_X && y == START_Y -> LandmarkType.START_CAMP
                    x == TREASURE_X && y == TREASURE_Y -> LandmarkType.TREASURE_CHEST
                    quest != null -> when (quest.id) {
                        "main_1_anthill" -> LandmarkType.ANTHILL_MAIN
                        "main_2_sun" -> LandmarkType.SUN_MEADOW_MAIN
                        "main_3_polaris" -> LandmarkType.POLARIS_PEAK_MAIN
                        "free_moss_tree" -> LandmarkType.MOSS_TREE_FREE
                        "free_morning_sun" -> LandmarkType.MORNING_SUN_FREE
                        "free_anthill_south" -> LandmarkType.ANTHILL_FREE
                        "free_evening_cove" -> LandmarkType.EVENING_COVE_FREE
                        "free_star_stone" -> LandmarkType.STAR_STONE_FREE
                        else -> LandmarkType.NONE
                    }
                    else -> LandmarkType.NONE
                }
                val title = when (landmark) {
                    LandmarkType.START_CAMP -> "Başlangıç Kampı"
                    LandmarkType.TREASURE_CHEST -> "Gizli Koy Hazinesi"
                    else -> quest?.title ?: biome.displayName
                }
                MapTile(
                    x = x,
                    y = y,
                    biome = if (x == TREASURE_X && y == TREASURE_Y) BiomeType.KUMSAL else biome,
                    title = title,
                    landmark = landmark,
                    questId = quest?.id
                )
            }
        }
    }

    fun getRelativeDirectionHint(fromX: Int, fromY: Int, toX: Int, toY: Int): String {
        val dx = toX - fromX
        val dy = toY - fromY
        if (dx == 0 && dy == 0) return "Tam hedefin üzerindesin!"

        val vertical = when {
            dy < 0 -> "Kuzey"
            dy > 0 -> "Güney"
            else -> ""
        }
        val horizontal = when {
            dx > 0 -> "Doğu"
            dx < 0 -> "Batı"
            else -> ""
        }
        return when {
            vertical.isNotEmpty() && horizontal.isNotEmpty() -> "$vertical-$horizontal yönünde"
            vertical.isNotEmpty() -> "$vertical yönünde"
            else -> "$horizontal yönünde"
        }
    }
}
