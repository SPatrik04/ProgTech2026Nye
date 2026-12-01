package hu.nye.progtech.rushhour.modell;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Az NxM-es Rush Hour játéktáblát reprezentáló immutábilis osztály.
 */
public final class RushHourBoard {

    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;
    private final List<Exit> exits;

    /**
     * Létrehoz egy immutábilis NxM-es Rush Hour táblát.
     *
     * @param rows     sorok száma (N)
     * @param cols     oszlopok száma (M)
     * @param vehicles a táblán lévő járművek listája
     * @param exits    a céljárművek kijáratai
     */
    @JsonCreator
    public RushHourBoard(
            @JsonProperty("rows") int rows,
            @JsonProperty("cols") int cols,
            @JsonProperty("vehicles") List<Vehicle> vehicles,
            @JsonProperty("exits") List<Exit> exits) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("A tábla méreteinek pozitívnak kell lenniük.");
        }
        this.rows = rows;
        this.cols = cols;
        this.vehicles = List.copyOf(Objects.requireNonNull(vehicles, "A járművek listája nem lehet null."));
        this.exits = List.copyOf(Objects.requireNonNull(exits, "A kijáratok listája nem lehet null."));
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public List<Exit> getExits() {
        return exits;
    }

    /**
     * Megkeres egy járművet az azonosítója alapján.
     *
     * @param id jármű azonosítója
     * @return a megtalált jármű Optional-ben
     */
    public Optional<Vehicle> findVehicle(char id) {
        char normalized = Character.toUpperCase(id);
        return vehicles.stream()
                .filter(v -> v.getId() == normalized)
                .findFirst();
    }

    /**
     * Megkeresi az adott céljárműhöz tartozó kijáratot.
     *
     * @param vehicleId céljármű azonosítója
     * @return a kijárat Optional-ben
     */
    public Optional<Exit> findExitFor(char vehicleId) {
        char normalized = Character.toUpperCase(vehicleId);
        return exits.stream()
                .filter(e -> e.getVehicleId() == normalized)
                .findFirst();
    }

    /**
     * Új táblát ad vissza, amelyben a megadott jármű állapota frissült.
     *
     * @param updated a frissített jármű
     * @return új RushHourBoard példány
     */
    public RushHourBoard withUpdatedVehicle(Vehicle updated) {
        List<Vehicle> nextVehicles = new ArrayList<>(vehicles.size());
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId() == updated.getId()) {
                nextVehicles.add(updated);
            } else {
                nextVehicles.add(vehicle);
            }
        }
        return new RushHourBoard(rows, cols, nextVehicles, exits);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RushHourBoard that)) {
            return false;
        }
        return rows == that.rows
                && cols == that.cols
                && Objects.equals(vehicles, that.vehicles)
                && Objects.equals(exits, that.exits);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, vehicles, exits);
    }

    @Override
    public String toString() {
        return "RushHourBoard{rows=" + rows + ", cols=" + cols
                + ", vehicles=" + vehicles + ", exits=" + exits + '}';
    }
}
