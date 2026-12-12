package hu.jatek;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * A Rush Hour játék teljes menetét, felhasználói parancsait, fájlkezelését
 * és adatbázis-kapcsolatát vezérlő osztály.
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);
    private static final String DEFAULT_LEVEL_FILE = "default_level.txt";

    private final MovementValidator validator;
    private final BoardFileManager fileManager;
    private final HighScoreRepository scoreRepository;
    private final Scanner scanner;

    /**
     * Alapértelmezett konstruktor éles futtatáshoz.
     */
    public Game() {
        this(new MovementValidator(), new BoardFileManager(), new HighScoreRepository(), new Scanner(System.in));
    }

    /**
     * Függőséginjektálást támogató konstruktor (JUnit / Mockito teszteléshez).
     *
     * @param validator       lépésellenőrző
     * @param fileManager     fájlkezelő
     * @param scoreRepository adatbázis-kezelő
     * @param scanner         bemeneti olvasó
     */
    public Game(MovementValidator validator,
                BoardFileManager fileManager,
                HighScoreRepository scoreRepository,
                Scanner scanner) {
        this.validator = validator;
        this.fileManager = fileManager;
        this.scoreRepository = scoreRepository;
        this.scanner = scanner;
    }

    /**
     * Elindítja a játékot: bekéri a játékos nevét, betölti a kezdőpályát,
     * majd futtatja a parancsértelmező játékhurkot.
     */
    public void start() {
        LOGGER.info("Rush Hour alkalmazás elindult.");
        System.out.println("====================================================");
        System.out.println("   RUSH HOUR - KÉTSZEMÉLYES LOGIKAI JÁTÉK (6x12)    ");
        System.out.println("====================================================");

        System.out.print("Add meg a játékosneved (High Score mentéshez): ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Player1";
        }
        LOGGER.info("Bejelentkezett játékos: {}", playerName);

        GameBoard board = initializeBoard();
        boolean aiEnabled = askAiMode();
        int turnNumber = 1;
        String lastPlayerMovedId = null;

        printCommandsHelp();

        while (true) {
            System.out.println("\n--- " + turnNumber + ". KÖR ---");
            System.out.println(board.renderBoard());

            if (board.hasPlayerAWon()) {
                System.out.println("GRATULÁLOK, " + playerName + "! Kijuttattad az 'A' autót az EXIT_A kijáraton!");
                LOGGER.info("Játék vége: {} győzött a(z) {}. körben.", playerName, turnNumber);
                scoreRepository.recordWin(playerName);
                printHighScores();
                break;
            }

            if (board.hasPlayerBWon()) {
                System.out.println("VESZTETTÉL! Az AI ellenfél kijuttatta a 'B' autót az EXIT_B kijáraton!");
                LOGGER.info("Játék vége: AI győzött a(z) {}. körben.", turnNumber);
                printHighScores();
                break;
            }

            System.out.print("Parancs (" + playerName + ") > ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }
            LOGGER.info("Felhasználói parancs: {}", input);

            String[] parts = input.split("\\s+");
            String command = parts[0].toLowerCase();

            if ("exit".equals(command) || "quit".equals(command)) {
                System.out.println("Kilépés a játékból. Viszlát, " + playerName + "!");
                LOGGER.info("A felhasználó kilépett a játékból.");
                break;
            } else if ("help".equals(command)) {
                printCommandsHelp();
            } else if ("scores".equals(command)) {
                printHighScores();
            } else if ("save".equals(command)) {
                String path = parts.length > 1 ? parts[1] : "saved_game.txt";
                handleSave(board, path);
            } else if ("load".equals(command)) {
                String path = parts.length > 1 ? parts[1] : DEFAULT_LEVEL_FILE;
                GameBoard loaded = handleLoad(path);
                if (loaded != null) {
                    board = loaded;
                    turnNumber = 1;
                    lastPlayerMovedId = null;
                }
            } else {
                boolean moved = handlePlayerMove(board, parts);
                if (moved) {
                    lastPlayerMovedId = parts[0].toUpperCase();
                    if (aiEnabled && !board.hasPlayerAWon()) {
                        if (turnNumber % 2 == 1) {
                            Move aiMove = AiOpponent.makeMove(board, validator, lastPlayerMovedId);
                            if (aiMove != null) {
                                System.out.println("[AI ELLENFÉL] Lépett: " + aiMove.getVehicle().getId()
                                        + " -> (" + (aiMove.getTargetRow() + 1) + ", " + (aiMove.getTargetCol() + 1) + ")");
                            }
                        } else {
                            System.out.println("[AI ELLENFÉL] Ebben a körben várakozik (cooldown).");
                        }
                    }
                    turnNumber++;
                }
            }
        }
    }

    private GameBoard initializeBoard() {
        System.out.println("\nVálassz pályaindítási módot:");
        System.out.println("  1 - Alapértelmezett pálya betöltése (default_level.txt, ha nem létezik -> beépített pálya)");
        System.out.println("  2 - Véletlen pálya generálása nehézségi szint alapján (1-4)");
        System.out.print("Választás (1/2): ");

        String choice = scanner.nextLine().trim();
        if ("2".equals(choice)) {
            System.out.print("Nehézségi szint (1=Easy, 2=Medium, 3=Hard, 4=Impossible): ");
            int diff = 2;
            try {
                diff = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                LOGGER.warn("Érvénytelen nehézségi szint bemenet, alapértelmezett (2) használata.");
            }
            LOGGER.info("Véletlen pálya generálása nehézségi szinttel: {}", diff);
            return LevelGenerator.generateByDifficulty(diff);
        }

        try {
            List<Vehicle> vehicles = fileManager.loadFromFile(DEFAULT_LEVEL_FILE);
            System.out.println("Kezdőpálya sikeresen betöltve a '" + DEFAULT_LEVEL_FILE + "' fájlból.");
            return new GameBoard(vehicles);
        } catch (IOException e) {
            LOGGER.warn("A {} fájl nem tölthető be ({}), beépített alapértelmezett pálya indul.",
                    DEFAULT_LEVEL_FILE, e.getMessage());
            System.out.println("Nem található külső fájl, beépített alapértelmezett pálya indul.");
            return new GameBoard(LevelGenerator.getDefaultTwoPlayerVehicles());
        }
    }

    private boolean askAiMode() {
        System.out.print("Szeretnél AI ellenfél ellen játszani? (i/n): ");
        String ans = scanner.nextLine().trim().toLowerCase();
        boolean enabled = ans.startsWith("i") || ans.startsWith("y");
        LOGGER.info("AI ellenfél mód állapota: {}", enabled);
        return enabled;
    }

    private boolean handlePlayerMove(GameBoard board, String[] parts) {
        if (parts.length != 3) {
            System.out.println("Hibás formátum! Használat: <JÁRMŰ_ID> <CÉL_SOR 1-6> <CÉL_OSZLOP 1-12> (pl.: A 3 4)");
            LOGGER.warn("Hibás parancsformátum: {}", String.join(" ", parts));
            return false;
        }
        try {
            String vehicleId = parts[0];
            // A táblán 1..6 és 1..12 látszik, belsőleg 0..5 és 0..11-et használunk
            int targetRow = Integer.parseInt(parts[1]) - 1;
            int targetCol = Integer.parseInt(parts[2]) - 1;

            Vehicle vehicle = board.findVehicleById(vehicleId);
            if (vehicle == null) {
                System.out.println("Nincs ilyen azonosítójú jármű a táblán: " + vehicleId);
                LOGGER.warn("Nem létező jármű azonosító: {}", vehicleId);
                return false;
            }
            if ("B".equalsIgnoreCase(vehicle.getId())) {
                System.out.println("A 'B' jármű az AI ellenfél célautója, azt nem mozgathatod!");
                LOGGER.warn("A játékos az AI célautóját ('B') próbálta mozgatni.");
                return false;
            }

            Move move = new Move(vehicle, targetRow, targetCol);
            validator.validate(board, move);
            vehicle.setRow(targetRow);
            vehicle.setCol(targetCol);
            LOGGER.info("Sikeres játékos lépés: {} -> ({}, {})", vehicle.getId(), targetRow + 1, targetCol + 1);
            return true;
        } catch (NumberFormatException e) {
            System.out.println("A sor- és oszlopkoordinátáknak egész számoknak kell lenniük!");
            LOGGER.warn("Nem szám formátumú koordináta: {}", e.getMessage());
            return false;
        } catch (MovementValidatorException e) {
            System.out.println("SZABÁLYTALAN LÉPÉS: " + e.getMessage());
            LOGGER.warn("Szabálytalan lépés kísérlet: {}", e.getMessage());
            return false;
        }
    }

    private void handleSave(GameBoard board, String filePath) {
        try {
            fileManager.saveToFile(board.getVehicles(), filePath);
            System.out.println("Játékállás sikeresen elmentve ide: " + filePath);
        } catch (IOException e) {
            System.out.println("Hiba a mentés során: " + e.getMessage());
        }
    }

    private GameBoard handleLoad(String filePath) {
        try {
            List<Vehicle> vehicles = fileManager.loadFromFile(filePath);
            System.out.println("Pálya sikeresen betöltve innen: " + filePath);
            return new GameBoard(vehicles);
        } catch (IOException e) {
            System.out.println("Nem sikerült betölteni a fájlt (" + filePath + "): " + e.getMessage());
            return null;
        }
    }

    /**
     * Kiírja a konzolra az adatbázisban tárolt High Score ranglistát.
     */
    public void printHighScores() {
        Map<String, Integer> scores = scoreRepository.getTopScores(10);
        System.out.println("\n=== HIGH SCORE RANGLISTA (TOP 10) ===");
        if (scores.isEmpty()) {
            System.out.println("Még nincs rögzített győzelem az adatbázisban.");
        } else {
            int rank = 1;
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                System.out.printf("  %d. %-15s - %d győzelem%n", rank++, entry.getKey(), entry.getValue());
            }
        }
        System.out.println("=====================================\n");
    }

    private void printCommandsHelp() {
        System.out.println("\nElérhető parancsok:");
        System.out.println("  <ID> <SOR> <OSZLOP>  -> Jármű mozgatása 1-6 sor, 1-12 oszlop (pl.: A 3 4)");
        System.out.println("  save <fájlnév>       -> Aktuális pálya mentése szövegfájlba (pl.: save mentes.txt)");
        System.out.println("  load <fájlnév>       -> Pálya betöltése szövegfájlból (pl.: load mentes.txt)");
        System.out.println("  scores               -> High Score toplista megjelenítése (H2 adatbázisból)");
        System.out.println("  help                 -> Parancsok listázása");
        System.out.println("  exit                 -> Kilépés a programból");
    }
}