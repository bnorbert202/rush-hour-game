package hu.jatek;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GameBoard board = null;
        boolean vsAiMode = false;

        System.out.println("=== RUSH HOUR PUZZLE GAME ===");

        // Főmenü: addig kérdez, amíg érvényes módot vagy kilépést nem kap
        while (board == null) {
            System.out.println("\nSelect game mode:");
            System.out.println("  [1] Random level from 6 preset maps");
            System.out.println("  [2] Dynamically generated random map (New every run!)");
            System.out.println("  [3] Select difficulty (Easy, Medium, Hard, Impossible)");
            System.out.println("  [4] Play against AI Opponent (Saboteur Bot)");
            System.out.println("  [5] Exit");
            System.out.print("Your choice (1-5): ");

            String mode = scanner.nextLine().trim();

            if ("5".equals(mode) || "0".equals(mode) || "exit".equalsIgnoreCase(mode) || "q".equalsIgnoreCase(mode)) {
                System.out.println("Exiting game. Goodbye!");
                scanner.close();
                return;
            } else if ("1".equals(mode)) {
                board = LevelGenerator.getRandomPresetLevel();
            } else if ("2".equals(mode)) {
                board = LevelGenerator.generateRandomLevel();
            } else if ("3".equals(mode)) {
                board = selectDifficultyMenu(scanner);
            } else if ("4".equals(mode)) {
                vsAiMode = true;
                board = LevelGenerator.getPresetLevel(1);
                System.out.println(">> VS AI MODE: After each of your moves, the AI will move another vehicle to block you!");
            } else {
                System.out.println(">> ERROR: Invalid choice! Please enter a number between 1 and 5.");
            }
        }

        int moveCount = 0;
        System.out.println("\nGoal: Move the 'X' car to the EXIT on the right side of row 2!");
        System.out.println("Input format: [ID] [ROW (vertical 0-5)] [COL (horizontal 0-5)] (e.g.: X 2 3)");
        System.out.println("Type 'exit' to quit.");

        // Fő játékhurok: addig fut, amíg az X autó ki nem ér, vagy ki nem lépünk
        while (!board.isGameWon()) {
            board.printBoard();
            System.out.print("\nYour move [Turn " + (moveCount + 1) + "] (ID, Row/Vertical, Col/Horizontal - e.g. X 2 3): ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Game aborted.");
                break;
            }

            // A bemenetnek pontosan 3 részből kell állnia (jármű ID, cél sor, cél oszlop)
            String[] parts = input.split("\\s+");
            if (parts.length != 3) {
                System.out.println(">> ERROR: Invalid format! Use: ID ROW(vertical) COL(horizontal) (e.g., B 0 3)");
                continue;
            }

            String vehicleId = parts[0];
            Vehicle vehicle = board.findVehicleById(vehicleId);
            if (vehicle == null) {
                System.out.println(">> ERROR: No vehicle found with ID: " + vehicleId);
                continue;
            }

            try {
                int targetRow = Integer.parseInt(parts[1]);
                int targetCol = Integer.parseInt(parts[2]);

                // Validáljuk a lépést, és csak akkor írjuk át a koordinátákat, ha nem dobott hibát
                Move move = new Move(vehicle, targetRow, targetCol);
                MovementValidator.validateMove(move, board);

                vehicle.setRow(targetRow);
                vehicle.setCol(targetCol);
                moveCount++;
                System.out.println(">> Valid move!");
// AI:
                // Ha még nem nyertünk és AI módban vagyunk, az ellenfél is lép egyet
                if (!board.isGameWon() && vsAiMode) {
                    AiOpponent.makeMove(board, vehicle.getId(), moveCount);
                }

            } catch (NumberFormatException e) {
                System.out.println(">> ERROR: Row and column must be integers!");
            } catch (MovementValidatorException e) {
                System.out.println(">> INVALID MOVE: " + e.getMessage());
            }
        }

        if (board.isGameWon()) {
            board.printBoard();
            System.out.println("\nCONGRATULATIONS! You escaped with car 'X' in " + moveCount + " moves!");
        }

        scanner.close();
    }

    // Almenü a nehézségi fokozat kiválasztásához (ha a felhasználó visszalép, null-t ad vissza)
    private static GameBoard selectDifficultyMenu(Scanner scanner) {
        while (true) {
            System.out.println("\nSelect difficulty:");
            System.out.println("  [1] Easy");
            System.out.println("  [2] Medium");
            System.out.println("  [3] Hard");
            System.out.println("  [4] Impossible");
            System.out.println("  [0] Back to main menu");
            System.out.print("Difficulty (0-4): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "0" -> { return null; }
                case "1" -> { return LevelGenerator.getLevelByDifficulty(1); }
                case "2" -> { return LevelGenerator.getLevelByDifficulty(2); }
                case "3" -> { return LevelGenerator.getLevelByDifficulty(3); }
                case "4" -> { return LevelGenerator.getLevelByDifficulty(4); }
                default -> System.out.println(">> ERROR: Please choose a number between 0 and 4.");
            }
        }
    }
}