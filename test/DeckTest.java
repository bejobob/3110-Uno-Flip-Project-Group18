import org.junit.Test;

import stuff.Card;
import stuff.Deck;

import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for deck creation, drawing, discarding, and reshuffling.
 * @author Noah Bruce 101352106
 * @version November 2nd 2026
 */
public class DeckTest {

    @Test
    public void newDeckContains108Cards() {
        Deck deck = new Deck();

        assertEquals(108, deck.getSize());
    }

    @Test
    public void drawingCardReducesDeckSize() {
        Deck deck = new Deck();

        deck.drawCard();

        assertEquals(107, deck.getSize());
    }

    @Test
    public void drawingAllCardsEmptiesDeck() {
        Deck deck = new Deck();

        for (int i = 0; i < 108; i++) {
            assertNotNull(deck.drawCard());
        }

        assertEquals(0, deck.getSize());
    }

    @Test
    public void deckContainsExpectedCardDistribution() {
        Deck deck = new Deck();
        Map<String, Integer> counts = new HashMap<String, Integer>();

        for (int i = 0; i < 108; i++) {
            Card card = deck.drawCard();
            String key = card.getNormalColour() + ":" + card.getNormalType() + ":" + card.getNumber();
            counts.put(key, counts.containsKey(key) ? counts.get(key) + 1 : 1);
        }

        for (Card.Colour colour : new Card.Colour[] {
                Card.Colour.RED, Card.Colour.GREEN,
                Card.Colour.BLUE, Card.Colour.YELLOW }) {

            assertEquals(Integer.valueOf(1),
                    counts.get(colour + ":" + Card.Type.NUMBER + ":0"));

            for (int number = 1; number <= 9; number++) {
                assertEquals(Integer.valueOf(2),
                        counts.get(colour + ":" + Card.Type.NUMBER + ":" + number));
            }

            assertEquals(Integer.valueOf(2), counts.get(colour + ":" + Card.Type.SKIP + ":-1"));
            assertEquals(Integer.valueOf(2), counts.get(colour + ":" + Card.Type.REVERSE + ":-1"));
            assertEquals(Integer.valueOf(2), counts.get(colour + ":" + Card.Type.DRAW_ONE + ":-1"));
        }

        assertEquals(Integer.valueOf(4),
                counts.get(Card.Colour.WILD + ":" + Card.Type.WILD + ":-1"));
        assertEquals(Integer.valueOf(4),
                counts.get(Card.Colour.WILD + ":" + Card.Type.WILD_DRAW_TWO + ":-1"));
    }

    @Test
    public void discardingNullDoesNotThrow() {
        Deck deck = new Deck();

        deck.discardCard(null);

        assertEquals(108, deck.getSize());
    }

    @Test
    public void reshuffleUsesDiscardedCardsAndKeepsTopCard() {
        Deck deck = new Deck();

        Card firstDiscard = deck.drawCard();
        Card secondDiscard = deck.drawCard();
        Card topDiscard = deck.drawCard();

        deck.discardCard(firstDiscard);
        deck.discardCard(secondDiscard);
        deck.discardCard(topDiscard);

        // Empty the remaining draw pile.
        while (deck.getSize() > 0) {
            deck.drawCard();
        }

        // The next draw should recycle the two older discards and retain
        // the most recently discarded card as the top of the discard pile.
        Card recycled = deck.drawCard();

        assertNotNull(recycled);
        assertNotSame(topDiscard, recycled);
        assertEquals(1, deck.getSize());
    }
}
