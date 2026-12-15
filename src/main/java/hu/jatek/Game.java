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

    /** Naplózó objektum a játékmenet eseményeinek és hibáinak rögzítéséhez. */
    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    /** Az alapértelmezett tartalék pályafájl neve. */
    private static final String DEFAULT_LEVEL_FILE = "default_level.txt";

    /** A lépések szabályosságát ellenőrző validátor. */
    private final MovementValidator validator;

    /** A pályaállások fájlba mentését és betöltését végző kezelő. */
    private final BoardFileManager fileManager;

    /** A győzelmeket tároló H2 adatbázis-kezelő. */
    private final HighScoreRepository scoreRepository;

    /** A felhasználói bemenetet olvasó Scanner példány. */
    private final Scanner scanner;

    /**
     * Belső kivételosztály az azonnali, bármikori kilépéshez ('exit' vagy 'quit' parancs esetén).
     */
    private static class ExitGameException extends RuntimeException {
    }

    /**
     * Alapértelmezett konstruktor éles futtatáshoz, amely létrehozza a szükséges függőségeket.
     */
    public Game() {
        this(new MovementValidator(), new BoardFileManager(), new HighScoreRepository(), new Scanner(System.in));
    }

    /**
     * Függőséginjektálást (Dependency Injection) támogató konstruktor egységteszteléshez (JUnit / Mockito).
     *
     * @param validator       a lépésellenőrző komponens
     * @param fileManager     a fájlkezelő komponens
     * @param scoreRepository az adatbázis-kezelő komponens
     * @param scanner         a bemeneti adatfolyamot olvasó Scanner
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
     * Beolvas egy sort a felhasználói bemenetről. Ha a bemenet elfogyott,
     * vagy a felhasználó az 'exit' / 'quit' parancsot adta meg, azonnal megszakítja a játékot.
     *
     * @return a beolvasott, whitespace-ektől megtisztított szöveg
     * @throws ExitGameException ha a felhasználó kilépést kért
     */
    private String readLineOrExit() {
        if (!scanner.hasNextLine()) {
            throw new ExitGameException();
        }
        String line = scanner.nextLine().trim();
        if ("exit".equalsIgnoreCase(line) || "quit".equalsIgnoreCase(line)) {
            throw new ExitGameException();
        }
        return line;
    }

    /**
     * Elindítja a játékot: bekéri a játékos nevét, legenerálja a kezdőpályát,
     * beállítja az AI ellenfelet, majd futtatja a fő játékhurkot.
     */
    public void start() {
        String playerName = "Player1";
        try {
            LOGGER.info("Rush Hour alkalmazás elindult.");
            System.out.println("====================================================");
            System.out.println("   RUSH HOUR - KÉTSZEMÉLYES LOGIKAI JÁTÉK (6x12)    ");
            System.out.println("   (Kilépéshez bármikor írd be: exit)               ");
            System.out.println("====================================================");

            // Játékosnév bekérése a High Score nyilvántartáshoz
            System.out.print("Add meg a játékosneved (High Score mentéshez): ");
            String enteredName = readLineOrExit();
            if (!enteredName.isEmpty()) {
                playerName = enteredName;
            }
            LOGGER.info("Bejelentkezett játékos: {}", playerName);

            // Pálya generálása (hiba esetén tartalék alapértelmezett pálya betöltése)
            GameBoard board = initializeBoard();

            // Gépi ellenfél engedélyezése vagy kikapcsolása
            boolean aiEnabled = askAiMode();
            int turnNumber = 1;
            String lastPlayerMovedId = null;

            printCommandsHelp();

            // Fő játékhurok: körönként kirajzolja a táblát, ellenőrzi a győzelmet és feldolgozza a parancsokat
            while (true) {
                System.out.println("\n--- " + turnNumber + ". KÖR ---");
                System.out.println(board.renderBoard());

                // Humán játékos győzelmi feltételének ellenőrzése (EXIT_A)
                if (board.hasPlayerAWon()) {
                    System.out.println("GRATULÁLOK, " + playerName + "! Kijuttattad az 'A' autót az EXIT_A kijáraton!");
                    LOGGER.info("Játék vége: {} győzött a(z) {}. körben.", playerName, turnNumber);
                    scoreRepository.recordWin(playerName);
                    printHighScores();
                    break;
                }

                // AI ellenfél győzelmi feltételének ellenőrzése (EXIT_B)
                if (board.hasPlayerBWon()) {
                    System.out.println("VESZTETTÉL! Az AI ellenfél kijuttatta a 'B' autót az EXIT_B kijáraton!");
                    LOGGER.info("Játék vége: AI győzött a(z) {}. körben.", turnNumber);
                    printHighScores();
                    break;
                }

                System.out.print("Parancs (" + playerName + ") > ");
                String input = readLineOrExit();
                if (input.isEmpty()) {
                    continue;
                }
                LOGGER.info("Felhasználói parancs: {}", input);

                String[] parts = input.split("\\s+");
                String command = parts[0].toLowerCase();

                // Speciális rendszerparancsok vagy járműmozgatás végrehajtása
                if ("help".equals(command)) {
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
                        // Az AI ellenfél minden páratlan körben lép, páros körben várakozik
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
        } catch (ExitGameException e) {
            System.out.println("\nKilépés a játékból. Viszlát, " + playerName + "!");
            LOGGER.info("A felhasználó kilépett a játékból (exit).");
        }
    }

    /**
     * Bekéri a nehézségi szintet és véletlen pályát generál.
     * Az alapértelmezett pályák kizárólag akkor töltődnek be tartalékként,
     * ha a generálás valamilyen hiba miatt sikertelen.
     *
     * @return az inicializált játéktábla
     */
    private GameBoard initializeBoard() {
        System.out.print("\nNehézségi szint (1=Easy, 2=Medium, 3=Hard, 4=Impossible): ");
        String diffInput = readLineOrExit();
        int diff = 2;
        if (!diffInput.isEmpty()) {
            try {
                diff = Integer.parseInt(diffInput);
            } catch (NumberFormatException e) {
                LOGGER.warn("Érvénytelen nehézségi szint bemenet ('{}'), alapértelmezett (2) használata.", diffInput);
            }
        }

        try {
            LOGGER.info("Véletlen pálya generálása nehézségi szinttel: {}", diff);
            GameBoard generated = LevelGenerator.generateByDifficulty(diff);
            if (generated == null || generated.getVehicles().isEmpty()) {
                throw new IllegalStateException("A generált pálya üres vagy érvénytelen.");
            }
            return generated;
        } catch (Exception genEx) {
            // Tartalék ág: hiba esetén először külső fájlból, majd a beépített pályából tölt
            LOGGER.error("Hiba történt a pálya generálása közben ({}), tartalék alapértelmezett pálya betöltése...",
                    genEx.getMessage());
            System.out.println("Hiba történt a pálya generálásakor, tartalék alapértelmezett pálya indul.");
            try {
                List<Vehicle> vehicles = fileManager.loadFromFile(DEFAULT_LEVEL_FILE);
                return new GameBoard(vehicles);
            } catch (IOException ioEx) {
                LOGGER.warn("A {} tartalék fájl sem tölthető be ({}), beépített pálya indul.",
                        DEFAULT_LEVEL_FILE, ioEx.getMessage());
                return new GameBoard(LevelGenerator.getDefaultTwoPlayerVehicles());
            }
        }
    }

    /**
     * Megkérdezi a játékost, hogy szeretne-e gépi ellenfél (AI) ellen játszani.
     *
     * @return true, ha az AI ellenfél engedélyezve van; egyébként false
     */
    private boolean askAiMode() {
        System.out.print("Szeretnél AI ellenfél ellen játszani? (i/n): ");
        String ans = readLineOrExit().toLowerCase();
        boolean enabled = ans.startsWith("i") || ans.startsWith("y");
        LOGGER.info("AI ellenfél mód állapota: {}", enabled);
        return enabled;
    }

    /**
     * Feldolgozza és ellenőrzi a játékos járműmozgatási parancsát.
     * A konzolon megadott 1-től indexelt koordinátákat átváltja a belső 0-tól indexelt rendszerre.
     *
     * @param board az aktuális játéktábla
     * @param parts a szóközök mentén darabolt felhasználói parancs
     * @return true, ha a lépés szabályos volt és végrehajtódott; egyébként false
     */
    private boolean handlePlayerMove(GameBoard board, String[] parts) {
        if (parts.length != 3) {
            System.out.println("Hibás formátum! Használat: <JÁRMŰ_ID> <CÉL_SOR 1-6> <CÉL_OSZLOP 1-12> (pl.: A 3 4)");
            LOGGER.warn("Hibás parancsformátum: {}", String.join(" ", parts));
            return false;
        }
        try {
            String vehicleId = parts[0];
            // Felhasználói 1..6 és 1..12 koordináták átváltása belső 0..5 és 0..11 indexekre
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

            // Lépés validálása és a jármű pozíciójának frissítése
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

    /**
     * Elmenti az aktuális pályaállást a megadott fájlba.
     *
     * @param board    az aktuális játéktábla
     * @param filePath a célfájl elérési útja
     */
    private void handleSave(GameBoard board, String filePath) {
        try {
            fileManager.saveToFile(board.getVehicles(), filePath);
            System.out.println("Játékállás sikeresen elmentve ide: " + filePath);
        } catch (IOException e) {
            System.out.println("Hiba a mentés során: " + e.getMessage());
        }
    }

    /**
     * Betölt egy elmentett pályaállást a megadott szövegfájlból.
     *
     * @param filePath a forrásfájl elérési útja
     * @return a betöltött GameBoard objektum, vagy null hiba esetén
     */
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
     * Lekérdezi és kiírja a konzolra az adatbázisban tárolt Top 10 High Score ranglistát.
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

    /**
     * Megjeleníti a játék közben használható parancsok súgóját a konzolon.
     */
    private void printCommandsHelp() {
        System.out.println("\nElérhető parancsok:");
        System.out.println("  <ID> <SOR> <OSZLOP>  -> Jármű mozgatása 1-6 sor, 1-12 oszlop (pl.: A 3 4)");
        System.out.println("  save <fájlnév>       -> Aktuális pálya mentése szövegfájlba (pl.: save mentes.txt)");
        System.out.println("  load <fájlnév>       -> Pálya betöltése szövegfájlból (pl.: load mentes.txt)");
        System.out.println("  scores               -> High Score toplista megjelenítése (H2 adatbázisból)");
        System.out.println("  help                 -> Parancsok listázása");
        System.out.println("  exit                 -> Azonnali kilépés a programból (bármikor használható)");
    }
}