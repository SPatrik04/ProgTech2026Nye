package hu.nye.progtech.rushhour.modell;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;

/**
 * Egy céljármű kijáratát reprezentáló immutábilis értékobjektum.
 */
public final class Exit {

    private final char vehicleId;
    private final int row;
    private final int col;
    private final Direction exitDirection;

    /**
     * Létrehoz egy kijáratot a tábla szélén.
     *
     * @param vehicleId     céljármű azonosítója ('A' vagy 'B')
     * @param row           kijárat 0-alapú sorindexe
     * @param col           kijárat 0-alapú oszlopindexe
     * @param exitDirection irány, amerre a jármű elhagyja a táblát
     */
    @JsonCreator
    public Exit(
            @JsonProperty("vehicleId") char vehicleId,
            @JsonProperty("row") int row,
            @JsonProperty("col") int col,
            @JsonProperty("exitDirection") Direction exitDirection) {
        this.vehicleId = Character.toUpperCase(vehicleId);
        this.row = row;
        this.col = col;
        this.exitDirection = Objects.requireNonNull(exitDirection, "A kijárat iránya nem lehet null.");
    }

    public char getVehicleId() {
        return vehicleId;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public Direction getExitDirection() {
        return exitDirection;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Exit exit)) {
            return false;
        }
        return vehicleId == exit.vehicleId
                && row == exit.row
                && col == exit.col
                && exitDirection == exit.exitDirection;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, row, col, exitDirection);
    }

    @Override
    public String toString() {
        return "Exit{vehicleId=" + vehicleId + ", row=" + row
                + ", col=" + col + ", exitDirection=" + exitDirection + '}';
    }
}
