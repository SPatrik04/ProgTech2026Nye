package hu.nye.progtech.rushhour.modell;

import java.util.Objects;

/**
 * Egy csúsztatási lépést reprezentáló immutábilis értékobjektum.
 */
public final class Move {

    private final char vehicleId;
    private final Direction direction;
    private final int steps;

    /**
     * Létrehoz egy új lépést.
     *
     * @param vehicleId mozgatandó jármű azonosítója
     * @param direction eltolás iránya
     * @param steps     elmozdulás mértéke (pozitív egész)
     */
    public Move(char vehicleId, Direction direction, int steps) {
        if (steps <= 0) {
            throw new IllegalArgumentException("A lépésszámnak pozitívnak kell lennie.");
        }
        this.vehicleId = Character.toUpperCase(vehicleId);
        this.direction = Objects.requireNonNull(direction, "Az irány nem lehet null.");
        this.steps = steps;
    }

    public char getVehicleId() {
        return vehicleId;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getSteps() {
        return steps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move move)) {
            return false;
        }
        return vehicleId == move.vehicleId
                && steps == move.steps
                && direction == move.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, direction, steps);
    }

    @Override
    public String toString() {
        return "Move{vehicleId=" + vehicleId + ", direction=" + direction + ", steps=" + steps + '}';
    }
}
