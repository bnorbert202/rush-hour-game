package hu.jatek;

import java.util.Random;

public class LevelGenerator {

    private static final Random RANDOM = new Random();

    // Sorsol egyet a 6 előre összerakott, biztosan megoldható pálya közül
    public static GameBoard getRandomPresetLevel() {
        int levelIndex = RANDOM.nextInt(6) + 1;
        System.out.println(">> Selected preset level: #" + levelIndex);
        return getPresetLevel(levelIndex);
    }

    // Nehézségi szint alapján ad vissza pályát (1: Easy, 2: Medium, 3: Hard, 4: Impossible)
    public static GameBoard getLevelByDifficulty(int difficulty) {
        return switch (difficulty) {
            case 1 -> {
                int level = RANDOM.nextBoolean() ? 1 : 2;
                System.out.println(">> Difficulty: EASY (Preset #" + level + ")");
                yield getPresetLevel(level);
            }
            case 2 -> {
                int level = RANDOM.nextBoolean() ? 3 : 4;
                System.out.println(">> Difficulty: MEDIUM (Preset #" + level + ")");
                yield getPresetLevel(level);
            }
            case 3 -> {
                int level = RANDOM.nextBoolean() ? 5 : 6;
                System.out.println(">> Difficulty: HARD (Preset #" + level + ")");
                yield getPresetLevel(level);
            }
            default -> {
                System.out.println(">> Difficulty: IMPOSSIBLE (Maximum traffic jam!)");
                yield generateImpossibleLevel();
            }
        };
    }

