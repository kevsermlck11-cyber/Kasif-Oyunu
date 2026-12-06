package com.example

import com.example.data.WorldMapData
import com.example.model.Direction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allQuestsAndTreasureAreOnWalkableIslandTerrain() {
        assertTrue(WorldMapData.isPointWalkable(WorldMapData.START_X, WorldMapData.START_Y))
        assertTrue(WorldMapData.isPointWalkable(WorldMapData.TREASURE_X, WorldMapData.TREASURE_Y))

        WorldMapData.quests.forEach { quest ->
            assertTrue(
                "Quest ${quest.id} position must be walkable",
                WorldMapData.isPointWalkable(quest.posX, quest.posY)
            )
        }
    }

    @Test
    fun pondAndOuterOceanAreBlockedAsWater() {
        assertFalse(WorldMapData.isPointWalkable(0.02f, 0.02f))
        assertFalse(WorldMapData.isPointWalkable(0.58f, 0.45f))
        assertFalse(WorldMapData.isPointWalkable(0.28f, 0.74f))
    }

    @Test
    fun mainStorySequenceFollowsAccurateCardinalDirections() {
        val mainQuests = WorldMapData.quests.filter { it.isMainStory }.sortedBy { it.stageOrder }
        assertEquals(3, mainQuests.size)

        assertEquals(
            "Kuzey yönünde",
            WorldMapData.getRelativeDirectionHint(
                WorldMapData.START_X,
                WorldMapData.START_Y,
                mainQuests[0].posX,
                mainQuests[0].posY
            )
        )
        assertEquals(Direction.KUZEY, mainQuests[0].correctDirection)

        assertEquals(
            "Doğu yönünde",
            WorldMapData.getRelativeDirectionHint(
                mainQuests[0].posX,
                mainQuests[0].posY,
                mainQuests[1].posX,
                mainQuests[1].posY
            )
        )
        assertEquals(Direction.DOGU, mainQuests[1].correctDirection)

        assertEquals(
            "Kuzey yönünde",
            WorldMapData.getRelativeDirectionHint(
                mainQuests[1].posX,
                mainQuests[1].posY,
                mainQuests[2].posX,
                mainQuests[2].posY
            )
        )
        assertEquals(Direction.KUZEY, mainQuests[2].correctDirection)

        assertEquals(
            "Batı yönünde",
            WorldMapData.getRelativeDirectionHint(
                mainQuests[2].posX,
                mainQuests[2].posY,
                WorldMapData.TREASURE_X,
                WorldMapData.TREASURE_Y
            )
        )
    }

    @Test
    fun freeQuestsAllHaveDistinctLocations() {
        val freeQuests = WorldMapData.quests.filter { !it.isMainStory }
        assertEquals(5, freeQuests.size)
        val coords = WorldMapData.quests.map { it.posX to it.posY }.toSet()
        assertEquals(WorldMapData.quests.size, coords.size)
    }
}
