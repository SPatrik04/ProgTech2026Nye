package hu.nye.progtech.rushhour.game;

import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Exit;
import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.modell.Orientation;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.modell.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A Rush Hour NxM csúsztatási szabályait és győzelmi feltételeit kezelő osztály.
 */
public class RushHourEngine {

    /**
     * Ellenőrzi, hogy a megadott csúsztatási lépés szabályos-e az aktuális táblán.
     *
     * @param board aktuális játéktábla
     * @param move  ellenőrizendő lépés
     * @return true, ha a lépés végrehajtható
     */
    public boolean isValidMove(RushHourBoard board, Move move) {
        if (board == null || move == null) {
            return false;
        }
        Optional<Vehicle> vehicleOpt = board.findVehicle(move.getVehicleId());
        if (vehicleOpt.isEmpty()) {
            return false;
        }
        Vehicle vehicle = vehicleOpt.get();
        if (!matchesOrientation(vehicle.getOrientation(), move.getDirection())) {
            return false;
        }

        Optional<Exit> exitOpt = board.findExitFor(vehicle.getId());
        for (int step = 1; step <= move.getSteps(); step++) {
            Vehicle candidate = vehicle.slide(move.getDirection(), step);
            if (collidesWithOtherVehicle(board, candidate)) {
                return false;
            }
            if (isInsideBoard(board, candidate)) {
                continue;
            }
            return exitOpt.isPresent()
                    && isValidExitStep(board, vehicle, move.getDirection(), step, exitOpt.get());
        }
        return true;
    }

    /**
     * Végrehajt egy érvényes lépést és visszaadja a frissített táblát.
     *
     * @param board aktuális játéktábla
     * @param move  végrehajtandó lépés
     * @return új játéktábla
     */
    public RushHourBoard applyMove(RushHourBoard board, Move move) {
        if (!isValidMove(board, move)) {
            throw new IllegalArgumentException("Szabálytalan lépés: " + move);
        }
        Vehicle vehicle = board.findVehicle(move.getVehicleId()).orElseThrow();
        Vehicle moved = vehicle.slide(move.getDirection(), move.getSteps());
        return board.withUpdatedVehicle(moved);
    }

    /**
     * Ellenőrzi, hogy a megadott céljármű kijutott-e a tábláról.
     *
     * @param board           aktuális játéktábla
     * @param targetVehicleId céljármű azonosítója ('A' vagy 'B')
     * @return true, ha a céljármű elhagyta a táblát a saját kijáratán
     */
    public boolean hasWon(RushHourBoard board, char targetVehicleId) {
        Optional<Vehicle> vehicleOpt = board.findVehicle(targetVehicleId);
        return vehicleOpt.isPresent() && !isInsideBoard(board, vehicleOpt.get());
    }

    /**
     * Összegyűjti az összes jelenleg szabályos lépést a táblán lévő járművekre.
     *
     * @param board aktuális játéktábla
     * @return szabályos lépések listája
     */
    public List<Move> getAllLegalMoves(RushHourBoard board) {
        List<Move> legalMoves = new ArrayList<>();
        int maxSteps = Math.max(board.getRows(), board.getCols()) + 2;

        for (Vehicle vehicle : board.getVehicles()) {
            List<Direction> directions = vehicle.getOrientation() == Orientation.HORIZONTAL
                    ? List.of(Direction.LEFT, Direction.RIGHT)
                    : List.of(Direction.UP, Direction.DOWN);

            for (Direction direction : directions) {
                for (int steps = 1; steps <= maxSteps; steps++) {
                    Move candidate = new Move(vehicle.getId(), direction, steps);
                    if (isValidMove(board, candidate)) {
                        legalMoves.add(candidate);
                    } else {
                        break;
                    }
                }
            }
        }
        return legalMoves;
    }

