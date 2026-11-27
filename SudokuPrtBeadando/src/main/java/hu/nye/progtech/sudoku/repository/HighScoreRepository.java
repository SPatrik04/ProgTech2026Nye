package hu.nye.progtech.sudoku.repository;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játékosok győzelmeit SQLite adatbázisban tároló és lekérdező repository osztály.
 */
public class HighScoreRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(HighScoreRepository.class);
    private final String jdbcUrl;

    /**
     * Létrehoz egy repository példányt az alapértelmezett sudoku.db adatbázissal.
     */
    public HighScoreRepository() {
        this("jdbc:sqlite:sudoku.db");
    }

    /**
     * Létrehoz egy repository példányt megadott JDBC URL-lel.
     *
     * @param jdbcUrl az SQLite adatbázis kapcsolati URL-je
     */
    public HighScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initializeDatabase();
    }

    private void initializeDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS high_scores ("
                + "player_name TEXT PRIMARY KEY, "
                + "wins INTEGER NOT NULL"
                + ")";
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            LOGGER.error("Hiba a high_scores tábla létrehozásakor.", e);
        }
    }

    /**
     * Eggyel növeli a megadott játékos győzelmeinek számát az adatbázisban.
     *
     * @param playerName a győztes játékos neve
     */
    public void recordWin(String playerName) {
        String normalized = (playerName == null || playerName.isBlank()) ? "Player" : playerName.trim();
        String sql = "INSERT INTO high_scores (player_name, wins) VALUES (?, 1) "
                + "ON CONFLICT(player_name) DO UPDATE SET wins = wins + 1";
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, normalized);
            pstmt.executeUpdate();
            LOGGER.info("Győzelem elmentve az adatbázisba: {}", normalized);
        } catch (SQLException e) {
            LOGGER.error("Hiba a győzelem mentésekor: {}", normalized, e);
        }
    }

    /**
     * Lekérdezi a játékosok győzelmi listáját csökkenő sorrendben.
     *
     * @return játékosnév -> győzelmek száma leképezés
     */
    public Map<String, Integer> getTopScores() {
        Map<String, Integer> scores = new LinkedHashMap<>();
        String sql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        try (Connection conn = DriverManager.getConnection(jdbcUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                scores.put(rs.getString("player_name"), rs.getInt("wins"));
            }
        } catch (SQLException e) {
            LOGGER.error("Hiba a high score adatok lekérdezésekor.", e);
        }
        return scores;
    }

    /**
     * Formázott, parancssorban megjeleníthető high score táblázatot állít elő.
     *
     * @return a formázott táblázat szövege
     */
    public String formatHighScoreTable() {
        Map<String, Integer> scores = getTopScores();
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== HIGH SCORE TÁBLÁZAT ===\n");
        sb.append(String.format("%-20s | %s%n", "Játékos neve", "Győzelmek"));
        sb.append("---------------------+-----------\n");
        if (scores.isEmpty()) {
            sb.append("Még nincs rögzített győzelem.\n");
        } else {
            for (Map.Entry<String, Integer> entry : scores.entrySet()) {
                sb.append(String.format("%-20s | %d%n", entry.getKey(), entry.getValue()));
            }
        }
        return sb.toString();
    }
}
