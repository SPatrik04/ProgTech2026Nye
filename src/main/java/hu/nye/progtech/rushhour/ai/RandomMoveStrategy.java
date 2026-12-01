package hu.nye.progtech.rushhour.ai;

import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.modell.Vehicle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * Véletlenszerű AI lépésválasztó stratégia: előbb járművet választ, majd ahhoz egy lépést.
 */
public class RandomMoveStrategy implements MoveStrategy {

    private final Random random;

    /**
     * Létrehoz egy új RandomMoveStrategy példányt alapértelmezett véletlenszám-generátorral.
     */
    public RandomMoveStrategy() {
        this(new Random());
    }

    /**
     * Létrehoz egy új RandomMoveStrategy példányt megadott véletlenszám-generátorral.
     *
     * @param random a véletlenszám-generátor példány
     */
    public RandomMoveStrategy(Random random) {
        this.random = Objects.requireNonNull(random, "A random nem lehet null.");
    }

    @Override
    public Optional<Move> chooseMove(RushHourBoard board, List<Move> legalMoves) {
        if (legalMoves == null || legalMoves.isEmpty()) {
            return Optional.empty();
        }

        Set<Character> uniquePieces = new LinkedHashSet<>();
        if (board != null && board.getVehicles() != null) {
            for (Vehicle vehicle : board.getVehicles()) {
                uniquePieces.add(vehicle.getId());
            }
        }
        for (Move move : legalMoves) {
            uniquePieces.add(move.getVehicleId());
        }

        List<Character> candidatePieces = new ArrayList<>(uniquePieces);
        Collections.shuffle(candidatePieces, random);

        for (char pieceId : candidatePieces) {
            List<Move> movesForPiece = new ArrayList<>();
            for (Move move : legalMoves) {
                if (move.getVehicleId() == pieceId) {
                    movesForPiece.add(move);
                }
            }
            if (!movesForPiece.isEmpty()) {
                Move selectedMove = movesForPiece.get(random.nextInt(movesForPiece.size()));
                return Optional.of(selectedMove);
            }
        }

        return Optional.empty();
    }
}
