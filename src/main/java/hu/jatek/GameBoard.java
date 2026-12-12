package hu.jatek;

import java.util.ArrayList;
import java.util.List;

/**
 * A Rush Hour játéktábla állapotát, kirajzolását és győzelmi feltételeit kezelő osztály.
 */
public class GameBoard {

    public static final int DEFAULT_ROWS = 6;
    public static final int DEFAULT_COLS = 12;
    public static final int PLAYER_A_EXIT_ROW = 2;
    public static final int PLAYER_B_EXIT_ROW = 3;

    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;

    /**
     * Alapértelmezett 6x12-es kétszemélyes játéktábla létrehozása.
     *
     * @param vehicles a táblán szereplő járművek listája
     */
    public GameBoard(List<Vehicle> vehicles) {
        this(DEFAULT_ROWS, DEFAULT_COLS, vehicles);
    }

    /**
     * Egyedi méretű játéktábla létrehozása.
     *
     * @param rows     sorok száma
     * @param cols     oszlopok száma
     * @param vehicles a táblán szereplő járművek listája
     */
    public GameBoard(int rows, int cols, List<Vehicle> vehicles) {
        this.rows = rows;
        this.cols = cols;
        this.vehicles = new ArrayList<>(vehicles);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    /**
     * Megkeres egy járművet az azonosítója alapján (kis- és nagybetű érzéketlenül).
     *
     * @param id a keresett jármű azonosítója
     * @return a megtalált Vehicle objektum, vagy null ha nincs ilyen
     */
    public Vehicle findVehicleById(String id) {
        if (id == null) {
            return null;
        }
        for (Vehicle v : vehicles) {
            if (v.getId().equalsIgnoreCase(id.trim())) {
                return v;
            }
        }
        return null;
    }

    /**
     * Felépíti a 2D-s foglaltsági térképet az aktuális járműpozíciók alapján.
     *
     * @return karaktertömb, ahol '.' az üres mező, egyéb karakter a jármű azonosítója
     */
    public char[][] getOccupancyGrid() {
        char[][] grid = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = '.';
            }
        }
        for (Vehicle v : vehicles) {
            char symbol = v.getId().charAt(0);
            for (int i = 0; i < v.getLength(); i++) {
                int r = v.getOrientation() == Orientation.VERTICAL ? v.getRow() + i : v.getRow();
                int c = v.getOrientation() == Orientation.HORIZONTAL ? v.getCol() + i : v.getCol();
                if (r >= 0 && r < rows && c >= 0 && c < cols) {
                    grid[r][c] = symbol;
                }
            }
        }
        return grid;
    }

    /**
     * Ellenőrzi, hogy a humán játékos célautója ("A" vagy "X") elérte-e a jobb oldali kijáratot.
     *
     * @return true, ha a humán játékos nyert
     */
    public boolean hasPlayerAWon() {
        Vehicle carA = findVehicleById("A");
        if (carA == null) {
            carA = findVehicleById("X");
        }
        return carA != null
                && carA.getRow() == PLAYER_A_EXIT_ROW
                && (carA.getCol() + carA.getLength()) == cols;
    }

    /**
     * Ellenőrzi, hogy az AI ellenfél célautója ("B") elérte-e a bal oldali kijáratot (0. oszlop).
     *
     * @return true, ha az AI nyert
     */
    public boolean hasPlayerBWon() {
        Vehicle carB = findVehicleById("B");
        return carB != null
                && carB.getRow() == PLAYER_B_EXIT_ROW
                && carB.getCol() == 0;
    }

    /**
     * Bármelyik játékos győzelmét ellenőrzi.
     *
     * @return true, ha véget ért a játék győzelemmel
     */
    public boolean isGameWon() {
        return hasPlayerAWon() || hasPlayerBWon();
    }

    /**
     * Visszaadja a tábla szöveges reprezentációját 1-től indexelve (1..6 sor, 1..12 oszlop),
     * szellős oszlopközökkel, hogy a kétjegyű számok se folyjanak össze.
     *
     * @return formázott, keretezett táblaállás
     */
    public String renderBoard() {
        char[][] grid = getOccupancyGrid();
        StringBuilder sb = new StringBuilder();
        sb.append("           ");
        for (int c = 1; c <= cols; c++) {
            sb.append(String.format(" %-2d ", c));
        }
        sb.append("\n");
        sb.append("          +").append("----".repeat(cols)).append("+\n");

        for (int r = 0; r < rows; r++) {
            if (r == PLAYER_B_EXIT_ROW) {
                sb.append("EXIT_B  ");
            } else {
                sb.append("        ");
            }
            sb.append(r + 1).append(" |");
            for (int c = 0; c < cols; c++) {
                sb.append(" ").append(grid[r][c]).append("  ");
            }
            sb.append("|");
            if (r == PLAYER_A_EXIT_ROW) {
                sb.append(" -> EXIT_A");
            }
            sb.append("\n");
        }
        sb.append("          +").append("----".repeat(cols)).append("+\n");
        return sb.toString();
    }
}