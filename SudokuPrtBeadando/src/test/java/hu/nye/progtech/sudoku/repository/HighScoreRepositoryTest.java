package hu.nye.progtech.sudoku.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HighScoreRepositoryTest {

    @Test
    void testRecordAndQueryHighScores(@TempDir Path tempDir) {
        String jdbcUrl = "jdbc:sqlite:" + tempDir.resolve("sudoku_test.db");
        HighScoreRepository repo = new HighScoreRepository(jdbcUrl);

        assertTrue(repo.formatHighScoreTable().contains("Még nincs rögzített győzelem."));

        repo.recordWin("Bence");
        repo.recordWin("Bence");
        repo.recordWin("Eszter");

        Map<String, Integer> scores = repo.getTopScores();
        assertEquals(2, scores.get("Bence"));
        assertEquals(1, scores.get("Eszter"));

        String table = repo.formatHighScoreTable();
        assertTrue(table.contains("Bence"));
        assertTrue(table.contains("2"));
    }
}