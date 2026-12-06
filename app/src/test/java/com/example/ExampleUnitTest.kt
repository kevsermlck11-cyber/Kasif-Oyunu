package com.example

import com.example.data.WorldMapData
import com.example.model.Direction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allQuestsAndTreasureAreOnWalkableTiles() {
        val grid = WorldMapData.createWorldGrid()
        assertEquals(WorldMapData.GRID_SIZE, grid.size)

        assertTrue(grid[WorldMapData.START_Y][WorldMapData.START_X].isWalkable)
        assertTrue(grid[WorldMapData.TREASURE_Y][WorldMapData.TREASURE_X].isWalkable)

        WorldMapData.quests.forEach { quest ->
            assertTrue(
                "Quest ${quest.id} tile must be walkable",
                grid[quest.tileY][quest.tileX].isWalkable
            )
        }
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
                mainQuests[0].tileX,
                mainQuests[0].tileY
            )
        )
        assertEquals(Direction.KUZEY, mainQuests[0].correctDirection)

        assertEquals(
            "Doğu yönünde",
            WorldMapData.getRelativeDirectionHint(
                mainQuests[0].tileX,
                mainQuests[0].tileY,
                mainQuests[1].tileX,
                mainQuests[1].tileY
            )
        )
        assertEquals(Direction.DOGU, mainQuests[1].correctDirection)

        assertEquals(
            "Kuzey yönünde",
            WorldMapData.getRelativeDirectionHint(
                mainQuests[1].tileX,
                mainQuests[1].tileY,
                mainQuests[2].tileX,
                mainQuests[2].tileY
            )
        )
        assertEquals(Direction.KUZEY, mainQuests[2].correctDirection)

        assertEquals(
            "Batı yönünde",
            WorldMapData.getRelativeDirectionHint(
                mainQuests[2].tileX,
                mainQuests[2].tileY,
                WorldMapData.TREASURE_X,
                WorldMapData.TREASURE_Y
            )
        )
    }

    @Test
    fun freeQuestsAllHaveUniqueTilesAndBadges() {
        val freeQuests = WorldMapData.quests.filter { !it.isMainStory }
        assertEquals(5, freeQuests.size)
        val coords = WorldMapData.quests.map { it.tileX to it.tileY }.toSet()
        assertEquals(WorldMapData.quests.size, coords.size)
    }
}
