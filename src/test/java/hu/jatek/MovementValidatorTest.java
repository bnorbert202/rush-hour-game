package hu.jatek;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MovementValidatorTest {

    private GameBoard board;
    private Vehicle horizontalCar;
    private Vehicle verticalTruck;

    // Minden teszt előtt tiszta táblát állítunk fel ugyanazzal a 2 járművel
    @BeforeEach
    void setUp() {
        board = new GameBoard(6, 6);
        horizontalCar = new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 1);
        verticalTruck = new Vehicle("A", 3, Orientation.VERTICAL, 0, 4);
        board.addVehicle(horizontalCar);
        board.addVehicle(verticalTruck);
    }

    @Test
    @DisplayName("Érvényes vízszintes lépés nem dob kivételt")
    void testValidHorizontalMove() {
        Move validMove = new Move(horizontalCar, 2, 2);
        assertDoesNotThrow(() -> MovementValidator.validateMove(validMove, board));
    }

    @Test
    @DisplayName("Érvényes függőleges lépés nem dob kivételt")
    void testValidVerticalMove() {
        Move validMove = new Move(verticalTruck, 3, 4);
        assertDoesNotThrow(() -> MovementValidator.validateMove(validMove, board));
    }

    @Test
    @DisplayName("Vízszintes jármű nem léphet másik sorba")
    void testHorizontalVehicleCannotMoveVertically() {
        Move invalidMove = new Move(horizontalCar, 3, 1);
        MovementValidatorException ex = assertThrows(
                MovementValidatorException.class,
                () -> MovementValidator.validateMove(invalidMove, board)
        );
        assertTrue(ex.getMessage().contains("Horizontal vehicle"));
    }

    @Test
    @DisplayName("Függőleges jármű nem léphet másik oszlopba")
    void testVerticalVehicleCannotMoveHorizontally() {
        Move invalidMove = new Move(verticalTruck, 0, 3);
        MovementValidatorException ex = assertThrows(
                MovementValidatorException.class,
                () -> MovementValidator.validateMove(invalidMove, board)
        );
        assertTrue(ex.getMessage().contains("Vertical vehicle"));
    }

    @Test
    @DisplayName("Jármű nem léphet ki a tábla határain kívülre")
    void testMoveOutOfBoundsThrowsException() {
        Move moveLeftOut = new Move(horizontalCar, 2, -1);
        Move moveDownOut = new Move(verticalTruck, 4, 4);

        assertThrows(MovementValidatorException.class, () -> MovementValidator.validateMove(moveLeftOut, board));
        assertThrows(MovementValidatorException.class, () -> MovementValidator.validateMove(moveDownOut, board));
    }

    @Test
    @DisplayName("Ütközés más járművel (akár átugrásnál is) kivételt dob")
    void testCollisionThrowsException() {
        // Az X autó át akarna ugrani a 4-es oszlopban álló A kamionon
        Move collisionMove = new Move(horizontalCar, 2, 3);

        MovementValidatorException ex = assertThrows(
                MovementValidatorException.class,
                () -> MovementValidator.validateMove(collisionMove, board)
        );
        assertTrue(ex.getMessage().contains("Collision"));
    }

    @Test
    @DisplayName("Győzelmi feltétel helyesen érzékeli, ha az X autó eléri a kijáratot")
    void testWinCondition() {
        assertFalse(board.isGameWon());
        horizontalCar.setCol(4);
        assertTrue(board.isGameWon());
    }
}