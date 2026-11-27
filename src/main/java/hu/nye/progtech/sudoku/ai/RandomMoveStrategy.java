package hu.nye.progtech.sudoku.ai;

import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.modell.RushHourBoard;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Véletlenszerű lépésválasztást megvalósító AI stratégia.
 */
public class RandomMoveStrategy implements MoveStrategy {

    private final RandomGenerator random;

    /**
     * Létrehoz egy véletlenszerű lépésválasztó stratégiát az alapértelmezett generátorral.
     */
    public RandomMoveStrategy() {
        this(RandomGenerator.getDefault());
    }

    /**
     * Létrehoz egy véletlenszerű lépésválasztó stratégiát injektált véletlenszám-generátorral.
     *
     * @param random véletlenszám-generátor
     */
    public RandomMoveStrategy(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "A RandomGenerator nem lehet null.");
    }

    @Override
    public Optional<Move> chooseMove(RushHourBoard board, List<Move> legalMoves) {
        if (legalMoves == null || legalMoves.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(legalMoves.get(random.nextInt(legalMoves.size())));
    }
}
