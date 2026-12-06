package com.example.model

enum class Direction(
    val turkishName: String,
    val shortLabel: String,
    val dx: Float,
    val dy: Float,
    val degrees: Float
) {
    KUZEY("Kuzey", "K", 0f, -1f, 0f),
    DOGU("Doğu", "D", 1f, 0f, 90f),
    GUNEY("Güney", "G", 0f, 1f, 180f),
    BATI("Batı", "B", -1f, 0f, 270f)
}

enum class BiomeType(val displayName: String) {
    KUMSAL("Altın Kumsal"),
    CAYIR("Güneşli Çayır"),
    ORMAN("Fısıldayan Orman"),
    TEPE("Yıldızlı Tepe"),
    SU("Derin Su")
}

enum class LandmarkType {
    START_CAMP,
    ANTHILL_MAIN,
    SUN_MEADOW_MAIN,
    POLARIS_PEAK_MAIN,
    TREASURE_CHEST,
    MOSS_TREE_FREE,
    MORNING_SUN_FREE,
    ANTHILL_FREE,
    EVENING_COVE_FREE,
    STAR_STONE_FREE
}

enum class NatureToolType {
    ANTHILL_MAGNIFIER,
    SUN_SHADOW_DIAL,
    POLARIS_TELESCOPE,
    MOSS_CLEANER
}

data class WorldLandmark(
    val id: String,
    val x: Float,
    val y: Float,
    val title: String,
    val biome: BiomeType,
    val landmarkType: LandmarkType,
    val questId: String? = null
)

data class Quest(
    val id: String,
    val title: String,
    val isMainStory: Boolean,
    val stageOrder: Int,
    val storyIntro: String,
    val natureLesson: String,
    val questionPrompt: String,
    val correctDirection: Direction,
    val successMessage: String,
    val nextMapClue: String,
    val toolType: NatureToolType,
    val badgeId: String,
    val badgeTitle: String,
    val badgeDescription: String,
    val rewardStars: Int,
    val posX: Float,
    val posY: Float
)

enum class SunTimeOfDay(val label: String, val hint: String) {
    SABAH("Sabah (Doğuş)", "Güneş sabahları Doğu'dan doğar, gölgeler Batı'ya uzar."),
    OGLE("Öğle (Tepe)", "Öğlen Türkiye'de gölgeler her zaman Kuzey yönünü gösterir."),
    AKSAM("Akşam (Batış)", "Güneş akşamları Batı'dan batar, gölgeler Doğu'ya uzar.")
}
