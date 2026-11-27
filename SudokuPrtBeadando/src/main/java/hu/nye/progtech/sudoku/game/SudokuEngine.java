package hu.nye.progtech.sudoku.game;

import hu.nye.progtech.sudoku.modell.Cell;
import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.modell.SudokuBoard;
import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A Sudoku játék szabályrendszerét, lépésellenőrzését és kiértékelését végző osztály.
 */
public class SudokuEngine {

    private static final Logger LOGGER = LoggerFactory.getLogger(SudokuEngine.class);

    /**
     * Ellenőrzi, hogy a megadott lépés alkalmazható-e az aktuális táblán.
     *
     * @param board az aktuális Sudoku tábla
     * @param move a vizsgálandó lépés
     * @return igaz, ha a lépés szabályos
     */
    public boolean isValidMove(SudokuBoard board, Move move) {
        Cell target = board.getCell(move.getRow(), move.getCol());
        if (target.isFixed()) {
            return false;
        }
        int val = move.getValue();
        if (val == 0) {
            return true;
        }

        for (int c = 0; c < SudokuBoard.SIZE; c++) {
            if (c != move.getCol() && board.getCell(move.getRow(), c).getValue() == val) {
                return false;
            }
        }

        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            if (r != move.getRow() && board.getCell(r, move.getCol()).getValue() == val) {
                return false;
            }
        }

        int boxStartRow = (move.getRow() / 3) * 3;
        int boxStartCol = (move.getCol() / 3) * 3;
        for (int r = boxStartRow; r < boxStartRow + 3; r++) {
            for (int c = boxStartCol; c < boxStartCol + 3; c++) {
                if ((r != move.getRow() || c != move.getCol())
                        && board.getCell(r, c).getValue() == val) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Alkalmazza a lépést a táblán és visszaadja az új immutábilis játékállást.
     *
     * @param board az aktuális Sudoku tábla
     * @param move a végrehajtandó lépés
     * @return az új SudokuBoard
     */
    public SudokuBoard applyMove(SudokuBoard board, Move move) {
        if (!isValidMove(board, move)) {
            throw new IllegalArgumentException("Érvénytelen lépés: " + move);
        }
        SudokuBoard updated = board.withCellValue(move.getRow(), move.getCol(), move.getValue());
        LOGGER.info("Lépés alkalmazva: {}", move);
        return updated;
    }

    /**
     * Ellenőrzi, hogy a Sudoku tábla teljes egészében és szabályosan ki van-e töltve.
     *
     * @param board az ellenőrizendő tábla
     * @return igaz, ha a játékos megnyerte a játékot
     */
    public boolean isSolved(SudokuBoard board) {
        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            Set<Integer> rowDigits = new HashSet<>();
            Set<Integer> colDigits = new HashSet<>();
            for (int j = 0; j < SudokuBoard.SIZE; j++) {
                int rVal = board.getCell(i, j).getValue();
                int cVal = board.getCell(j, i).getValue();
                if (rVal < 1 || rVal > 9 || cVal < 1 || cVal > 9) {
                    return false;
                }
                if (!rowDigits.add(rVal) || !colDigits.add(cVal)) {
                    return false;
                }
            }
        }

        for (int boxRow = 0; boxRow < 3; boxRow++) {
            for (int boxCol = 0; boxCol < 3; boxCol++) {
                Set<Integer> boxDigits = new HashSet<>();
                for (int r = boxRow * 3; r < boxRow * 3 + 3; r++) {
                    for (int c = boxCol * 3; c < boxCol * 3 + 3; c++) {
                        int val = board.getCell(r, c).getValue();
                        if (!boxDigits.add(val)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /**
     * Formázott ASCII formátumban kirajzolja a 9x9-es Sudoku játéktáblát.
     *
     * @param board a megjelenítendő Sudoku tábla
     * @return a tábla szöveges reprezentációja
     */
    public String renderBoard(SudokuBoard board) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n     1 2 3   4 5 6   7 8 9\n");
        sb.append("   +-------+-------+-------+\n");

        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            sb.append(" ").append(r + 1).append(" | ");
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                int val = board.getCell(r, c).getValue();
                sb.append(val == 0 ? "." : val).append(' ');
                if ((c + 1) % 3 == 0) {
                    sb.append("| ");
                }
            }
            sb.append('\n');
            if ((r + 1) % 3 == 0) {
                sb.append("   +-------+-------+-------+\n");
            }
        }
        return sb.toString();
    }
}
