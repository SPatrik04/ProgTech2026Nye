package hu.nye.progtech.rushhour.ai;

import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import java.util.List;
import java.util.Optional;

/**
 * Strategy interfész a gépi játékos lépésválasztásához.
 */
public interface MoveStrategy {

    /**
     * Kiválaszt egy érvényes lépést a rendelkezésre álló listából.
     *
     * @param board      aktuális táblaállás
     * @param legalMoves választható érvényes lépések
     * @return a választott lépés, vagy üres Optional, ha nincs érvényes lépés
     */
    Optional<Move> chooseMove(RushHourBoard board, List<Move> legalMoves);
}
