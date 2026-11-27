package hu.nye.progtech.sudoku.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import hu.nye.progtech.sudoku.modell.Cell;
import hu.nye.progtech.sudoku.modell.SudokuBoard;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sudoku pályák és játékállások fájlkezelését végző parser osztály (TXT, JSON, XML).
 */
public class BoardParser {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardParser.class);

    private final ObjectMapper jsonMapper;
    private final XmlMapper xmlMapper;

    /**
     * Létrehoz egy új BoardParser példányt konfigurált JSON és XML feldolgozókkal.
     */
    public BoardParser() {
        this.jsonMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
        this.xmlMapper = (XmlMapper) new XmlMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Létrehoz egy teljesen üres 9x9-es Sudoku táblát (ha nincs megadva bemeneti fájl).
     *
     * @return üres SudokuBoard
     */
    public SudokuBoard createEmptyBoard() {
        List<Cell> cells = new ArrayList<>(SudokuBoard.SIZE * SudokuBoard.SIZE);
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                cells.add(new Cell(r, c, 0, false));
            }
        }
        LOGGER.info("Üres 9x9-es Sudoku tábla létrehozva.");
        return new SudokuBoard(cells);
    }

    /**
     * Betölt egy Sudoku pályát szövegfájlból (9 sor, soronként 9 számjegy; 0 vagy '.' az üres mező).
     *
     * @param filePath a szövegfájl elérési útja
     * @return a beolvasott és validált SudokuBoard
     * @throws IOException ha a fájl nem olvasható vagy hibás formátumú
     */
    public SudokuBoard loadFromTextFile(Path filePath) throws IOException {
        if (filePath == null || !Files.exists(filePath)) {
            throw new IOException("A megadott pályafájl nem található: " + filePath);
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        SudokuBoard board = parseTextLines(lines);
        validateBoardConsistency(board);
        LOGGER.info("Sudoku pálya sikeresen betöltve szövegfájlból: {}", filePath);
        return board;
    }

    /**
     * Szöveges sorokból értelmezi a 9x9-es Sudoku táblát.
     *
     * @param rawLines a fájl nyers sorai
     * @return a felépített SudokuBoard
     * @throws IOException ha a sorok vagy számjegyek száma nem megfelelő
     */
    public SudokuBoard parseTextLines(List<String> rawLines) throws IOException {
        List<String> lines = rawLines.stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .collect(Collectors.toList());

        if (lines.size() != SudokuBoard.SIZE) {
            throw new IOException("A szövegfájlnak pontosan 9 nem üres sort kell tartalmaznia.");
        }

        List<Cell> cells = new ArrayList<>(SudokuBoard.SIZE * SudokuBoard.SIZE);
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            String compact = lines.get(r).replaceAll("\\s+", "");
            if (compact.length() != SudokuBoard.SIZE) {
                throw new IOException("A(z) " + (r + 1) + ". sorban pontosan 9 elemnek kell lennie.");
            }
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                char ch = compact.charAt(c);
                int val;
                if (ch == '.' || ch == '0') {
                    val = 0;
                } else if (ch >= '1' && ch <= '9') {
                    val = ch - '0';
                } else {
                    throw new IOException("Érvénytelen karakter a táblában: '" + ch + "'");
                }
                cells.add(new Cell(r, c, val, val != 0));
            }
        }
        return new SudokuBoard(cells);
    }

    /**
     * Kiírja az aktuális táblaállást egy szövegfájlba.
     *
     * @param board a mentendő Sudoku tábla
     * @param targetPath a célfájl elérési útja
     * @throws IOException ha a fájl írása sikertelen
     */
    public void saveToTextFile(SudokuBoard board, Path targetPath) throws IOException {
        List<String> lines = new ArrayList<>(SudokuBoard.SIZE);
        for (int r = 0; r < SudokuBoard.SIZE; r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < SudokuBoard.SIZE; c++) {
                sb.append(board.getCell(r, c).getValue());
                if (c < SudokuBoard.SIZE - 1) {
                    sb.append(' ');
                }
            }
            lines.add(sb.toString());
        }
        Files.write(targetPath, lines, StandardCharsets.UTF_8);
        LOGGER.info("Aktuális játékállás kiírva szövegfájlba: {}", targetPath);
    }

    /**
     * Elmenti a folyamatban lévő játékállást JSON vagy XML fájlba (opcionális funkció).
     *
     * @param board a mentendő Sudoku tábla
     * @param targetPath a célfájl (.json vagy .xml)
     * @throws IOException ha a mentés sikertelen vagy nem támogatott a kiterjesztés
     */
    public void saveGameState(SudokuBoard board, Path targetPath) throws IOException {
        String name = targetPath.getFileName().toString().toLowerCase();
        if (name.endsWith(".xml")) {
            xmlMapper.writeValue(targetPath.toFile(), board);
            LOGGER.info("Játékállás mentve XML formátumban: {}", targetPath);
        } else if (name.endsWith(".json")) {
            jsonMapper.writeValue(targetPath.toFile(), board);
            LOGGER.info("Játékállás mentve JSON formátumban: {}", targetPath);
        } else {
            throw new IOException("A játékmentéshez .json vagy .xml kiterjesztés szükséges.");
        }
    }

    /**
     * Visszatölt egy korábban elmentett játékállást JSON vagy XML fájlból.
     *
     * @param sourcePath a mentett fájl elérési útja (.json vagy .xml)
     * @return a visszatöltött SudokuBoard
     * @throws IOException ha a fájl nem olvasható vagy hibás
     */
    public SudokuBoard loadGameState(Path sourcePath) throws IOException {
        if (sourcePath == null || !Files.exists(sourcePath)) {
            throw new IOException("A mentett játékfájl nem található: " + sourcePath);
        }
        String name = sourcePath.getFileName().toString().toLowerCase();
        SudokuBoard loaded;
        if (name.endsWith(".xml")) {
            loaded = xmlMapper.readValue(sourcePath.toFile(), SudokuBoard.class);
        } else if (name.endsWith(".json")) {
            loaded = jsonMapper.readValue(sourcePath.toFile(), SudokuBoard.class);
        } else {
            throw new IOException("A visszatöltéshez .json vagy .xml kiterjesztés szükséges.");
        }
        validateBoardConsistency(loaded);
        LOGGER.info("Játékállás visszatöltve fájlból: {}", sourcePath);
        return loaded;
    }

    /**
     * Ellenőrzi, hogy a betöltött táblán nincsenek-e ütköző számjegyek sorban, oszlopban vagy 3x3-as blokkban.
     *
     * @param board az ellenőrizendő tábla
     * @throws IOException ha a tábla szabálytalan kezdőállást tartalmaz
     */
    public void validateBoardConsistency(SudokuBoard board) throws IOException {
        for (int i = 0; i < SudokuBoard.SIZE; i++) {
            Set<Integer> rowSeen = new HashSet<>();
            Set<Integer> colSeen = new HashSet<>();
            for (int j = 0; j < SudokuBoard.SIZE; j++) {
                int rVal = board.getCell(i, j).getValue();
                if (rVal != 0 && !rowSeen.add(rVal)) {
                    throw new IOException("Ütköző szám (" + rVal + ") a(z) " + (i + 1) + ". sorban.");
                }
                int cVal = board.getCell(j, i).getValue();
                if (cVal != 0 && !colSeen.add(cVal)) {
                    throw new IOException("Ütköző szám (" + cVal + ") a(z) " + (i + 1) + ". oszlopban.");
                }
            }
        }
        for (int boxRow = 0; boxRow < 3; boxRow++) {
            for (int boxCol = 0; boxCol < 3; boxCol++) {
                Set<Integer> boxSeen = new HashSet<>();
                for (int r = boxRow * 3; r < boxRow * 3 + 3; r++) {
                    for (int c = boxCol * 3; c < boxCol * 3 + 3; c++) {
                        int val = board.getCell(r, c).getValue();
                        if (val != 0 && !boxSeen.add(val)) {
                            throw new IOException("Ütköző szám (" + val + ") egy 3x3-as blokkban.");
                        }
                    }
                }
            }
        }
    }
}