    // Kézzel megtervezett pályák különböző nehézségi szintekkel
    public static GameBoard getPresetLevel(int levelNumber) {
        GameBoard board = new GameBoard(6, 6);

        switch (levelNumber) {
            case 1 -> {
                board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 1));
                board.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, 0, 0));
                board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, 0, 1));
                board.addVehicle(new Vehicle("C", 3, Orientation.VERTICAL, 1, 3));
                board.addVehicle(new Vehicle("D", 2, Orientation.HORIZONTAL, 4, 2));
                board.addVehicle(new Vehicle("E", 2, Orientation.VERTICAL, 4, 5));
            }
            case 2 -> {
                board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 0));
                board.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, 0, 2));
                board.addVehicle(new Vehicle("B", 2, Orientation.VERTICAL, 1, 4));
                board.addVehicle(new Vehicle("C", 2, Orientation.HORIZONTAL, 3, 3));
                board.addVehicle(new Vehicle("D", 3, Orientation.HORIZONTAL, 5, 1));
                board.addVehicle(new Vehicle("E", 2, Orientation.VERTICAL, 3, 0));
            }
            case 3 -> {
                board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 1));
                board.addVehicle(new Vehicle("A", 2, Orientation.VERTICAL, 0, 0));
                board.addVehicle(new Vehicle("B", 3, Orientation.HORIZONTAL, 0, 2));
                board.addVehicle(new Vehicle("C", 2, Orientation.VERTICAL, 1, 3));
                board.addVehicle(new Vehicle("D", 2, Orientation.VERTICAL, 1, 5));
                board.addVehicle(new Vehicle("E", 2, Orientation.HORIZONTAL, 3, 1));
                board.addVehicle(new Vehicle("F", 3, Orientation.HORIZONTAL, 4, 2));
                board.addVehicle(new Vehicle("G", 2, Orientation.VERTICAL, 4, 0));
            }
            case 4 -> {
                board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 0));
                board.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, 0, 3));
                board.addVehicle(new Vehicle("B", 3, Orientation.VERTICAL, 0, 5));
                board.addVehicle(new Vehicle("C", 2, Orientation.HORIZONTAL, 3, 2));
                board.addVehicle(new Vehicle("D", 2, Orientation.VERTICAL, 4, 2));
                board.addVehicle(new Vehicle("E", 3, Orientation.HORIZONTAL, 5, 3));
            }
            case 5 -> {
                board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 1));
                board.addVehicle(new Vehicle("A", 2, Orientation.VERTICAL, 0, 1));
                board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, 0, 2));
                board.addVehicle(new Vehicle("C", 3, Orientation.VERTICAL, 1, 4));
                board.addVehicle(new Vehicle("D", 2, Orientation.HORIZONTAL, 3, 0));
                board.addVehicle(new Vehicle("E", 2, Orientation.VERTICAL, 4, 3));
                board.addVehicle(new Vehicle("F", 2, Orientation.HORIZONTAL, 4, 4));
            }
            default -> {
                board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, 0));
                board.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, 0, 2));
                board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, 0, 3));
                board.addVehicle(new Vehicle("C", 2, Orientation.VERTICAL, 1, 5));
                board.addVehicle(new Vehicle("D", 2, Orientation.HORIZONTAL, 3, 1));
                board.addVehicle(new Vehicle("E", 3, Orientation.VERTICAL, 3, 4));
                board.addVehicle(new Vehicle("F", 2, Orientation.HORIZONTAL, 5, 0));
            }
        }

        return board;
    }

    // Véletlenszerű pályagenerátor minden új játékhoz
    public static GameBoard generateRandomLevel() {
        return buildRandomBoard(5, 3, 70);
    }

    // Impossible módhoz sűrű, sok kamionos dugót generálunk
    private static GameBoard generateImpossibleLevel() {
        return buildRandomBoard(9, 2, 45);
    }

    // Közös belső generáló metódus a különböző sűrűségű véletlen pályákhoz
    private static GameBoard buildRandomBoard(int minExtraVehicles, int extraRange, int carProbability) {
        GameBoard board = new GameBoard(6, 6);

        // A piros főautó mindig a 2-es sor bal feléről indul
        int redStartCol = RANDOM.nextInt(3);
        board.addVehicle(new Vehicle("X", 2, Orientation.HORIZONTAL, 2, redStartCol));

        // Teszünk elé legalább egy függőleges autót, hogy ne lehessen egyből kisétálni
        int blockerCol = redStartCol + 2 + RANDOM.nextInt(4 - redStartCol);
        int blockerRow = RANDOM.nextInt(3);
        board.addVehicle(new Vehicle("A", 2, Orientation.VERTICAL, blockerRow, blockerCol));

        String[] possibleIds = {"B", "C", "D", "E", "F", "G", "H", "I", "J", "K"};
        int targetVehicles = Math.min(possibleIds.length, minExtraVehicles + RANDOM.nextInt(extraRange));
        int addedCount = 0;
        int attempts = 0;

        // Maximum 300 próbálkozásból megpróbáljuk elhelyezni a járműveket átfedés nélkül
        while (addedCount < targetVehicles && attempts < 300) {
            attempts++;

            Orientation orientation = RANDOM.nextBoolean() ? Orientation.HORIZONTAL : Orientation.VERTICAL;
            int length = (RANDOM.nextInt(100) < carProbability) ? 2 : 3;

            int maxRow = (orientation == Orientation.VERTICAL) ? (6 - length) : 5;
            int maxCol = (orientation == Orientation.HORIZONTAL) ? (6 - length) : 5;

            int row = RANDOM.nextInt(maxRow + 1);
            int col = RANDOM.nextInt(maxCol + 1);

            // A 2-es sorba nem rakunk másik vízszintes járművet, mert az eltorlaszolná a kijáratot
            if (orientation == Orientation.HORIZONTAL && row == 2) {
                continue;
            }

            if (canPlaceVehicle(board, row, col, length, orientation)) {
                board.addVehicle(new Vehicle(possibleIds[addedCount], length, orientation, row, col));
                addedCount++;
            }
        }

        System.out.println(">> Generated board with " + (addedCount + 2) + " vehicles!");
        return board;
    }

    // Megnézi a foglaltsági térképen, hogy az új jármű minden mezője üres-e
    private static boolean canPlaceVehicle(GameBoard board, int row, int col, int length, Orientation orientation) {
        String[][] map = board.buildOccupiedMap();
        for (int i = 0; i < length; i++) {
            int r = (orientation == Orientation.HORIZONTAL) ? row : row + i;
            int c = (orientation == Orientation.HORIZONTAL) ? col + i : col;
            if (map[r][c] != null) {
                return false;
            }
        }
        return true;
    }
}