package hu.jatek;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AiOpponentTest {

    @Test
    @DisplayName("Az ellenfél nem mozdítja el sem a játékos X autóját, sem a játékos által utoljára tolt járművet")
    void testAiOpponentRespectsCooldownAndPlayerCar() {
        GameBoard board = LevelGenerator.getPresetLevel(1);
        Vehicle redCar = board.findVehicleById("X");
        Vehicle protectedCar = board.findVehicleById("E");

        int initialRedCol = redCar.getCol();
        int initialERow = protectedCar.getRow();

        // 1. körben lép az AI, de az "E" járműhöz nem nyúlhat, mert azt mozgatta a játékos
        AiOpponent.makeMove(board, "E", 1);

        assertEquals(initialRedCol, redCar.getCol());
        assertEquals(initialERow, protectedCar.getRow());
    }
}