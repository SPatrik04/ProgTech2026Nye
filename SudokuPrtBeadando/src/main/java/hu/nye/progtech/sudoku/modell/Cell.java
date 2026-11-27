package hu.nye.progtech.sudoku.modell;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/**
 * Immutábilis Value Object a Sudoku tábla egyetlen cellájának reprezentálására.
 */
public final class Cell {

    private final int row;
    private final int col;
    private final int value;
    private final boolean fixed;

    /**
     * Létrehoz egy új immutábilis cella objektumot.
     *
     * @param row a sor 0-indexelt pozíciója (0..8)
     * @param col az oszlop 0-indexelt pozíciója (0..8)
     * @param value a cella értéke (0 = üres, 1..9 = számjegy)
     * @param fixed igaz, ha a cella az eredeti feladvány része és nem módosítható
     */
    @JsonCreator
    public Cell(
            @JsonProperty("row") int row,
            @JsonProperty("col") int col,
            @JsonProperty("value") int value,
            @JsonProperty("fixed") boolean fixed) {
        if (row < 0 || row >= 9 || col < 0 || col >= 9) {
            throw new IllegalArgumentException("A koordinátáknak 0 és 8 között kell lenniük.");
        }
        if (value < 0 || value > 9) {
            throw new IllegalArgumentException("A cella értékének 0 és 9 között kell lennie.");
        }
        this.row = row;
        this.col = col;
        this.value = value;
        this.fixed = fixed;
    }

    /**
     * Visszaadja a 0-indexelt sort.
     *
     * @return sor index
     */
    public int getRow() {
        return row;
    }

    /**
     * Visszaadja a 0-indexelt oszlopot.
     *
     * @return oszlop index
     */
    public int getCol() {
        return col;
    }

    /**
     * Visszaadja a cella aktuális értékét (0 ha üres).
     *
     * @return cella értéke
     */
    public int getValue() {
        return value;
    }

    /**
     * Megadja, hogy a cella rögzített (előre megadott) elem-e.
     *
     * @return igaz, ha nem módosítható
     */
    public boolean isFixed() {
        return fixed;
    }

    /**
     * Új immutábilis Cell példányt ad vissza a módosított értékkel.
     *
     * @param newValue az új érték (0..9)
     * @return az új cella objektum
     */
    public Cell withValue(int newValue) {
        return new Cell(row, col, newValue, fixed);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Cell cell = (Cell) o;
        return row == cell.row && col == cell.col && value == cell.value && fixed == cell.fixed;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col, value, fixed);
    }

    @Override
    public String toString() {
        return "Cell{" + "row=" + row + ", col=" + col + ", value=" + value + ", fixed=" + fixed + '}';
    }
}
