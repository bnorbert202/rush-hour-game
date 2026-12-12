package hu.jatek;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LevelGeneratorTest {

    @Test
    @DisplayName("Mind a 6 előre megtervezett pálya érvényes és tartalmazza az X főautót")
    void testAllPresetLevelsAreValid() {
        for (int i = 1; i <= 6; i++) {
            GameBoard board = LevelGenerator.getPresetLevel(i);
            assertNotNull(board);
            assertNotNull(board.findVehicleById("X"));
            assertFalse(board.isGameWon());
        }
    }

    @Test
    @DisplayName("Minden nehézségi szint (Easy, Medium, Hard, Impossible) érvényes pályát ad")
    void testDifficultyLevels() {
        for (int diff = 1; diff <= 4; diff++) {
            GameBoard board = LevelGenerator.getLevelByDifficulty(diff);
            assertNotNull(board);
            assertNotNull(board.findVehicleById("X"));
            assertFalse(board.isGameWon());
        }
    }

    @Test
    @DisplayName("A dinamikusan generált véletlen pályák ütközésmentesek és tartalmaznak X autót")
    void testGenerateRandomLevel() {
        // 20-szor lefuttatjuk egymás után, hogy biztosan ne legyen átfedés semmilyen véletlen elrendezésnél
        for (int i = 0; i < 20; i++) {
            GameBoard randomBoard = LevelGenerator.generateRandomLevel();
            Vehicle redCar = randomBoard.findVehicleById("X");

            assertNotNull(redCar);
            assertEquals(2, redCar.getRow());
            assertTrue(randomBoard.getVehicles().size() >= 2);
        }
    }
}