package hu.nye.progtech.sudoku;

import hu.nye.progtech.sudoku.ai.MoveStrategy;
import hu.nye.progtech.sudoku.ai.RandomMoveStrategy;
import hu.nye.progtech.sudoku.game.RushHourEngine;
import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.modell.RushHourBoard;
import hu.nye.progtech.sudoku.parser.BoardParser;
import hu.nye.progtech.sudoku.parser.CommandParser;
import hu.nye.progtech.sudoku.parser.CommandParser.ParsedCommand;
import hu.nye.progtech.sudoku.repository.HighScoreRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A parancssoros Rush Hour NxM játékmenetet irányító osztály.
 */
public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);

    private final BoardParser boardParser;
    private final CommandParser commandParser;
    private final RushHourEngine rushHourEngine;
    private final MoveStrategy aiStrategy;
    private final HighScoreRepository highScoreRepository;

    /**
     * Létrehoz egy új Game példányt a szükséges komponensekkel.
     */
    public Game() {
        this(
                new BoardParser(),
                new CommandParser(),
                new RushHourEngine(),
                new RandomMoveStrategy(),
                new HighScoreRepository()
        );
    }

    /**
     * Létrehoz egy új Game példányt injektált függőségekkel.
     *
     * @param boardParser         pályakezelő parser
     * @param commandParser       parancsértelmező
     * @param rushHourEngine      játékszabály-motor
     * @param aiStrategy          AI lépésválasztó stratégia
     * @param highScoreRepository SQLite ranglista repository
     */
    public Game(
            BoardParser boardParser,
            CommandParser commandParser,
            RushHourEngine rushHourEngine,
            MoveStrategy aiStrategy,
            HighScoreRepository highScoreRepository) {
        this.boardParser = boardParser;
        this.commandParser = commandParser;
        this.rushHourEngine = rushHourEngine;
        this.aiStrategy = aiStrategy;
        this.highScoreRepository = highScoreRepository;
    }

    /**
     * Elindítja a Rush Hour NxM játékot; opcionális bemeneti fájl hiányában alapértelmezett pályáról indul.
     *
     * @param initialFilePath az opcionális kezdő pályafájl elérési útja
     */
    public void start(String initialFilePath) {
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("=== RUSH HOUR NxM (Humán 'A' vs AI 'B') ===");
        System.out.print("Add meg a neved (Enter = Player): ");
        String nameInput = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        String playerName = nameInput.isEmpty() ? "Player" : nameInput;

        RushHourBoard board = loadInitialBoard(initialFilePath);
        printHelp();

        boolean running = true;
        while (running && scanner.hasNextLine()) {
            System.out.println(rushHourEngine.renderBoard(board));
            System.out.print("[" + playerName + " ('A')] > ");
            String input = scanner.nextLine();
            ParsedCommand cmd = commandParser.parse(input);

            switch (cmd.getType()) {
                case EXIT -> {
                    System.out.println("Kilépés a játékból. Viszlát!");
                    running = false;
                }
                case HELP -> printHelp();
                case HIGHSCORE -> System.out.println(highScoreRepository.formatHighScoreTable());
                case LOAD_TXT -> board = handleLoadTxt(board, cmd.getArgument().orElse("board.txt"));
                case SAVE_TXT -> handleSaveTxt(board, cmd.getArgument().orElse("rushhour_board.txt"));
                case SAVE_GAME -> handleSaveGame(board, cmd.getArgument().orElse("savegame.json"));
                case LOAD_GAME -> board = handleLoadGame(board, cmd.getArgument().orElse("savegame.json"));
                case MOVE -> {
                    Move move = cmd.getMove().orElseThrow();
                    if (!rushHourEngine.isValidMove(board, move)) {
                        System.out.println("Érvénytelen lépés! Ütközik, rossz az irány, vagy lelépne a tábláról.");
                    } else {
                        board = rushHourEngine.applyMove(board, move);
                        if (rushHourEngine.hasWon(board, 'A')) {
                            System.out.println(rushHourEngine.renderBoard(board));
                            System.out.println("GRATULÁLOK, " + playerName + "! Az 'A' jármű kijutott, NYERTÉL!");
                            highScoreRepository.recordWin(playerName);
                            System.out.println(highScoreRepository.formatHighScoreTable());
                            running = false;
                        } else {
                            board = executeAiTurn(board);
                            if (rushHourEngine.hasWon(board, 'B')) {
                                System.out.println(rushHourEngine.renderBoard(board));
                                System.out.println("A gép ('B') kijutott a kijáratán. Az AI nyert!");
                                highScoreRepository.recordWin("AI");
                                System.out.println(highScoreRepository.formatHighScoreTable());
                                running = false;
                            }
                        }
                    }
                }
                default -> System.out.println("Ismeretlen parancs! Írd be a HELP szót a parancsok listájához.");
            }
        }
    }

    private RushHourBoard executeAiTurn(RushHourBoard board) {
        List<Move> legalAiMoves = rushHourEngine.getLegalMovesForAi(board, 'A');
        Optional<Move> aiMoveOpt = aiStrategy.chooseMove(board, legalAiMoves);
        if (aiMoveOpt.isEmpty()) {
            System.out.println("Az AI nem tud lépni.");
            return board;
        }
        Move aiMove = aiMoveOpt.get();
        System.out.println("AI lépése: " + aiMove.getVehicleId()
                + " " + aiMove.getDirection() + " " + aiMove.getSteps());
        return rushHourEngine.applyMove(board, aiMove);
    }

    private RushHourBoard loadInitialBoard(String initialFilePath) {
        if (initialFilePath != null && !initialFilePath.isBlank()) {
            try {
                RushHourBoard loaded = boardParser.loadFromTextFile(Path.of(initialFilePath));
                System.out.println("Pálya sikeresen betöltve: " + initialFilePath);
                return loaded;
            } catch (IOException e) {
                LOGGER.warn("A bemeneti fájl nem található vagy hibás ({}), alapértelmezett tábla indul.",
                        initialFilePath);
                System.out.println("Bemeneti fájl nem tölthető be (" + e.getMessage() + "), alapértelmezett pálya.");
            }
        } else {
            System.out.println("Nincs megadva bemeneti fájl, alapértelmezett 6x12-es pályáról indulunk.");
        }
        return boardParser.createDefaultBoard();
    }

    private RushHourBoard handleLoadTxt(RushHourBoard currentBoard, String fileName) {
        try {
            RushHourBoard loaded = boardParser.loadFromTextFile(Path.of(fileName));
            System.out.println("Pálya betöltve szövegfájlból: " + fileName);
            return loaded;
        } catch (IOException e) {
            System.out.println("Betöltési hiba: " + e.getMessage());
            return currentBoard;
        }
    }

    private void handleSaveTxt(RushHourBoard board, String fileName) {
        try {
            boardParser.saveToTextFile(board, Path.of(fileName));
            System.out.println("Aktuális tábla mentve szövegfájlba: " + fileName);
        } catch (IOException e) {
            System.out.println("Mentési hiba: " + e.getMessage());
        }
    }

    private void handleSaveGame(RushHourBoard board, String fileName) {
        try {
            boardParser.saveGameState(board, Path.of(fileName));
            System.out.println("Folyamatban lévő játékállás mentve: " + fileName);
        } catch (IOException e) {
            System.out.println("Játékmentési hiba: " + e.getMessage());
        }
    }

    private RushHourBoard handleLoadGame(RushHourBoard currentBoard, String fileName) {
        try {
            RushHourBoard loaded = boardParser.loadGameState(Path.of(fileName));
            System.out.println("Mentett játékállás visszatöltve: " + fileName);
            return loaded;
        } catch (IOException e) {
            System.out.println("Visszatöltési hiba: " + e.getMessage());
            return currentBoard;
        }
    }

    private void printHelp() {
        System.out.println("\nElérhető parancsok:");
        System.out.println("  <JÁRMŰ> <IRÁNY> [LÉPÉS]  - Jármű eltolása (pl. A R 2 vagy C FEL)");
        System.out.println("  LOAD <fájl.txt>          - Pálya betöltése szövegfájlból");
        System.out.println("  SAVE <fájl.txt>          - Aktuális állás kiírása szövegfájlba");
        System.out.println("  SAVEGAME <fájl.json|xml> - Folyamatban lévő játék mentése JSON/XML-be");
        System.out.println("  LOADGAME <fájl.json|xml> - Mentett játék folytatása JSON/XML-ből");
        System.out.println("  HIGHSCORE                - Győzelmi dicsőséglista megjelenítése");
        System.out.println("  HELP                     - Súgó megjelenítése");
        System.out.println("  EXIT                     - Kilépés\n");
    }
}
