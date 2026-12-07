import org.junit.Test;
import static org.junit.Assert.*;

/** Basic integration tests for Table initialization.
 * @author Noah Bruce 101352106
 */
public class TableTest {
    private void checkInitialization(int playerCount) {
        Table table = new Table(playerCount, 0);
        assertFalse(table.isGameOver());
        assertFalse(table.isRoundOver());
        assertEquals(playerCount, table.getPlayers().size());
        assertNotNull(table.getTopCard());
        assertTrue(table.getPlayers().contains(table.getCurrentPlayer()));
        for (Player player : table.getPlayers()) {
            assertTrue(player.getHand().size() >= 7);
        }
    }
    @Test public void twoPlayerGameInitializesWithoutEnding() { checkInitialization(2); }
    @Test public void threePlayerGameInitializesWithoutEnding() { checkInitialization(3); }
    @Test public void fourPlayerGameInitializesWithoutEnding() { checkInitialization(4); }
}
