package hu.nye.progtech.sudoku;

/**
 * Az alkalmazás belépési pontja.
 */
public final class Main {

    private Main() {
    }

    /**
     * Elindítja a Sudoku alkalmazást a Game objektum start() metódusával.
     *
     * @param args parancssori argumentumok (opcionális első paraméter: kezdő szövegfájl)
     */
    public static void main(String[] args) {
        String initialFile = (args != null && args.length > 0) ? args[0] : null;
        Game game = new Game();
        game.start(initialFile);
    }
}
