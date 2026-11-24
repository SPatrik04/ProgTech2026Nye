package hu.nye.progtech.sudoku.parser;

import hu.nye.progtech.sudoku.modell.Move;
import hu.nye.progtech.sudoku.parser.CommandParser.CommandType;
import hu.nye.progtech.sudoku.parser.CommandParser.ParsedCommand;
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
    void testMoveParsingNumericAndLetterColumns() {
        ParsedCommand cmd1 = parser.parse("1 3 5");
        assertEquals(CommandType.MOVE, cmd1.getType());
        assertEquals(new Move(0, 2, 5), cmd1.getMove().orElseThrow());

        ParsedCommand cmd2 = parser.parse("9 i 0");
        assertEquals(CommandType.MOVE, cmd2.getType());
        assertEquals(new Move(8, 8, 0), cmd2.getMove().orElseThrow());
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
        assertEquals(CommandType.UNKNOWN, parser.parse("LOAD").getType());
        assertTrue(parser.parse("FOOBAR").getMove().isEmpty());
    }
}