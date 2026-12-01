package hu.nye.progtech.rushhour.parser;

import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Move;
import hu.nye.progtech.rushhour.parser.CommandParser.CommandType;
import hu.nye.progtech.rushhour.parser.CommandParser.ParsedCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandParserTest {

    private CommandParser parser;

    @BeforeEach
    void setUp() {
        parser = new CommandParser();
    }

    @Test
    void testMoveParsingWithExplicitAndDefaultSteps() {
        ParsedCommand cmd1 = parser.parse("A R 2");
        assertEquals(CommandType.MOVE, cmd1.getType());
        assertEquals(new Move('A', Direction.RIGHT, 2), cmd1.getMove().orElseThrow());

        ParsedCommand cmd2 = parser.parse("c fel");
        assertEquals(CommandType.MOVE, cmd2.getType());
        assertEquals(new Move('C', Direction.UP, 1), cmd2.getMove().orElseThrow());

        ParsedCommand cmd3 = parser.parse("B LEFT 3");
        assertEquals(CommandType.MOVE, cmd3.getType());
        assertEquals(new Move('B', Direction.LEFT, 3), cmd3.getMove().orElseThrow());
    }

    @Test
    void testFileAndSystemCommands() {
        assertEquals(CommandType.LOAD_TXT, parser.parse("LOAD board.txt").getType());
        assertEquals(CommandType.SAVE_TXT, parser.parse("SAVE board.txt").getType());
        assertEquals(CommandType.SAVE_GAME, parser.parse("SAVEGAME game.json").getType());
        assertEquals(CommandType.LOAD_GAME, parser.parse("LOADGAME game.xml").getType());
        assertEquals(CommandType.HIGHSCORE, parser.parse("HIGHSCORE").getType());
        assertEquals(CommandType.HELP, parser.parse("HELP").getType());
        assertEquals(CommandType.EXIT, parser.parse("EXIT").getType());
    }

    @Test
    void testUnknownCommands() {
        assertEquals(CommandType.UNKNOWN, parser.parse("").getType());
        assertEquals(CommandType.UNKNOWN, parser.parse("10 1 5").getType());
        assertEquals(CommandType.UNKNOWN, parser.parse("A R 0").getType());
        assertEquals(CommandType.UNKNOWN, parser.parse("LOAD").getType());
        assertTrue(parser.parse("FOOBAR").getMove().isEmpty());
    }
}
