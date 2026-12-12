package hu.jatek;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiOpponentTest {

    @Test
    @DisplayName("Az AI nem mozgatja el sem az A celautot, sem a jatekos altal utoljara tolt jarmuvet")
    void testAiRespectsRestrictions() {
        Vehicle carA = new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL);
        Vehicle carB = new Vehicle("B", 3, 9, 2, Orientation.HORIZONTAL);
        Vehicle carC = new Vehicle("C", 1, 4, 3, Orientation.VERTICAL);

        GameBoard board = new GameBoard(List.of(carA, carB, carC));
        MovementValidator validator = new MovementValidator();

        Move aiMove = AiOpponent.makeMove(board, validator, "C");
        assertNotNull(aiMove);
        assertEquals("B", aiMove.getVehicle().getId());
        assertEquals(1, carA.getCol());
        assertEquals(1, carC.getRow());
    }
}