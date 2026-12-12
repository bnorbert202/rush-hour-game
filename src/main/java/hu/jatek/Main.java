package hu.jatek;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Az alkalmazás belépési pontja.
 */
public class Main {

    /**
     * Elindítja a Rush Hour játékot UTF-8 konzolkimenettel.
     *
     * @param args parancssori argumentumok
     */
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Game game = new Game();
        game.start();
    }
}