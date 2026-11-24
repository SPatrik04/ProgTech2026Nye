package hu.nye.progtech.sudoku.game;

import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.modell.SudokuBoard;
import hu.nye.progtech.sudoku.parser.BoardParser;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuEngineTest {

    private SudokuEngine engine;
    private BoardParser parser;

    @BeforeEach
    void setUp() {
        engine = new SudokuEngine();
        parser = new BoardParser();
    }

    @Test
    void testValidAndInvalidMoves() throws IOException {
        SudokuBoard board = parser.parseTextLines(List.of(
                "5 3 0 0 7 0 0 0 0",
                "6 0 0 1 9 5 0 0 0",
                "0 9 8 0 0 0 0 6 0",
                "8 0 0 0 6 0 0 0 3",
                "4 0 0 8 0 3 0 0 1",
                "7 0 0 0 2 0 0 0 6",
                "0 6 0 0 0 0 2 8 0",
                "0 0 0 4 1 9 0 0 5",
                "0 0 0 0 8 0 0 7 9"
        ));

        assertFalse(engine.isValidMove(board, new Move(0, 0, 1)));
        assertFalse(engine.isValidMove(board, new Move(0, 2, 5)));
        assertFalse(engine.isValidMove(board, new Move(0, 2, 8)));
        assertFalse(engine.isValidMove(board, new Move(0, 2, 6)));

        Move validMove = new Move(0, 2, 4);
        assertTrue(engine.isValidMove(board, validMove));
        SudokuBoard updated = engine.applyMove(board, validMove);
        assertEquals(4, updated.getCell(0, 2).getValue());

        SudokuBoard cleared = engine.applyMove(updated, new Move(0, 2, 0));
        assertEquals(0, cleared.getCell(0, 2).getValue());
    }

    @Test
    void testApplyInvalidMoveThrowsException() {
        SudokuBoard empty = parser.createEmptyBoard();
        SudokuBoard withFive = engine.applyMove(empty, new Move(0, 0, 5));
        assertThrows(IllegalArgumentException.class,
                () -> engine.applyMove(withFive, new Move(0, 1, 5)));
    }

    @Test
    void testSolvedBoardDetectionAndRendering() throws IOException {
        SudokuBoard almostSolved = parser.parseTextLines(List.of(
                "5 3 4 6 7 8 9 1 2",
                "6 7 2 1 9 5 3 4 8",
                "1 9 8 3 4 2 5 6 7",
                "8 5 9 7 6 1 4 2 3",
                "4 2 6 8 5 3 7 9 1",
                "7 1 3 9 2 4 8 5 6",
                "9 6 1 5 3 7 2 8 4",
                "2 8 7 4 1 9 6 3 5",
                "3 4 5 2 8 6 1 7 0"
        ));

        assertFalse(engine.isSolved(almostSolved));
        SudokuBoard solved = engine.applyMove(almostSolved, new Move(8, 8, 9));
        assertTrue(engine.isSolved(solved));

        String rendered = engine.renderBoard(solved);
        assertTrue(rendered.contains("+-------+-------+-------+"));
    }
}