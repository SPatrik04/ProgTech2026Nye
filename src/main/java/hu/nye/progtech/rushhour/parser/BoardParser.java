package hu.nye.progtech.rushhour.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Exit;
import hu.nye.progtech.rushhour.modell.Orientation;
import hu.nye.progtech.rushhour.modell.RushHourBoard;
import hu.nye.progtech.rushhour.modell.Vehicle;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * Rush Hour NxM pályák és játékállások fájlkezelését végző parser osztály (TXT, JSON, XML).
 */
public class BoardParser {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardParser.class);
    private static final int DEFAULT_ROWS = 6;
    private static final int DEFAULT_COLS = 12;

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
     * Létrehoz egy alapértelmezett 6x12-es Rush Hour táblát a default_board.txt fájlból,
     * vagy hiba esetén a beépített tartalék pályából.
     *
     * @return alapértelmezett RushHourBoard
     */
    public RushHourBoard createDefaultBoard() {
        try (InputStream is = BoardParser.class.getResourceAsStream("/default_board.txt")) {
            if (is != null) {
                RushHourBoard board = loadFromInputStream(is);
                LOGGER.info("Alapertelmezett palya betoltve a default_board.txt eroforrasbol.");
                return board;
            }
            LOGGER.warn("A default_board.txt nem talalhato, tartalek palya hasznalata.");
        } catch (IOException e) {
            LOGGER.warn("Hiba a default_board.txt olvasasakor, tartalek palya hasznalata.", e);
        }
        return createFallbackBoard();
    }

    /**
     * Beolvas és validál egy Rush Hour pályát egy bemeneti adatfolyamból.
     *
     * @param inputStream a pályát tartalmazó adatfolyam
     * @return a beolvasott és validált RushHourBoard
     * @throws IOException ha az adatfolyam null, üres vagy hibás formátumú
     */
    public RushHourBoard loadFromInputStream(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            throw new IOException("A bemeneti adatfolyam null.");
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            List<String> lines = reader.lines().collect(Collectors.toList());
            RushHourBoard board = parseTextLines(lines);
            validateBoardConsistency(board);
            return board;
        }
    }

    private RushHourBoard createFallbackBoard() {
        List<Exit> exits = List.of(
                new Exit('A', 2, 11, Direction.RIGHT),
                new Exit('B', 3, 0, Direction.LEFT)
        );
        List<Vehicle> vehicles = List.of(
                new Vehicle('A', 2, 1, 2, Orientation.HORIZONTAL),
                new Vehicle('B', 3, 9, 2, Orientation.HORIZONTAL),
                new Vehicle('C', 1, 3, 3, Orientation.VERTICAL),
                new Vehicle('D', 0, 6, 3, Orientation.VERTICAL),
                new Vehicle('E', 3, 6, 3, Orientation.VERTICAL),
                new Vehicle('F', 0, 8, 2, Orientation.HORIZONTAL),
                new Vehicle('G', 4, 1, 2, Orientation.HORIZONTAL),
                new Vehicle('H', 1, 10, 2, Orientation.VERTICAL)
        );
        LOGGER.info("Tartalek 6x12-es Rush Hour tabla letrehozva.");
        return new RushHourBoard(DEFAULT_ROWS, DEFAULT_COLS, vehicles, exits);
    }

    /**
     * Betölt egy Rush Hour pályát szövegfájlból.
     *
     * @param filePath a szövegfájl elérési útja
     * @return a beolvasott és validált RushHourBoard
     * @throws IOException ha a fájl nem olvasható vagy hibás formátumú
     */
    public RushHourBoard loadFromTextFile(Path filePath) throws IOException {
        if (filePath == null || !Files.exists(filePath)) {
            throw new IOException("A megadott palyafajl nem talalhato: " + filePath);
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        RushHourBoard board = parseTextLines(lines);
        validateBoardConsistency(board);
        LOGGER.info("Rush Hour palya sikeresen betoltve szovegfajlbol: {}", filePath);
        return board;
    }

    /**
     * Szöveges sorokból értelmezi az NxM-es Rush Hour táblát.
     * Formátum: első sor "N M", majd "EXIT <ID> <sor> <oszlop> <irany>" és
     * "VEHICLE <ID> <sor> <oszlop> <hossz> <H|V>" sorok.
     *
     * @param rawLines a fájl nyers sorai
     * @return a felépített RushHourBoard
     * @throws IOException ha a sorok formátuma nem megfelelő
     */
    public RushHourBoard parseTextLines(List<String> rawLines) throws IOException {
        List<String> lines = rawLines.stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .collect(Collectors.toList());

        if (lines.isEmpty()) {
            throw new IOException("A palyafajl ures.");
        }

        String[] sizeParts = lines.get(0).split("\\s+");
        if (sizeParts.length != 2) {
            throw new IOException("Az elso sornak '<sorok> <oszlopok>' formatumunak kell lennie.");
        }

        int rows;
        int cols;
        try {
            rows = Integer.parseInt(sizeParts[0]);
            cols = Integer.parseInt(sizeParts[1]);
        } catch (NumberFormatException e) {
            throw new IOException("Ervenytelen tablaméret: " + lines.get(0), e);
        }

        List<Exit> exits = new ArrayList<>();
        List<Vehicle> vehicles = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            String[] parts = line.split("\\s+");
            String keyword = parts[0].toUpperCase(Locale.ROOT);
            try {
                if ("EXIT".equals(keyword) && parts.length == 5) {
                    char id = Character.toUpperCase(parts[1].charAt(0));
                    int r = Integer.parseInt(parts[2]) - 1;
                    int c = parseColumnIndex(parts[3]);
                    Direction dir = Direction.valueOf(parts[4].toUpperCase(Locale.ROOT));
                    exits.add(new Exit(id, r, c, dir));
                } else if ("VEHICLE".equals(keyword) && parts.length == 6) {
                    char id = Character.toUpperCase(parts[1].charAt(0));
                    int r = Integer.parseInt(parts[2]) - 1;
                    int c = parseColumnIndex(parts[3]);
                    int length = Integer.parseInt(parts[4]);
                    Orientation orientation = parseOrientation(parts[5]);
                    vehicles.add(new Vehicle(id, r, c, length, orientation));
                } else {
                    throw new IOException("Ismeretlen vagy hibas definicios sor: " + line);
                }
            } catch (IllegalArgumentException e) {
                throw new IOException("Hibas ertek a sorban: " + line, e);
            }
        }

        return new RushHourBoard(rows, cols, vehicles, exits);
    }

    /**
     * Kiírja az aktuális táblaállást egy szövegfájlba.
     *
     * @param board      a mentendő RushHourBoard
     * @param targetPath a célfájl elérési útja
     * @throws IOException ha a fájl írása sikertelen
     */
    public void saveToTextFile(RushHourBoard board, Path targetPath) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(board.getRows() + " " + board.getCols());
        for (Exit exit : board.getExits()) {
            lines.add("EXIT " + exit.getVehicleId() + " "
                    + (exit.getRow() + 1) + " "
                    + (char) ('a' + exit.getCol()) + " "
                    + exit.getExitDirection().name());
        }
        for (Vehicle v : board.getVehicles()) {
            lines.add("VEHICLE " + v.getId() + " "
                    + (v.getRow() + 1) + " "
                    + (char) ('a' + v.getCol()) + " "
                    + v.getLength() + " "
                    + (v.getOrientation() == Orientation.HORIZONTAL ? "H" : "V"));
        }
        Files.write(targetPath, lines, StandardCharsets.UTF_8);
        LOGGER.info("Aktualis jatekallas kiirva szovegfajlba: {}", targetPath);
    }

    /**
     * Elmenti a folyamatban lévő játékállást JSON vagy XML fájlba (opcionális funkció).
     *
     * @param board      a mentendő RushHourBoard
     * @param targetPath a célfájl (.json vagy .xml)
     * @throws IOException ha a mentés sikertelen vagy nem támogatott a kiterjesztés
     */
    public void saveGameState(RushHourBoard board, Path targetPath) throws IOException {
        String name = targetPath.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".xml")) {
            xmlMapper.writeValue(targetPath.toFile(), board);
            LOGGER.info("Jatekallas mentve XML formatumban: {}", targetPath);
        } else if (name.endsWith(".json")) {
            jsonMapper.writeValue(targetPath.toFile(), board);
            LOGGER.info("Jatekallas mentve JSON formatumban: {}", targetPath);
        } else {
            throw new IOException("A jatekmenteshez .json vagy .xml kiterjesztes szukseges.");
        }
    }

    /**
     * Visszatölt egy korábban elmentett játékállást JSON vagy XML fájlból.
     *
     * @param sourcePath a mentett fájl elérési útja (.json vagy .xml)
     * @return a visszatöltött RushHourBoard
     * @throws IOException ha a fájl nem olvasható vagy hibás
     */
    public RushHourBoard loadGameState(Path sourcePath) throws IOException {
        if (sourcePath == null || !Files.exists(sourcePath)) {
            throw new IOException("A mentett jatekfajl nem talalhato: " + sourcePath);
        }
        String name = sourcePath.getFileName().toString().toLowerCase(Locale.ROOT);
        RushHourBoard loaded;
        if (name.endsWith(".xml")) {
            loaded = xmlMapper.readValue(sourcePath.toFile(), RushHourBoard.class);
        } else if (name.endsWith(".json")) {
            loaded = jsonMapper.readValue(sourcePath.toFile(), RushHourBoard.class);
        } else {
            throw new IOException("A visszatoltéshez .json vagy .xml kiterjesztes szukseges.");
        }
        validateBoardConsistency(loaded);
        LOGGER.info("Jatekallas visszatoltve fajlbol: {}", sourcePath);
        return loaded;
    }

    /**
     * Ellenőrzi, hogy a betöltött táblán nincsenek-e átfedő vagy pályán kívüli járművek,
     * illetve megvan-e az A és B céljármű és kijáratuk.
     *
     * @param board az ellenőrizendő tábla
     * @throws IOException ha a tábla szabálytalan kezdőállást tartalmaz
     */
    public void validateBoardConsistency(RushHourBoard board) throws IOException {
        if (board.findVehicle('A').isEmpty() || board.findVehicle('B').isEmpty()) {
            throw new IOException("A tablan szerepelnie kell az 'A' es a 'B' celjarmunek is.");
        }
        if (board.findExitFor('A').isEmpty() || board.findExitFor('B').isEmpty()) {
            throw new IOException("Mindket celjarmuhoz ('A' es 'B') tartoznia kell kijaratnak.");
        }

        Set<Character> seenIds = new HashSet<>();
        Set<String> occupiedCells = new HashSet<>();
        for (Vehicle v : board.getVehicles()) {
            if (!seenIds.add(v.getId())) {
                throw new IOException("Duplikalt jarmuazonosito: " + v.getId());
            }
            for (int i = 0; i < v.getLength(); i++) {
                int r = v.getOrientation() == Orientation.VERTICAL ? v.getRow() + i : v.getRow();
                int c = v.getOrientation() == Orientation.HORIZONTAL ? v.getCol() + i : v.getCol();
                if (r < 0 || r >= board.getRows() || c < 0 || c >= board.getCols()) {
                    throw new IOException("A(z) " + v.getId() + " jarmu kilog a tablarol.");
                }
                if (!occupiedCells.add(r + ":" + c)) {
                    throw new IOException("Utkozo jarmuvek a(z) (" + (r + 1) + "," + (c + 1) + ") mezon.");
                }
            }
        }
    }

    private int parseColumnIndex(String token) {
        if (token.length() == 1 && Character.isLetter(token.charAt(0))) {
            return Character.toLowerCase(token.charAt(0)) - 'a';
        }
        return Integer.parseInt(token) - 1;
    }

    private Orientation parseOrientation(String token) {
        String upper = token.toUpperCase(Locale.ROOT);
        if ("H".equals(upper) || "HORIZONTAL".equals(upper)) {
            return Orientation.HORIZONTAL;
        }
        if ("V".equals(upper) || "VERTICAL".equals(upper)) {
            return Orientation.VERTICAL;
        }
        throw new IllegalArgumentException("Ismeretlen orientacio: " + token);
    }
}