    /**
     * Összegyűjti a gépi játékos számára választható szabályos lépéseket
     * (kizárva azt, hogy az AI kitolja az ember céljárművét a nyerő kijáraton).
     *
     * @param board          aktuális játéktábla
     * @param humanVehicleId humán játékos céljárművének azonosítója
     * @return az AI számára engedélyezett lépések listája
     */
    public List<Move> getLegalMovesForAi(RushHourBoard board, char humanVehicleId) {
        char normalizedHuman = Character.toUpperCase(humanVehicleId);
        List<Move> result = new ArrayList<>();
        for (Move move : getAllLegalMoves(board)) {
            if (move.getVehicleId() == normalizedHuman) {
                RushHourBoard nextBoard = applyMove(board, move);
                if (hasWon(nextBoard, normalizedHuman)) {
                    continue;
                }
            }
            result.add(move);
        }
        return result;
    }

    /**
     * Megformázza a táblát parancssori megjelenítésre (a, b, c... oszlopokkal és 1..N sorokkal).
     *
     * @param board megjelenítendő játéktábla
     * @return formázott szöveges tábla
     */
    public String renderBoard(RushHourBoard board) {
        int rows = board.getRows();
        int cols = board.getCols();
        char[][] grid = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = '.';
            }
        }
        for (Vehicle vehicle : board.getVehicles()) {
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    if (vehicle.occupies(r, c)) {
                        grid[r][c] = vehicle.getId();
                    }
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("    ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append(System.lineSeparator());

        for (int r = 0; r < rows; r++) {
            char leftEdge = getEdgeSymbol(board, r, 0, Direction.LEFT);
            char rightEdge = getEdgeSymbol(board, r, cols - 1, Direction.RIGHT);
            sb.append(String.format("%2d %c", r + 1, leftEdge));
            for (int c = 0; c < cols; c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append(rightEdge).append(System.lineSeparator());
        }
        return sb.toString();
    }

    private char getEdgeSymbol(RushHourBoard board, int row, int col, Direction direction) {
        for (Exit exit : board.getExits()) {
            if (exit.getRow() == row && exit.getCol() == col && exit.getExitDirection() == direction) {
                return direction == Direction.LEFT ? '<' : '>';
            }
        }
        return '|';
    }

    private boolean matchesOrientation(Orientation orientation, Direction direction) {
        if (orientation == Orientation.HORIZONTAL) {
            return direction == Direction.LEFT || direction == Direction.RIGHT;
        }
        return direction == Direction.UP || direction == Direction.DOWN;
    }

    private boolean collidesWithOtherVehicle(RushHourBoard board, Vehicle candidate) {
        for (Vehicle other : board.getVehicles()) {
            if (other.getId() != candidate.getId() && vehiclesOverlap(candidate, other)) {
                return true;
            }
        }
        return false;
    }

    private boolean vehiclesOverlap(Vehicle first, Vehicle second) {
        for (int i = 0; i < first.getLength(); i++) {
            int r = first.getOrientation() == Orientation.VERTICAL ? first.getRow() + i : first.getRow();
            int c = first.getOrientation() == Orientation.HORIZONTAL ? first.getCol() + i : first.getCol();
            if (second.occupies(r, c)) {
                return true;
            }
        }
        return false;
    }

    private boolean isInsideBoard(RushHourBoard board, Vehicle vehicle) {
        for (int i = 0; i < vehicle.getLength(); i++) {
            int r = vehicle.getOrientation() == Orientation.VERTICAL ? vehicle.getRow() + i : vehicle.getRow();
            int c = vehicle.getOrientation() == Orientation.HORIZONTAL ? vehicle.getCol() + i : vehicle.getCol();
            if (r < 0 || r >= board.getRows() || c < 0 || c >= board.getCols()) {
                return false;
            }
        }
        return true;
    }

    private boolean isValidExitStep(
            RushHourBoard board,
            Vehicle initialVehicle,
            Direction direction,
            int exitStep,
            Exit exit) {
        if (exit.getExitDirection() != direction) {
            return false;
        }
        if (initialVehicle.getOrientation() == Orientation.HORIZONTAL
                && initialVehicle.getRow() != exit.getRow()) {
            return false;
        }
        if (initialVehicle.getOrientation() == Orientation.VERTICAL
                && initialVehicle.getCol() != exit.getCol()) {
            return false;
        }
        Vehicle previous = initialVehicle.slide(direction, exitStep - 1);
        return isInsideBoard(board, previous) && previous.occupies(exit.getRow(), exit.getCol());
    }
}
