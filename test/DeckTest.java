import org.junit.Test;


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
    public void newDeckContains116Cards() {
        Deck deck = new Deck();

        assertEquals(116, deck.getSize());
    }

    @Test
    public void drawingCardReducesDeckSize() {
        Deck deck = new Deck();

        deck.drawCard();

        assertEquals(115, deck.getSize());
    }

    @Test
    public void drawingAllCardsEmptiesDeck() {
        Deck deck = new Deck();

        for (int i = 0; i < 116; i++) {
            assertNotNull(deck.drawCard());
        }

        assertEquals(0, deck.getSize());
    }

    @Test
    public void deckContainsExpectedCardDistribution() {
        Deck deck = new Deck();
        Map<String, Integer> counts = new HashMap<String, Integer>();

        for (int i = 0; i < 116; i++) {
            Card card = deck.drawCard();
            String key = card.getColour() + ":" + card.getType() + ":" + card.getNumber();
            counts.put(key, counts.containsKey(key) ? counts.get(key) + 1 : 1);
        }

        for (Face.Colour colour : new Face.Colour[] {
                Face.Colour.RED, Face.Colour.GREEN,
                Face.Colour.BLUE, Face.Colour.YELLOW }) {

            assertEquals(Integer.valueOf(1),
                    counts.get(colour + ":" + Face.Type.NUMBER + ":0"));

            for (int number = 1; number <= 9; number++) {
                assertEquals(Integer.valueOf(2),
                        counts.get(colour + ":" + Face.Type.NUMBER + ":" + number));
            }

            assertEquals(Integer.valueOf(2), counts.get(colour + ":" + Face.Type.SKIP + ":-1"));
            assertEquals(Integer.valueOf(2), counts.get(colour + ":" + Face.Type.REVERSE + ":-1"));
            assertEquals(Integer.valueOf(2), counts.get(colour + ":" + Face.Type.DRAW_ONE + ":-1"));
            assertEquals(Integer.valueOf(2), counts.get(colour + ":" + Face.Type.FLIP + ":-1"));
        }

        assertEquals(Integer.valueOf(4),
                counts.get(Face.Colour.WILD + ":" + Face.Type.WILD + ":-1"));
        assertEquals(Integer.valueOf(4),
                counts.get(Face.Colour.WILD + ":" + Face.Type.WILD_DRAW_TWO + ":-1"));
    }

    @Test
    public void discardingNullDoesNotThrow() {
        Deck deck = new Deck();

        deck.discardCard(null);

        assertEquals(116, deck.getSize());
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
