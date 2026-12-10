import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

import static org.junit.Assert.*;

import java.io.*;
import java.nio.file.Files;

public class GameStateTest {

    // Verify that the previous game state can be restored after a move
    @Test
    public void testUndoStateRestored() {
        Table table = new Table(2,0);
        String originalState = GameTextConverter.gameToText(table);

        table.drawForTurn();

        assertNotEquals(originalState, GameTextConverter.gameToText(table));

        table = GameTextConverter.textToGame(originalState);
        assertEquals(originalState, GameTextConverter.gameToText(table));
    }

    // Verify that an undone move can be restored
    @Test
    public void testRedoStateRestored() {
        Table table = new Table(2,0);
        String originalState = GameTextConverter.gameToText(table);

        table.drawForTurn();
        String updatedState = GameTextConverter.gameToText(table);

        // Undo the move
        table = GameTextConverter.textToGame(originalState);
        assertEquals(originalState, GameTextConverter.gameToText(table));

        // Redo the move
        table = GameTextConverter.textToGame(updatedState);
        assertEquals(updatedState, GameTextConverter.gameToText(table));
    }

    // Verify that multiple moves can be undone and redone
    @Test
    public void testMultilevelUndoRedo() {
        Table table = new Table(2,0);
        String state1 =  GameTextConverter.gameToText(table);

        table.drawForTurn();
        String state2 =  GameTextConverter.gameToText(table);

        table.drawForTurn();
        String state3 =  GameTextConverter.gameToText(table);

        // Undo twice
        table = GameTextConverter.textToGame(state2);
        assertEquals(state2, GameTextConverter.gameToText(table));

        table = GameTextConverter.textToGame(state1);
        assertEquals(state1, GameTextConverter.gameToText(table));

        // Redo twice
        table =  GameTextConverter.textToGame(state2);
        assertEquals(state2, GameTextConverter.gameToText(table));

        table = GameTextConverter.textToGame(state3);
        assertEquals(state3, GameTextConverter.gameToText(table));
    }

    // Verify that modifying a restored game preserves the original state
    @Test
    public void testPreservingOriginalState() {
        Table table = new Table(2,0);
        String originalState = GameTextConverter.gameToText(table);

        Table restored = GameTextConverter.textToGame(originalState);
        restored.drawForTurn();

        assertNotEquals(originalState, GameTextConverter.gameToText(restored));
        assertEquals(originalState, GameTextConverter.gameToText(table));
    }

    // Verify that a game can be saved to a file
    @Test
    public void testSaveGame() throws IOException {
        Table table = new Table(2,0);
        File file = File.createTempFile("unoSave",".uno");

        try {
            // Serialize the game and write it to a temporary file
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
                out.writeObject(table);
            }
            // Verify the data was written to a file
            assertTrue(file.length() > 0);
        }
        finally {
            // Remove the temporary file
            Files.deleteIfExists(file.toPath());
        }
    }

    // Verify that loading a saved game restores its state
    @Test
    public void testLoadingGame() throws IOException, ClassNotFoundException {
        Table table =  new Table(2,0);
        table.drawForTurn();

        String originalState = GameTextConverter.gameToText(table);
        File file = File.createTempFile("unoSave",".uno");

        // Save the current game state
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(table);
        }

        // Deserialize the saved game and verify its state
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Table loaded = (Table) in.readObject();
            assertEquals(originalState, GameTextConverter.gameToText(loaded));
        }
        finally {
            Files.deleteIfExists(file.toPath());
        }
    }

    // Verify that the next round starts and preserves player scores
    @Test
    public void testNextRound() {
        Table table = new Table(2,0);
        Player player = table.getPlayers().get(0);

        player.clearHand();
        player.addPoint(100);

        assertTrue(table.isRoundOver());

        table.startNextRound();

        // Verify a new round has started and scores are preserved
        assertFalse(table.isRoundOver());
        assertEquals(100, player.getPoints());
    }

    // Verify that a new game starts with reset scores
    @Test
    public void testNewGameScores() {
        Table table = new Table(2,0);
        table.getPlayers().get(0).addPoint(500);

        assertTrue(table.isGameOver());

        // Start a new game
        table = new Table(2,0);

        assertFalse(table.isGameOver());
        assertFalse(table.isRoundOver());

        // Verify that all players scores are reset.
        for (Player player : table.getPlayers()) {
            assertEquals(0, player.getPoints());
        }
    }

}
