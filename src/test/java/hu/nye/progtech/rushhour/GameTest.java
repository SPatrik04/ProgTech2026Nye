package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.ai.MoveStrategy;
import hu.nye.progtech.rushhour.game.RushHourEngine;
import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Exit;
import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.modell.Orientation;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.modell.Vehicle;
import hu.nye.progtech.rushhour.parser.BoardParser;
import hu.nye.progtech.rushhour.parser.CommandParser;
import hu.nye.progtech.rushhour.repository.HighScoreRepository;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameTest {

    @Mock
    private BoardParser boardParser;

    @Mock
    private MoveStrategy aiStrategy;

    @Mock
    private HighScoreRepository highScoreRepository;

    private RushHourBoard testBoard;

    @BeforeEach
    void setUp() {
        testBoard = new RushHourBoard(
                6,
                6,
                List.of(
                        new Vehicle('A', 2, 4, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 4, 0, 2, Orientation.HORIZONTAL)
                ),
                List.of(
                        new Exit('A', 2, 5, Direction.RIGHT),
                        new Exit('B', 4, 0, Direction.LEFT)
                )
        );
    }

    @Test
    void testStartShouldRecordWinWhenTargetCarExits() {
        when(boardParser.createDefaultBoard()).thenReturn(testBoard);
        when(highScoreRepository.formatHighScoreTable()).thenReturn("HIGHSCORES");
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        Game game = createGameWithInput("Patrik\nA R 1\n", outBuffer);

        game.start(null);

        verify(highScoreRepository).recordWin("Patrik");
        verify(highScoreRepository, never()).recordWin("AI");
        verifyNoInteractions(aiStrategy);
        String output = outBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("GRATULÁLOK, Patrik!"));
        assertTrue(output.contains("HIGHSCORES"));
    }

    @Test
    void testStartShouldRecordAiWinWhenAiCarExits() {
        when(boardParser.createDefaultBoard()).thenReturn(testBoard);
        when(highScoreRepository.formatHighScoreTable()).thenReturn("HIGHSCORES");
        when(aiStrategy.chooseMove(any(), anyList()))
                .thenReturn(Optional.of(new Move('B', Direction.LEFT, 1)));
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        Game game = createGameWithInput("\nA L 1\n", outBuffer);

        game.start(null);

        verify(aiStrategy).chooseMove(any(), anyList());
        verify(highScoreRepository).recordWin("AI");
        verify(highScoreRepository, never()).recordWin("Player");
        String output = outBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("AI lépése: B LEFT 1"));
        assertTrue(output.contains("Az AI nyert!"));
    }

    @Test
    void testStartShouldEndImmediatelyWhenHumanSlidesAiCarOut() {
        when(boardParser.createDefaultBoard()).thenReturn(testBoard);
        when(highScoreRepository.formatHighScoreTable()).thenReturn("HIGHSCORES");
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        Game game = createGameWithInput("Patrik\nB L 1\n", outBuffer);

        game.start(null);

        verifyNoInteractions(aiStrategy);
        verify(highScoreRepository).recordWin("AI");
        String output = outBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Az AI nyert!"));
    }

    @Test
    void testStartShouldHandleInvalidMoveAndExitCommand() {
        when(boardParser.createDefaultBoard()).thenReturn(testBoard);
        when(highScoreRepository.formatHighScoreTable()).thenReturn("HIGHSCORES");
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        Game game = createGameWithInput(
                "Tester\nA UP 1\nISMERETLEN\nHELP\nHIGHSCORE\nEXIT\n",
                outBuffer
        );

        game.start(null);

        verifyNoInteractions(aiStrategy);
        verify(highScoreRepository, never()).recordWin(any());
        verify(highScoreRepository).formatHighScoreTable();
        String output = outBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Érvénytelen lépés!"));
        assertTrue(output.contains("Ismeretlen parancs!"));
        assertTrue(output.contains("Kilépés a játékból. Viszlát!"));
    }

    @Test
    void testStartShouldHandleFileCommandsAndAiWithoutMoves() throws IOException {
        when(boardParser.loadFromTextFile(Path.of("missing.txt")))
                .thenThrow(new IOException("not found"));
        when(boardParser.createDefaultBoard()).thenReturn(testBoard);
        when(boardParser.loadFromTextFile(Path.of("board.txt"))).thenReturn(testBoard);
        when(boardParser.loadGameState(Path.of("save.json"))).thenReturn(testBoard);
        when(aiStrategy.chooseMove(any(), anyList())).thenReturn(Optional.empty());
        ByteArrayOutputStream outBuffer = new ByteArrayOutputStream();
        Game game = createGameWithInput(
                "Tester\nLOAD board.txt\nSAVE out.txt\nSAVEGAME save.json\n"
                        + "LOADGAME save.json\nA L 1\nEXIT\n",
                outBuffer
        );

        game.start("missing.txt");

        verify(boardParser).saveToTextFile(eq(testBoard), eq(Path.of("out.txt")));
        verify(boardParser).saveGameState(eq(testBoard), eq(Path.of("save.json")));
        String output = outBuffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Bemeneti fájl nem tölthető be"));
        assertTrue(output.contains("Pálya betöltve szövegfájlból: board.txt"));
        assertTrue(output.contains("Mentett játékállás visszatöltve: save.json"));
        assertTrue(output.contains("Az AI nem tud lépni."));
    }

    private Game createGameWithInput(String input, ByteArrayOutputStream outBuffer) {
        Scanner scanner = new Scanner(
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                StandardCharsets.UTF_8
        );
        PrintStream out = new PrintStream(outBuffer, true, StandardCharsets.UTF_8);
        return new Game(
                boardParser,
                new CommandParser(),
                new RushHourEngine(),
                aiStrategy,
                highScoreRepository,
                scanner,
                out
        );
    }
}
