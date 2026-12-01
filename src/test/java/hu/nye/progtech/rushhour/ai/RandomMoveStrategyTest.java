package hu.nye.progtech.rushhour.ai;

import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Exit;
import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.modell.Orientation;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.modell.Vehicle;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomMoveStrategyTest {

    private RushHourBoard board;
    private List<Move> legalMoves;

    @BeforeEach
    void setUp() {
        board = new RushHourBoard(
                6,
                6,
                List.of(
                        new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL),
                        new Vehicle('B', 2, 1, 2, Orientation.HORIZONTAL),
                        new Vehicle('C', 1, 4, 2, Orientation.VERTICAL)
                ),
                List.of(
                        new Exit('A', 0, 5, Direction.RIGHT),
                        new Exit('B', 2, 0, Direction.LEFT)
                )
        );
        legalMoves = List.of(
                new Move('B', Direction.LEFT, 1),
                new Move('C', Direction.UP, 1),
                new Move('C', Direction.DOWN, 1),
                new Move('C', Direction.DOWN, 2)
        );
    }

    @Test
    void testChooseMoveShouldPickPieceFirstWithFixedSeedAndRetryBlockedPiece() {
        RandomMoveStrategy firstSeedStrategy = new RandomMoveStrategy(new Random(0L));
        Optional<Move> firstChoice = firstSeedStrategy.chooseMove(board, legalMoves);
        assertTrue(firstChoice.isPresent());
        assertEquals(new Move('C', Direction.DOWN, 1), firstChoice.get());

        RandomMoveStrategy secondSeedStrategy = new RandomMoveStrategy(new Random(3L));
        Optional<Move> secondChoice = secondSeedStrategy.chooseMove(board, legalMoves);
        assertTrue(secondChoice.isPresent());
        assertEquals(new Move('B', Direction.LEFT, 1), secondChoice.get());
    }

    @Test
    void testChooseMoveShouldReturnEmptyWhenNoPieceCanMove() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42L));

        assertTrue(strategy.chooseMove(board, List.of()).isEmpty());
        assertTrue(strategy.chooseMove(board, null).isEmpty());
    }
}
