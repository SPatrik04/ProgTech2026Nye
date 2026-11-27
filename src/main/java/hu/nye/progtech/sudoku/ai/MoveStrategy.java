package hu.nye.progtech.sudoku.ai;

import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.modell.RushHourBoard;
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
