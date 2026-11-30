import org.junit.Test;

import stuff.Card;
import stuff.Player;

import static org.junit.Assert.*;

/**
 * Unit tests for player hand management.
 * @author Noah Bruce 101352106
 * @version November 2nd 2026
 */
public class PlayerTest {

    @Test
    public void constructorStoresNameAndTurnOrder() {
        Player player = new Player("Alex", 2);

        assertEquals("Alex", player.getName());
        assertEquals(2, player.getTurn());
    }

    @Test
    public void newPlayerHasAnEmptyHand() {
        Player player = new Player("Alex", 0);

        assertTrue(player.getHand().isEmpty());
    }

    @Test
    public void addingCardIncreasesHandSize() {
        Player player = new Player("Alex", 0);
        Card card = new Card(Card.Colour.RED, Card.Type.NUMBER, 5);

        player.addCardToHand(card);

        assertEquals(1, player.getHand().size());
        assertSame(card, player.getHand().get(0));
    }

    @Test
    public void playerCanHoldMultipleCards() {
        Player player = new Player("Alex", 0);

        player.addCardToHand(new Card(Card.Colour.RED, Card.Type.NUMBER, 1));
        player.addCardToHand(new Card(Card.Colour.BLUE, Card.Type.SKIP, -1));
        player.addCardToHand(new Card(Card.Colour.WILD, Card.Type.WILD, -1));

        assertEquals(3, player.getHand().size());
    }

    @Test
    public void playingCardRemovesAndReturnsCorrectCard() {
        Player player = new Player("Alex", 0);
        Card first = new Card(Card.Colour.RED, Card.Type.NUMBER, 1);
        Card second = new Card(Card.Colour.BLUE, Card.Type.NUMBER, 2);
        player.addCardToHand(first);
        player.addCardToHand(second);

        Card played = player.playCard(1);

        assertSame(second, played);
        assertEquals(1, player.getHand().size());
        assertSame(first, player.getHand().get(0));
    }

    @Test
    public void playingFirstCardRemovesFirstCard() {
        Player player = new Player("Alex", 0);
        Card first = new Card(Card.Colour.RED, Card.Type.NUMBER, 1);
        Card second = new Card(Card.Colour.BLUE, Card.Type.NUMBER, 2);
        player.addCardToHand(first);
        player.addCardToHand(second);

        assertSame(first, player.playCard(0));
        assertSame(second, player.getHand().get(0));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void playingCardWithNegativeIndexThrowsException() {
        Player player = new Player("Alex", 0);

        player.playCard(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void playingCardPastEndOfHandThrowsException() {
        Player player = new Player("Alex", 0);
        player.addCardToHand(new Card(Card.Colour.RED, Card.Type.NUMBER, 1));

        player.playCard(1);
    }
}
