package hu.nye.progtech.rushhour;

import hu.nye.progtech.rushhour.ai.MoveStrategy;
import hu.nye.progtech.rushhour.ai.RandomMoveStrategy;
import hu.nye.progtech.rushhour.game.RushHourEngine;
import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.parser.BoardParser;
import hu.nye.progtech.rushhour.parser.CommandParser;
import hu.nye.progtech.rushhour.parser.CommandParser.ParsedCommand;
import hu.nye.progtech.rushhour.repository.HighScoreRepository;
import java.io.IOException;
import java.io.PrintStream;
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
    private final Scanner scanner;
    private final PrintStream out;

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
        this(
                boardParser,
                commandParser,
                rushHourEngine,
                aiStrategy,
                highScoreRepository,
                new Scanner(System.in, StandardCharsets.UTF_8),
                new PrintStream(System.out, true, StandardCharsets.UTF_8)
        );
    }

    /**
     * Létrehoz egy új Game példányt injektált függőségekkel és I/O folyamokkal.
     *
     * @param boardParser         pályakezelő parser
     * @param commandParser       parancsértelmező
     * @param rushHourEngine      játékszabály-motor
     * @param aiStrategy          AI lépésválasztó stratégia
     * @param highScoreRepository SQLite ranglista repository
     * @param scanner             bemeneti olvasó
     * @param out                 kimeneti adatfolyam
     */
    public Game(
            BoardParser boardParser,
            CommandParser commandParser,
            RushHourEngine rushHourEngine,
            MoveStrategy aiStrategy,
            HighScoreRepository highScoreRepository,
            Scanner scanner,
            PrintStream out) {
        this.boardParser = boardParser;
        this.commandParser = commandParser;
        this.rushHourEngine = rushHourEngine;
        this.aiStrategy = aiStrategy;
        this.highScoreRepository = highScoreRepository;
        this.scanner = scanner;
        this.out = out;
    }

    /**
     * Elindítja a Rush Hour NxM játékot.
     *
     * @param initialFilePath az opcionális kezdő pályafájl elérési útja
     */
    public void start(String initialFilePath) {
        out.println("=== RUSH HOUR NxM (Humán 'A' vs AI 'B') ===");
        out.print("Add meg a neved (Enter = Player): ");
        String nameInput = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        String playerName = nameInput.isEmpty() ? "Player" : nameInput;

        RushHourBoard board = loadInitialBoard(initialFilePath);
        printHelp();

        boolean running = true;
        while (running && scanner.hasNextLine()) {
            out.println(rushHourEngine.renderBoard(board));
            out.print("[" + playerName + " ('A')] > ");
            String input = scanner.nextLine();
            ParsedCommand cmd = commandParser.parse(input);

            switch (cmd.getType()) {
                case EXIT -> {
                    out.println("Kilépés a játékból. Viszlát!");
                    running = false;
                }
                case HELP -> printHelp();
                case HIGHSCORE -> out.println(highScoreRepository.formatHighScoreTable());
                case LOAD_TXT -> board = handleLoadTxt(
                        board, cmd.getArgument().orElse("board.txt"));
                case SAVE_TXT -> handleSaveTxt(
                        board, cmd.getArgument().orElse("rushhour_board.txt"));
                case SAVE_GAME -> handleSaveGame(
                        board, cmd.getArgument().orElse("savegame.json"));
                case LOAD_GAME -> board = handleLoadGame(
                        board, cmd.getArgument().orElse("savegame.json"));
                case MOVE -> {
                    Move move = cmd.getMove().orElseThrow();
                    if (!rushHourEngine.isValidMove(board, move)) {
                        out.println("Érvénytelen lépés! Ütközik, rossz az irány, vagy lelépne.");
                    } else {
                        board = rushHourEngine.applyMove(board, move);
                        if (rushHourEngine.hasWon(board, 'A')) {
                            out.println(rushHourEngine.renderBoard(board));
                            out.println("GRATULÁLOK, " + playerName
                                    + "! Az 'A' jármű kijutott, NYERTÉL!");
                            highScoreRepository.recordWin(playerName);
                            out.println(highScoreRepository.formatHighScoreTable());
                            running = false;
                        } else if (rushHourEngine.hasWon(board, 'B')) {
                            out.println(rushHourEngine.renderBoard(board));
                            out.println("A gép ('B') kijutott a kijáratán. Az AI nyert!");
                            highScoreRepository.recordWin("AI");
                            out.println(highScoreRepository.formatHighScoreTable());
                            running = false;
                        } else {
                            board = executeAiTurn(board);
                            if (rushHourEngine.hasWon(board, 'B')) {
                                out.println(rushHourEngine.renderBoard(board));
                                out.println("A gép ('B') kijutott a kijáratán. Az AI nyert!");
                                highScoreRepository.recordWin("AI");
                                out.println(highScoreRepository.formatHighScoreTable());
                                running = false;
                            }
                        }
                    }
                }
                default -> out.println("Ismeretlen parancs! Írd be a HELP szót a listához.");
            }
        }
    }

    private RushHourBoard executeAiTurn(RushHourBoard board) {
        List<Move> legalAiMoves = rushHourEngine.getLegalMovesForAi(board, 'A');
        Optional<Move> aiMoveOpt = aiStrategy.chooseMove(board, legalAiMoves);
        if (aiMoveOpt.isEmpty()) {
            out.println("Az AI nem tud lépni.");
            return board;
        }
        Move aiMove = aiMoveOpt.get();
        out.println("AI lépése: " + aiMove.getVehicleId()
                + " " + aiMove.getDirection() + " " + aiMove.getSteps());
        return rushHourEngine.applyMove(board, aiMove);
    }

    private RushHourBoard loadInitialBoard(String initialFilePath) {
        if (initialFilePath != null && !initialFilePath.isBlank()) {
            try {
                RushHourBoard loaded = boardParser.loadFromTextFile(Path.of(initialFilePath));
                out.println("Pálya sikeresen betöltve: " + initialFilePath);
                return loaded;
            } catch (IOException e) {
                LOGGER.warn("A bemeneti fájl nem található vagy hibás ({}).", initialFilePath);
                out.println("Bemeneti fájl nem tölthető be (" + e.getMessage()
                        + "), alapértelmezett pálya.");
            }
        } else {
            out.println("Nincs megadva bemeneti fájl, alapértelmezett pályafájlból indulunk.");
        }
        return boardParser.createDefaultBoard();
    }

    private RushHourBoard handleLoadTxt(RushHourBoard currentBoard, String fileName) {
        try {
            RushHourBoard loaded = boardParser.loadFromTextFile(Path.of(fileName));
            out.println("Pálya betöltve szövegfájlból: " + fileName);
            return loaded;
        } catch (IOException e) {
            out.println("Betöltési hiba: " + e.getMessage());
            return currentBoard;
        }
    }

    private void handleSaveTxt(RushHourBoard board, String fileName) {
        try {
            boardParser.saveToTextFile(board, Path.of(fileName));
            out.println("Aktuális tábla mentve szövegfájlba: " + fileName);
        } catch (IOException e) {
            out.println("Mentési hiba: " + e.getMessage());
        }
    }

    private void handleSaveGame(RushHourBoard board, String fileName) {
        try {
            boardParser.saveGameState(board, Path.of(fileName));
            out.println("Folyamatban lévő játékállás mentve: " + fileName);
        } catch (IOException e) {
            out.println("Játékmentési hiba: " + e.getMessage());
        }
    }

    private RushHourBoard handleLoadGame(RushHourBoard currentBoard, String fileName) {
        try {
            RushHourBoard loaded = boardParser.loadGameState(Path.of(fileName));
            out.println("Mentett játékállás visszatöltve: " + fileName);
            return loaded;
        } catch (IOException e) {
            out.println("Visszatöltési hiba: " + e.getMessage());
            return currentBoard;
        }
    }

    private void printHelp() {
        out.println();
        out.println("Elérhető parancsok:");
        out.println("  <JÁRMŰ> <IRÁNY> [LÉPÉS] - Jármű eltolása (pl. A R 2 vagy C FEL)");
        out.println("  LOAD <fájl.txt>         - Pálya betöltése szövegfájlból");
        out.println("  SAVE <fájl.txt>         - Aktuális állás kiírása szövegfájlba");
        out.println("  SAVEGAME <fájl.json|xml> - Folyamatban lévő játék mentése JSON/XML-be");
        out.println("  LOADGAME <fájl.json|xml> - Mentett játék folytatása JSON/XML-ből");
        out.println("  HIGHSCORE               - Győzelmi dicsőséglista megjelenítése");
        out.println("  HELP                    - Súgó megjelenítése");
        out.println("  EXIT                    - Kilépés");
        out.println();
    }
}
