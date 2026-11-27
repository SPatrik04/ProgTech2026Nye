package hu.nye.progtech.sudoku.ai;

import hu.nye.progtech.sudoku.modell.Direction;
import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.parser.BoardParser;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomMoveStrategyTest {

    @Test
    void testChooseMoveReturnsEmptyWhenNoMovesAvailable() {
        RandomMoveStrategy strategy = new RandomMoveStrategy();
        assertEquals(Optional.empty(), strategy.chooseMove(new BoardParser().createDefaultBoard(), List.of()));
    }

    @Test
    void testChooseMoveSelectsFromLegalMoves() {
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42L));
        List<Move> moves = List.of(
                new Move('A', Direction.LEFT, 1),
                new Move('C', Direction.DOWN, 1)
        );
        Optional<Move> chosen = strategy.chooseMove(new BoardParser().createDefaultBoard(), moves);
        assertTrue(chosen.isPresent());
        assertTrue(moves.contains(chosen.get()));
    }
}
