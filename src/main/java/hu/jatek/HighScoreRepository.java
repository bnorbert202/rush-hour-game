package hu.jatek;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A játékosok győzelmeit és a High Score táblázatot kezelő JDBC adatbázis-réteg (H2).
 */
public class HighScoreRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreRepository.class);
    private static final String DEFAULT_JDBC_URL = "jdbc:h2:./rush_hour_scores;AUTO_SERVER=TRUE";

    private final String jdbcUrl;

    /**
     * Alapértelmezett konstruktor helyi fájlalapú H2 adatbázissal.
     */
    public HighScoreRepository() {
        this(DEFAULT_JDBC_URL);
    }

    /**
     * Egyedi JDBC URL-t elfogadó konstruktor (például in-memory teszteléshez).
     *
     * @param jdbcUrl a H2 adatbázis kapcsolati címe
     */
    public HighScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initDatabase();
    }

    /**
     * Létrehozza a HIGH_SCORES táblát, ha még nem létezik.
     */
    private void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS HIGH_SCORES (" +
                "PLAYER_NAME VARCHAR(100) PRIMARY KEY, " +
                "WINS INT NOT NULL)";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            LOGGER.info("High Score adatbázis inicializálva ({}).", jdbcUrl);
        } catch (SQLException e) {
            LOGGER.error("Adatbázis inicializálási hiba: {}", e.getMessage());
        }
    }

    /**
     * Rögzít egy győzelmet a megadott játékosnévhez (új játékost felvesz, meglévőnek növeli a pontját).
     *
     * @param playerName a győztes játékos neve
     */
    public void recordWin(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            LOGGER.warn("Üres játékosnévhez nem rögzíthető győzelem.");
            return;
        }
        String cleanName = playerName.trim();
        String mergeSql = "MERGE INTO HIGH_SCORES (PLAYER_NAME, WINS) KEY (PLAYER_NAME) " +
                "VALUES (?, COALESCE((SELECT WINS FROM HIGH_SCORES WHERE PLAYER_NAME = ?), 0) + 1)";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             PreparedStatement pstmt = conn.prepareStatement(mergeSql)) {
            pstmt.setString(1, cleanName);
            pstmt.setString(2, cleanName);
            pstmt.executeUpdate();
            LOGGER.info("Győzelem rögzítve az adatbázisban: {}", cleanName);
        } catch (SQLException e) {
            LOGGER.error("Hiba a győzelem mentésekor ({}): {}", cleanName, e.getMessage());
        }
    }

    /**
     * Lekérdezi a legjobb játékosokat győzelmek száma szerint csökkenő sorrendben.
     *
     * @param limit a visszaadandó rekordok maximális száma
     * @return játékosnév -> győzelmek száma rendezett térkép
     */
    public Map<String, Integer> getTopScores(int limit) {
        Map<String, Integer> topScores = new LinkedHashMap<>();
        String query = "SELECT PLAYER_NAME, WINS FROM HIGH_SCORES ORDER BY WINS DESC, PLAYER_NAME ASC LIMIT ?";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    topScores.put(rs.getString("PLAYER_NAME"), rs.getInt("WINS"));
                }
            }
            LOGGER.info("High Score toplista lekérdezve ({} rekord).", topScores.size());
        } catch (SQLException e) {
            LOGGER.error("Hiba a High Score lekérdezésekor: {}", e.getMessage());
        }
        return topScores;
    }
}