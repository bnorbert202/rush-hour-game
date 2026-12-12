package hu.jatek;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameBoardTest {

    @Test
    @DisplayName("A jatekos gyoz, ha az A auto eleri a jobb oldali kijaratot (10. oszlop, 2 hossz)")
    void testPlayerAWins() {
        Vehicle carA = new Vehicle("A", 2, 10, 2, Orientation.HORIZONTAL);
        GameBoard board = new GameBoard(List.of(carA));
        assertTrue(board.hasPlayerAWon());
        assertTrue(board.isGameWon());
    }

    @Test
    @DisplayName("Az AI gyoz, ha a B auto eleri a bal oldali kijaratot (0. oszlop)")
    void testPlayerBWins() {
        Vehicle carB = new Vehicle("B", 3, 0, 2, Orientation.HORIZONTAL);
        GameBoard board = new GameBoard(List.of(carB));
        assertTrue(board.hasPlayerBWon());
        assertTrue(board.isGameWon());
    }

    @Test
    @DisplayName("Foglaltsagi terkep es Value Object metodusok ellenorzese")
    void testOccupancyGridAndValueObjects() {
        Vehicle v1 = new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL);
        Vehicle v2 = new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL);
        assertEquals(v1, v2);
        assertEquals(v1.hashCode(), v2.hashCode());
        assertTrue(v1.toString().contains("A"));

        GameBoard board = new GameBoard(List.of(v1));
        char[][] grid = board.getOccupancyGrid();
        assertEquals('A', grid[2][1]);
        assertEquals('A', grid[2][2]);
        assertEquals('.', grid[0][0]);
        assertNotNull(board.renderBoard());
    }
}