package hu.jatek;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MovementValidatorTest {

    private MovementValidator validator;
    private GameBoard board;
    private Vehicle carA;
    private Vehicle truckC;

    @BeforeEach
    void setUp() {
        validator = new MovementValidator();
        carA = new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL);
        truckC = new Vehicle("C", 1, 4, 3, Orientation.VERTICAL);
        board = new GameBoard(List.of(carA, truckC));
    }

    @Test
    @DisplayName("Ervenyes vizszintes lepes szabad mezore")
    void testValidHorizontalMove() {
        Move move = new Move(carA, 2, 2);
        assertDoesNotThrow(() -> validator.validate(board, move));
    }

    @Test
    @DisplayName("Utkozes masik jarmuvel es atugras tiltasa")
    void testCollisionAndJumpPrevented() {
        Move move = new Move(carA, 2, 5);
        assertThrows(MovementValidatorException.class, () -> validator.validate(board, move));
    }

    @Test
    @DisplayName("Vizszintes jarmu fuggoleges mozgatasanak tiltasa")
    void testInvalidDirection() {
        Move move = new Move(carA, 3, 1);
        assertThrows(MovementValidatorException.class, () -> validator.validate(board, move));
    }

    @Test
    @DisplayName("Palya hataran kivuli lepes tiltasa")
    void testOutOfBounds() {
        Move move = new Move(carA, 2, 11);
        assertThrows(MovementValidatorException.class, () -> validator.validate(board, move));
    }
}