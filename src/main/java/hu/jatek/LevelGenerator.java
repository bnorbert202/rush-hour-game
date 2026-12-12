package hu.jatek;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Kétszemélyes (6x12) és egyedi nehézségű pályák előállításáért felelős osztály.
 */
public class LevelGenerator {

    private static final Random RANDOM = new Random();

    /**
     * Alapértelmezett kétszemélyes pálya (akkor használjuk, ha nincs külső bemeneti fájl).
     *
     * @return a kiindulási járművek listája
     */
    public static List<Vehicle> getDefaultTwoPlayerVehicles() {
        List<Vehicle> list = new ArrayList<>();
        list.add(new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL));
        list.add(new Vehicle("B", 3, 9, 2, Orientation.HORIZONTAL));
        list.add(new Vehicle("C", 1, 4, 3, Orientation.VERTICAL));
        list.add(new Vehicle("D", 0, 6, 3, Orientation.VERTICAL));
        list.add(new Vehicle("E", 2, 7, 2, Orientation.VERTICAL));
        list.add(new Vehicle("F", 4, 2, 2, Orientation.HORIZONTAL));
        list.add(new Vehicle("G", 0, 2, 2, Orientation.VERTICAL));
        list.add(new Vehicle("H", 3, 5, 2, Orientation.VERTICAL));
        return list;
    }

    /**
     * Nehézségi szint (1-4) alapján generál garantáltan ütközésmentes 6x12-es pályát.
     *
     * @param difficulty 1 = Easy, 2 = Medium, 3 = Hard, 4 = Impossible
     * @return a generált GameBoard
     */
    public static GameBoard generateByDifficulty(int difficulty) {
        int extraObstacles = switch (difficulty) {
            case 1 -> 2;
            case 2 -> 5;
            case 3 -> 8;
            default -> 11;
        };

        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL));
        vehicles.add(new Vehicle("B", 3, 9, 2, Orientation.HORIZONTAL));
        // Alap akadályok a két sáv között
        vehicles.add(new Vehicle("C", 1, 5, 3, Orientation.VERTICAL));
        vehicles.add(new Vehicle("D", 2, 7, 3, Orientation.VERTICAL));

        char nextId = 'E';
        int attempts = 0;
        while (vehicles.size() < 4 + extraObstacles && attempts < 300) {
            attempts++;
            Orientation orientation = RANDOM.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            int length = RANDOM.nextBoolean() ? 2 : 3;
            int maxRow = orientation == Orientation.VERTICAL ? GameBoard.DEFAULT_ROWS - length : GameBoard.DEFAULT_ROWS - 1;
            int maxCol = orientation == Orientation.HORIZONTAL ? GameBoard.DEFAULT_COLS - length : GameBoard.DEFAULT_COLS - 1;

            int r = RANDOM.nextInt(maxRow + 1);
            int c = RANDOM.nextInt(maxCol + 1);

            // Ne rakjunk vízszintes autót a két célsorba, hogy megoldható maradjon
            if (orientation == Orientation.HORIZONTAL && (r == GameBoard.PLAYER_A_EXIT_ROW || r == GameBoard.PLAYER_B_EXIT_ROW)) {
                continue;
            }

            if (isAreaFree(vehicles, r, c, length, orientation)) {
                vehicles.add(new Vehicle(String.valueOf(nextId), r, c, length, orientation));
                nextId++;
                if (nextId > 'Z') {
                    break;
                }
            }
        }
        return new GameBoard(vehicles);
    }

    private static boolean isAreaFree(List<Vehicle> existing, int row, int col, int length, Orientation orientation) {
        for (int i = 0; i < length; i++) {
            int checkR = orientation == Orientation.VERTICAL ? row + i : row;
            int checkC = orientation == Orientation.HORIZONTAL ? col + i : col;
            for (Vehicle v : existing) {
                for (int j = 0; j < v.getLength(); j++) {
                    int vr = v.getOrientation() == Orientation.VERTICAL ? v.getRow() + j : v.getRow();
                    int vc = v.getOrientation() == Orientation.HORIZONTAL ? v.getCol() + j : v.getCol();
                    if (vr == checkR && vc == checkC) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}