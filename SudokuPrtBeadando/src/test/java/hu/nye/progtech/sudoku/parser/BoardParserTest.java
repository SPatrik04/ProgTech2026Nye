package hu.nye.progtech.sudoku.parser;

import hu.nye.progtech.sudoku.modell.SudokuBoard;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class BoardParserTest {

    private BoardParser parser;

    @BeforeEach
    void setUp() {
        parser = new BoardParser();
    }

    @Test
    void testEmptyBoardCreation() {
        SudokuBoard empty = parser.createEmptyBoard();
        assertEquals(81, empty.getCells().size());
        assertEquals(0, empty.getCell(4, 4).getValue());
    }

    @Test
    void testSaveAndLoadTextFile(@TempDir Path tempDir) throws IOException {
        SudokuBoard board = parser.parseTextLines(List.of(
                "5 3 0 0 7 0 0 0 0",
                "6 0 0 1 9 5 0 0 0",
                "0 9 8 0 0 0 0 6 0",
                "8 0 0 0 6 0 0 0 3",
                "4 0 0 8 0 3 0 0 1",
                "7 0 0 0 2 0 0 0 6",
                "0 6 0 0 0 0 2 8 0",
                "0 0 0 4 1 9 0 0 5",
                "0 0 0 0 8 0 0 7 9"
        ));

        Path txtFile = tempDir.resolve("sudoku.txt");
        parser.saveToTextFile(board, txtFile);
        SudokuBoard loaded = parser.loadFromTextFile(txtFile);
        assertEquals(board, loaded);
    }

    @Test
    void testSaveAndLoadJsonAndXmlGameState(@TempDir Path tempDir) throws IOException {
        SudokuBoard board = parser.createEmptyBoard().withCellValue(0, 0, 7);

        Path jsonFile = tempDir.resolve("save.json");
        parser.saveGameState(board, jsonFile);
        assertEquals(board, parser.loadGameState(jsonFile));

        Path xmlFile = tempDir.resolve("save.xml");
        parser.saveGameState(board, xmlFile);
        assertEquals(board, parser.loadGameState(xmlFile));
    }

    @Test
    void testInvalidTextFileThrowsIOException(@TempDir Path tempDir) {
        assertThrows(IOException.class, () -> parser.loadFromTextFile(tempDir.resolve("missing.txt")));
        assertThrows(IOException.class, () -> parser.parseTextLines(List.of("1 2 3")));
    }

    @Test
    void testConsistencyValidationSpy() throws IOException {
        BoardParser spyParser = Mockito.spy(new BoardParser());
        SudokuBoard board = spyParser.createEmptyBoard();
        spyParser.validateBoardConsistency(board);
        verify(spyParser).validateBoardConsistency(board);
    }
}