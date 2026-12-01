package hu.nye.progtech.rushhour.parser;

import hu.nye.progtech.rushhour.modell.Direction;
import hu.nye.progtech.rushhour.modell.Move;
import java.util.Locale;
import java.util.Optional;

/**
 * Parses raw console input lines into structured user commands for Rush Hour NxM.
 */
public class CommandParser {

    private static final int MIN_MOVE_PARTS = 2;
    private static final int MAX_MOVE_PARTS = 3;
    private static final int FILE_COMMAND_PARTS = 2;
    private static final int DEFAULT_STEPS = 1;

    /**
     * Supported console command types.
     */
    public enum CommandType {
        MOVE,
        LOAD_TXT,
        SAVE_TXT,
        SAVE_GAME,
        LOAD_GAME,
        HIGHSCORE,
        HELP,
        EXIT,
        UNKNOWN
    }

    /**
     * Immutable representation of a parsed user command.
     */
    public static final class ParsedCommand {

        private final CommandType type;
        private final Move move;
        private final String argument;

        private ParsedCommand(final CommandType type, final Move move, final String argument) {
            this.type = type;
            this.move = move;
            this.argument = argument;
        }

        /**
         * Creates an unknown command result.
         *
         * @return parsed command with {@link CommandType#UNKNOWN}
         */
        public static ParsedCommand unknown() {
            return new ParsedCommand(CommandType.UNKNOWN, null, null);
        }

        public CommandType getType() {
            return type;
        }

        public Optional<Move> getMove() {
            return Optional.ofNullable(move);
        }

        public Optional<String> getArgument() {
            return Optional.ofNullable(argument);
        }
    }

    /**
     * Parses a single line of user input.
     *
     * @param input raw line from standard input
     * @return parsed command representation
     */
    public ParsedCommand parse(final String input) {
        if (input == null || input.trim().isEmpty()) {
            return ParsedCommand.unknown();
        }

        final String[] parts = input.trim().split("\\s+");
        final String keyword = parts[0].toUpperCase(Locale.ROOT);

        return switch (keyword) {
            case "LOAD" -> parseFileCommand(CommandType.LOAD_TXT, parts);
            case "SAVE" -> parseFileCommand(CommandType.SAVE_TXT, parts);
            case "SAVEGAME" -> parseFileCommand(CommandType.SAVE_GAME, parts);
            case "LOADGAME" -> parseFileCommand(CommandType.LOAD_GAME, parts);
            case "HIGHSCORE" -> parts.length == 1
                    ? new ParsedCommand(CommandType.HIGHSCORE, null, null)
                    : ParsedCommand.unknown();
            case "HELP" -> parts.length == 1
                    ? new ParsedCommand(CommandType.HELP, null, null)
                    : ParsedCommand.unknown();
            case "EXIT" -> parts.length == 1
                    ? new ParsedCommand(CommandType.EXIT, null, null)
                    : ParsedCommand.unknown();
            default -> parts.length >= MIN_MOVE_PARTS && parts.length <= MAX_MOVE_PARTS
                    ? parseMoveCommand(parts)
                    : ParsedCommand.unknown();
        };
    }

    private ParsedCommand parseFileCommand(final CommandType type, final String[] parts) {
        if (parts.length != FILE_COMMAND_PARTS) {
            return ParsedCommand.unknown();
        }
        return new ParsedCommand(type, null, parts[1]);
    }

    private ParsedCommand parseMoveCommand(final String[] parts) {
        if (parts[0].length() != 1 || !Character.isLetter(parts[0].charAt(0))) {
            return ParsedCommand.unknown();
        }
        final char vehicleId = Character.toUpperCase(parts[0].charAt(0));
        final Optional<Direction> directionOpt = parseDirection(parts[1]);
        if (directionOpt.isEmpty()) {
            return ParsedCommand.unknown();
        }
        try {
            final int steps = parts.length == MAX_MOVE_PARTS
                    ? Integer.parseInt(parts[2])
                    : DEFAULT_STEPS;
            if (steps <= 0) {
                return ParsedCommand.unknown();
            }
            return new ParsedCommand(
                    CommandType.MOVE,
                    new Move(vehicleId, directionOpt.get(), steps),
                    null);
        } catch (final NumberFormatException e) {
            return ParsedCommand.unknown();
        }
    }

    private Optional<Direction> parseDirection(final String dirToken) {
        return switch (dirToken.toUpperCase(Locale.ROOT)) {
            case "U", "UP", "FEL" -> Optional.of(Direction.UP);
            case "D", "DOWN", "LE" -> Optional.of(Direction.DOWN);
            case "L", "LEFT", "BAL", "BALRA" -> Optional.of(Direction.LEFT);
            case "R", "RIGHT", "JOBB", "JOBBRA" -> Optional.of(Direction.RIGHT);
            default -> Optional.empty();
        };
    }
}
