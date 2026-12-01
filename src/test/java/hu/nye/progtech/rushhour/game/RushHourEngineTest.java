package hu.nye.progtech.rushhour.game;

import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Exit;
import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.modell.Orientation;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.modell.Vehicle;
import hu.nye.progtech.rushhour.parser.BoardParser;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RushHourEngineTest {

    private RushHourEngine engine;
    private BoardParser boardParser;

    @BeforeEach
    void setUp() {
        engine = new RushHourEngine();
        boardParser = new BoardParser();
    }

    @Test
    void testMoveValidationAndCollisionDetection() {
        RushHourBoard board = boardParser.createDefaultBoard();

        assertFalse(engine.isValidMove(board, new Move('A', Direction.RIGHT, 1)));
        assertTrue(engine.isValidMove(board, new Move('A', Direction.LEFT, 1)));
        assertFalse(engine.isValidMove(board, new Move('A', Direction.UP, 1)));
        assertTrue(engine.isValidMove(board, new Move('C', Direction.DOWN, 2)));
        assertThrows(IllegalArgumentException.class,
                () -> engine.applyMove(board, new Move('A', Direction.RIGHT, 1)));
    }

    @Test
    void testApplyMoveAndExitWinCondition() {
        RushHourBoard board = new RushHourBoard(
                6,
                6,
                List.of(
                        new Vehicle('A', 2, 3, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 4, 1, 2, Orientation.HORIZONTAL)
                ),
                List.of(
                        new Exit('A', 2, 5, Direction.RIGHT),
                        new Exit('B', 4, 0, Direction.LEFT)
                )
        );

        RushHourBoard afterFirstStep = engine.applyMove(board, new Move('A', Direction.RIGHT, 1));
        assertFalse(engine.hasWon(afterFirstStep, 'A'));

        RushHourBoard afterExitStep = engine.applyMove(afterFirstStep, new Move('A', Direction.RIGHT, 1));
        assertTrue(engine.hasWon(afterExitStep, 'A'));
        assertFalse(engine.hasWon(afterExitStep, 'B'));
    }

    @Test
    void testAiLegalMovesExcludeHumanWinAndBoardRendering() {
        RushHourBoard nearWinBoard = new RushHourBoard(
                6,
                6,
                List.of(
                        new Vehicle('A', 2, 4, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 4, 2, 2, Orientation.HORIZONTAL)
                ),
                List.of(
                        new Exit('A', 2, 5, Direction.RIGHT),
                        new Exit('B', 4, 0, Direction.LEFT)
                )
        );

        List<Move> aiMoves = engine.getLegalMovesForAi(nearWinBoard, 'A');
        assertFalse(aiMoves.contains(new Move('A', Direction.RIGHT, 1)));
        assertEquals(1, engine.getAllLegalMoves(nearWinBoard).stream()
                .filter(m -> m.equals(new Move('A', Direction.RIGHT, 1)))
                .count());

        String rendered = engine.renderBoard(nearWinBoard);
        assertTrue(rendered.contains("a b c d e f"));
        assertTrue(rendered.contains("3 |"));
    }
}
