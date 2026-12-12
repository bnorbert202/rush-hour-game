package hu.jatek;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameBoardTest {

    private GameBoard board;

    @BeforeEach
    void setUp() {
        board = new GameBoard(6, 6);
    }

    @Test
    @DisplayName("Jármű keresése azonosító alapján (kis- és nagybetű függetlenül)")
    void testFindVehicleById() {
        Vehicle redCar = new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 0);
        board.addVehicle(redCar);

        assertEquals(redCar, board.findVehicleById("X"));
        assertEquals(redCar, board.findVehicleById("x"));
        assertNull(board.findVehicleById("Z"));
    }

    @Test
    @DisplayName("Foglaltsági térkép pontosan jelöli a járművek helyét")
    void testBuildOccupiedMap() {
        board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 1));
        board.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, 0, 4));

        String[][] map = board.buildOccupiedMap();

        assertEquals("X", map[2][1]);
        assertEquals("X", map[2][2]);
        assertEquals("A", map[0][4]);
        assertEquals("A", map[1][4]);
        assertEquals("A", map[2][4]);
        assertNull(map[0][0]);
    }

    @Test
    @DisplayName("Győzelmi feltétel csak akkor igaz, ha az X autó a jobb szélen van")
    void testIsGameWon() {
        Vehicle redCar = new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 2);
        board.addVehicle(redCar);

        assertFalse(board.isGameWon());
        redCar.setCol(4);
        assertTrue(board.isGameWon());
    }
}