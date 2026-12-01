package hu.nye.progtech.rushhour.modell;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/**
 * Egy járművet reprezentáló immutábilis értékobjektum (VO).
 */
public final class Vehicle {

    private final char id;
    private final int row;
    private final int col;
    private final int length;
    private final Orientation orientation;

    /**
     * Létrehoz egy új, immutábilis járművet.
     *
     * @param id          egyedi nagybetűs azonosító ('A' humán, 'B' AI)
     * @param row         bal felső sarok 0-alapú sorindexe
     * @param col         bal felső sarok 0-alapú oszlopindexe
     * @param length      jármű hossza (2 vagy 3)
     * @param orientation rögzített irány
     */
    @JsonCreator
    public Vehicle(
            @JsonProperty("id") char id,
            @JsonProperty("row") int row,
            @JsonProperty("col") int col,
            @JsonProperty("length") int length,
            @JsonProperty("orientation") Orientation orientation) {
        if (!Character.isUpperCase(id)) {
            throw new IllegalArgumentException("A jármű azonosítója csak nagybetű lehet.");
        }
        if (length < 2 || length > 3) {
            throw new IllegalArgumentException("A jármű hossza csak 2 vagy 3 lehet.");
        }
        this.id = id;
        this.row = row;
        this.col = col;
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "Az orientáció nem lehet null.");
    }

    public char getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * Ellenőrzi, hogy a jármű elfoglalja-e az adott koordinátájú mezőt.
     *
     * @param targetRow 0-alapú sorindex
     * @param targetCol 0-alapú oszlopindex
     * @return true, ha a jármű lefedi a mezőt
     */
    public boolean occupies(int targetRow, int targetCol) {
        if (orientation == Orientation.HORIZONTAL) {
            return targetRow == row && targetCol >= col && targetCol < col + length;
        }
        return targetCol == col && targetRow >= row && targetRow < row + length;
    }

    /**
     * Visszaad egy új jármű példányt a megadott irányba és lépésszámmal elcsúsztatva.
     *
     * @param direction csúsztatás iránya
     * @param steps     lépések száma
     * @return eltolt új Vehicle objektum
     */
    public Vehicle slide(Direction direction, int steps) {
        int newRow = row + direction.getRowDelta() * steps;
        int newCol = col + direction.getColDelta() * steps;
        return new Vehicle(id, newRow, newCol, length, orientation);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle vehicle)) {
            return false;
        }
        return id == vehicle.id
                && row == vehicle.row
                && col == vehicle.col
                && length == vehicle.length
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, row, col, length, orientation);
    }

    @Override
    public String toString() {
        return "Vehicle{id=" + id + ", row=" + row + ", col=" + col
                + ", length=" + length + ", orientation=" + orientation + '}';
    }
}
