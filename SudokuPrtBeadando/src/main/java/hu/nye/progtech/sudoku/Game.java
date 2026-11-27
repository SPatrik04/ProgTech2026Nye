package hu.nye.progtech.sudoku;

import hu.nye.progtech.sudoku.parser.CommandParser;
import hu.nye.progtech.sudoku.parser.CommandParser.ParsedCommand;
import hu.nye.progtech.sudoku.game.SudokuEngine;
import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.modell.SudokuBoard;
import hu.nye.progtech.sudoku.parser.BoardParser;
import hu.nye.progtech.sudoku.repository.HighScoreRepository;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A parancssoros Sudoku játékmenetet irányító osztály.
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final BoardParser boardParser;
    private final CommandParser commandParser;
    private final SudokuEngine sudokuEngine;
    private final HighScoreRepository highScoreRepository;

    /**
     * Létrehoz egy új Game példányt a szükséges komponensekkel.
     */
    public Game() {
        this.boardParser = new BoardParser();
        this.commandParser = new CommandParser();
        this.sudokuEngine = new SudokuEngine();
        this.highScoreRepository = new HighScoreRepository();
    }

    /**
     * Elindítja a Sudoku játékot; opcionális bemeneti fájl hiányában üres pályáról indul.
     *
     * @param initialFilePath az opcionális kezdő pályafájl elérési útja
     */
    public void start(String initialFilePath) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== SUDOKU (Parancssoros Implementáció) ===");
        System.out.print("Add meg a neved (Enter = Player): ");
        String nameInput = scanner.nextLine().trim();
        String playerName = nameInput.isEmpty() ? "Player" : nameInput;

        SudokuBoard board = loadInitialBoard(initialFilePath);
        printHelp();

        boolean running = true;
        while (running) {
            System.out.println(sudokuEngine.renderBoard(board));
            System.out.print("[" + playerName + "] > ");
            String input = scanner.nextLine();
            ParsedCommand cmd = commandParser.parse(input);

            switch (cmd.getType()) {
                case EXIT -> {
                    System.out.println("Kilépés a játékból. Viszlát!");
                    running = false;
                }
                case HELP -> printHelp();
                case HIGHSCORE -> System.out.println(highScoreRepository.formatHighScoreTable());
                case LOAD_TXT -> board = handleLoadTxt(board, cmd.getArgument().orElse(""));
                case SAVE_TXT -> handleSaveTxt(board, cmd.getArgument().orElse("sudoku_out.txt"));
                case SAVE_GAME -> handleSaveGame(board, cmd.getArgument().orElse("savegame.json"));
                case LOAD_GAME -> board = handleLoadGame(board, cmd.getArgument().orElse(""));
                case MOVE -> {
                    Move move = cmd.getMove().orElseThrow();
                    if (!sudokuEngine.isValidMove(board, move)) {
                        System.out.println("Érvénytelen lépés! A mező rögzített vagy ütközik a Sudoku szabályokkal.");
                    } else {
                        board = sudokuEngine.applyMove(board, move);
                        if (sudokuEngine.isSolved(board)) {
                            System.out.println(sudokuEngine.renderBoard(board));
                            System.out.println("GRATULÁLOK, " + playerName + "! Sikeresen megoldottad a Sudokut!");
                            highScoreRepository.recordWin(playerName);
                            System.out.println(highScoreRepository.formatHighScoreTable());
                            running = false;
                        }
                    }
                }
                default -> System.out.println("Ismeretlen parancs! Írd be a HELP szót a parancsok listájához.");
            }
        }
    }

    private SudokuBoard loadInitialBoard(String initialFilePath) {
        if (initialFilePath != null && !initialFilePath.isBlank()) {
            try {
                SudokuBoard loaded = boardParser.loadFromTextFile(Path.of(initialFilePath));
                System.out.println("Pálya sikeresen betöltve: " + initialFilePath);
                return loaded;
            } catch (IOException e) {
                LOGGER.warn("A bemeneti fájl nem található vagy hibás ({}), üres tábla indul.", initialFilePath, e);
                System.out.println("Bemeneti fájl nem tölthető be (" + e.getMessage() + "), üres pályáról indulunk.");
            }
        } else {
            System.out.println("Nincs megadva bemeneti fájl, üres pályáról indulunk.");
        }
        return boardParser.createEmptyBoard();
    }

    private SudokuBoard handleLoadTxt(SudokuBoard currentBoard, String fileName) {
        try {
            SudokuBoard loaded = boardParser.loadFromTextFile(Path.of(fileName));
            System.out.println("Pálya betöltve szövegfájlból: " + fileName);
            return loaded;
        } catch (IOException e) {
            System.out.println("Betöltési hiba: " + e.getMessage());
            return currentBoard;
        }
    }

    private void handleSaveTxt(SudokuBoard board, String fileName) {
        try {
            boardParser.saveToTextFile(board, Path.of(fileName));
            System.out.println("Aktuális tábla mentve szövegfájlból: " + fileName);
        } catch (IOException e) {
            System.out.println("Mentési hiba: " + e.getMessage());
        }
    }

    private void handleSaveGame(SudokuBoard board, String fileName) {
        try {
            boardParser.saveGameState(board, Path.of(fileName));
            System.out.println("Folyamatban lévő játékállás mentve: " + fileName);
        } catch (IOException e) {
            System.out.println("Játékmentési hiba: " + e.getMessage());
        }
    }

    private SudokuBoard handleLoadGame(SudokuBoard currentBoard, String fileName) {
        try {
            SudokuBoard loaded = boardParser.loadGameState(Path.of(fileName));
            System.out.println("Mentett játékállás visszatöltve: " + fileName);
            return loaded;
        } catch (IOException e) {
            System.out.println("Visszatöltési hiba: " + e.getMessage());
            return currentBoard;
        }
    }

    private void printHelp() {
        System.out.println("\nElérhető parancsok:");
        System.out.println("  <SOR> <OSZLOP> <ÉRTÉK>  - Szám beírása (pl. 1 3 4 vagy 1 c 4; 0 = mező törlése)");
        System.out.println("  LOAD <fájl.txt>         - Pálya betöltése szövegfájlból");
        System.out.println("  SAVE <fájl.txt>         - Aktuális állás kiírása szövegfájlból");
        System.out.println("  SAVEGAME <fájl.json|xml> - Folyamatban lévő játék mentése JSON vagy XML fájlba");
        System.out.println("  LOADGAME <fájl.json|xml> - Mentett játék folytatása JSON vagy XML fájlból");
        System.out.println("  HIGHSCORE               - Győzelmi dicsőséglista megjelenítése");
        System.out.println("  HELP                    - Súgó megjelenítése");
        System.out.println("  EXIT                    - Kilépés\n");
    }
}
