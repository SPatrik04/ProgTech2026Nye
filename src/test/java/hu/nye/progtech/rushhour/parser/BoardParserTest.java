package hu.nye.progtech.rushhour.parser;

import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Exit;
import hu.nye.progtech.rushhour.modell.Orientation;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.modell.Vehicle;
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
    void testDefaultBoardCreation() {
        RushHourBoard board = parser.createDefaultBoard();
        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertEquals(8, board.getVehicles().size());
        assertEquals(2, board.getExits().size());
    }

    @Test
    void testSaveAndLoadTextFile(@TempDir Path tempDir) throws IOException {
        RushHourBoard board = parser.parseTextLines(List.of(
                "6 12",
                "EXIT A 3 l RIGHT",
                "EXIT B 4 a LEFT",
                "VEHICLE A 3 b 2 H",
                "VEHICLE B 4 j 2 H",
                "VEHICLE C 2 d 3 V"
        ));

        Path txtFile = tempDir.resolve("rushhour.txt");
        parser.saveToTextFile(board, txtFile);
        RushHourBoard loaded = parser.loadFromTextFile(txtFile);
        assertEquals(board, loaded);
    }

    @Test
    void testSaveAndLoadJsonAndXmlGameState(@TempDir Path tempDir) throws IOException {
        RushHourBoard board = parser.createDefaultBoard();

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

        RushHourBoard overlappingBoard = new RushHourBoard(
                6,
                6,
                List.of(
                        new Vehicle('A', 2, 1, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 2, 2, 2, Orientation.HORIZONTAL)
                ),
                List.of(
                        new Exit('A', 2, 5, Direction.RIGHT),
                        new Exit('B', 3, 0, Direction.LEFT)
                )
        );
        assertThrows(IOException.class, () -> parser.validateBoardConsistency(overlappingBoard));
    }

    @Test
    void testConsistencyValidationSpy() throws IOException {
        BoardParser spyParser = Mockito.spy(new BoardParser());
        RushHourBoard board = spyParser.createDefaultBoard();
        spyParser.validateBoardConsistency(board);
        verify(spyParser, org.mockito.Mockito.times(2)).validateBoardConsistency(board);
    }
}
