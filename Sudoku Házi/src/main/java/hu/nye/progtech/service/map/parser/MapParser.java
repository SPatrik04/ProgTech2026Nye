package hu.nye.progtech.service.map.parser;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import hu.nye.progtech.model.MapVO;
import hu.nye.progtech.service.exceptions.MapParserException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapParserTest {

    private MapParser mapParser;

    @BeforeEach
    void setUp() {
        mapParser = new MapParser(2, 2);
    }

    @Test
    void parseMapShouldReturnValidMapVOWhenInputIsValid() {
        List<String> rawMap = List.of(
                "1 0",
                "0 2"
        );

        MapVO result = mapParser.parseMap(rawMap);

        assertNotNull(result);
        assertEquals(2, result.getNumberOfRows());
        assertEquals(2, result.getNumberOfColumns());

        int[][] expectedMap = {
                {1, 0},
                {0, 2}
        };
        assertArrayEquals(expectedMap, result.getMap());

        boolean[][] expectedFixed = {
                {true, false},
                {false, true}
        };
        assertArrayEquals(expectedFixed, result.getFixed());
    }

    @Test
    void parseMapShouldThrowExceptionWhenRowCountIsInvalid() {
        List<String> rawMap = List.of(
                "1 0"
        );

        assertThrows(MapParserException.class, () -> mapParser.parseMap(rawMap));
    }

    @Test
    void parseMapShouldThrowExceptionWhenColumnCountIsInvalid() {
        List<String> rawMap = List.of(
                "1 0",
                "0"
        );

        assertThrows(MapParserException.class, () -> mapParser.parseMap(rawMap));
    }
}