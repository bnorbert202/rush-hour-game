package hu.jatek;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelGeneratorTest {

    @Test
    @DisplayName("Alapertelmezett palya tartalmazza az A es B celautokat")
    void testDefaultLevelContainsBothHeroCars() {
        GameBoard board = new GameBoard(LevelGenerator.getDefaultTwoPlayerVehicles());
        assertNotNull(board.findVehicleById("A"));
        assertNotNull(board.findVehicleById("B"));
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
    }

    @Test
    @DisplayName("Nehezsegi szint alapjan generalt palya ervenyes es utkozesmentes")
    void testDifficultyGeneration() {
        for (int diff = 1; diff <= 4; diff++) {
            GameBoard board = LevelGenerator.generateByDifficulty(diff);
            assertNotNull(board.findVehicleById("A"));
            assertNotNull(board.findVehicleById("B"));
            assertFalse(board.isGameWon());
        }
    }
}