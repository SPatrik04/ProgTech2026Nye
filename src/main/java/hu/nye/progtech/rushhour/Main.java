package hu.nye.progtech.rushhour;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**

 */
public final class Main {

    private Main() {
    }

    /**

     *
     * @param args
     */
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        String initialFile = (args != null && args.length > 0) ? args[0] : null;
        Game game = new Game();
        game.start(initialFile);
    }
}
