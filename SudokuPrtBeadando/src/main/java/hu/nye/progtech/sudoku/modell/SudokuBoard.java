package hu.nye.progtech.sudoku.modell;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Immutábilis Value Object a 9x9-es Sudoku játéktábla teljes állapotának reprezentálására.
 */
public final class SudokuBoard {

    public static final int SIZE = 9;
    private final List<Cell> cells;

    /**
     * Létrehoz egy új immutábilis Sudoku táblát 81 cellából.
     *
     * @param cells a 81 darab cellát tartalmazó lista
     */
    @JsonCreator
    public SudokuBoard(@JsonProperty("cells") List<Cell> cells) {
        Objects.requireNonNull(cells, "A cellák listája nem lehet null.");
        if (cells.size() != SIZE * SIZE) {
            throw new IllegalArgumentException("A Sudoku táblának pontosan 81 cellából kell állnia.");
        }
        List<Cell> sorted = new ArrayList<>(cells);
        sorted.sort(Comparator.comparingInt(Cell::getRow).thenComparingInt(Cell::getCol));
        this.cells = List.copyOf(sorted);
    }

    /**
     * Visszaadja a tábla összes cellájának megváltoztathatatlan listáját.
     *
     * @return a 81 cella listája
     */
    public List<Cell> getCells() {
        return cells;
    }

    /**
     * Lekérdezi az adott sorban és oszlopban található cellát.
     *
     * @param row 0-indexelt sor (0..8)
     * @param col 0-indexelt oszlop (0..8)
     * @return a megfelelő Cell objektum
     */
    public Cell getCell(int row, int col) {
        if (row < 0 || row >= SIZE || col < 0 || col >= SIZE) {
            throw new IllegalArgumentException("Érvénytelen cella koordináta: " + row + ", " + col);
        }
        return cells.get(row * SIZE + col);
    }

    /**
     * Új immutábilis SudokuBoard példányt ad vissza egyetlen cella értékének módosításával.
     *
     * @param row 0-indexelt sor
     * @param col 0-indexelt oszlop
     * @param newValue az új érték (0..9)
     * @return a frissített tábla
     */
    public SudokuBoard withCellValue(int row, int col, int newValue) {
        List<Cell> updated = new ArrayList<>(cells);
        int index = row * SIZE + col;
        updated.set(index, updated.get(index).withValue(newValue));
        return new SudokuBoard(updated);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SudokuBoard that = (SudokuBoard) o;
        return Objects.equals(cells, that.cells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cells);
    }

    @Override
    public String toString() {
        return "SudokuBoard{" + "cells=" + cells.size() + '}';
    }
}
