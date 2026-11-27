package hu.nye.progtech.sudoku.modell;

import java.util.Objects;

/**
 * Immutábilis Value Object egy játékos által megadott lépés tárolására.
 */
public final class Move {

    private final int row;
    private final int col;
    private final int value;

    /**
     * Létrehoz egy új lépés objektumot 0-indexelt koordinátákkal.
     *
     * @param row sor index (0..8)
     * @param col oszlop index (0..8)
     * @param value beírandó szám (1..9) vagy törlés (0)
     */
    public Move(int row, int col, int value) {
        if (row < 0 || row >= 9 || col < 0 || col >= 9) {
            throw new IllegalArgumentException("A sor és oszlop indexnek 0 és 8 között kell lennie.");
        }
        if (value < 0 || value > 9) {
            throw new IllegalArgumentException("Az értéknek 0 és 9 között kell lennie.");
        }
        this.row = row;
        this.col = col;
        this.value = value;
    }

    /**
     * Visszaadja a célcella 0-indexelt sorát.
     *
     * @return sor index
     */
    public int getRow() {
        return row;
    }

    /**
     * Visszaadja a célcella 0-indexelt oszlopát.
     *
     * @return oszlop index
     */
    public int getCol() {
        return col;
    }

    /**
     * Visszaadja a beírandó értéket.
     *
     * @return érték (0..9)
     */
    public int getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Move move = (Move) o;
        return row == move.row && col == move.col && value == move.value;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col, value);
    }

    @Override
    public String toString() {
        return "Move{" + "row=" + (row + 1) + ", col=" + (col + 1) + ", value=" + value + '}';
    }
}
