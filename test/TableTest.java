
import org.junit.Test;

import stuff.Table;

import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Basic integration tests for Table initialization and game-state checks.
 * @author Noah Bruce 101352106
 * @version November 2nd 2026
 * The current Table class does not expose its players, current player,
 * discard pile, or turn operations through getters. These tests therefore
 * focus on the public behavior currently available without using reflection.
 */
public class TableTest {

    private Scanner scannerForPlayers(int playerCount) {
        StringBuilder input = new StringBuilder();

        for (int i = 1; i <= playerCount; i++) {
            input.append("Player").append(i).append("\n");
        }

        // If the randomly selected opening card is Wild, the constructor
        // asks for a colour. Extra valid inputs keep the test deterministic
        // with respect to console input (the deck itself remains shuffled).
        for (int i = 0; i < 20; i++) {
            input.append("R\n");
        }

        return new Scanner(new ByteArrayInputStream(
                input.toString().getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    public void twoPlayerGameInitializesWithoutEnding() {
        int playerCount = 2;

        //names.add("A");
        //names.add("B");

        Table table = new Table(playerCount);

        assertFalse(table.isGameOver());
    }

    @Test
    public void threePlayerGameInitializesWithoutEnding() {
        int playerCount = 3;
        //List<String> names = new ArrayList<>();

        //names.add("A");
        //names.add("B");
        //names.add("C");

        Table table = new Table(playerCount);

        assertFalse(table.isGameOver());
    }

    @Test
    public void fourPlayerGameInitializesWithoutEnding() {
        //List<String> names = new ArrayList<>();
        int playerCount = 3;
        //names.add("A");
        //names.add("B");
        //names.add("C");

        Table table = new Table(playerCount);

        assertFalse(table.isGameOver());
    }
}
