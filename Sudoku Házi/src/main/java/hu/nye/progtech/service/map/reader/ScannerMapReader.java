package hu.nye.progtech.service.map.reader;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import hu.nye.progtech.service.exceptions.MapReaderException;

public class ScannerMapReader implements MapReaderInterface {

    private static final int NUMBER_OF_ROWS = 9;
    private final Scanner scanner;

    public ScannerMapReader(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public List<String> readMap() throws MapReaderException {
        List<String> result = new ArrayList<>();
        try {
            while (scanner.hasNextLine() && result.size() < NUMBER_OF_ROWS) {
                result.add(scanner.nextLine());
            }
        } catch (Exception e) {
            throw new MapReaderException("Hiba történt a térkép beolvasása közben: " + e.getMessage());
        }
        return result;
    }
}