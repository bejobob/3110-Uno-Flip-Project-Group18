import org.junit.Test;

import Card;

import static org.junit.Assert.*;

/**
 * Unit tests for Card.
 * @author Noah Bruce 101352106
 * @version November 2nd 2026
 * These tests cover card properties, equality, display text, and basic
 * colour/value/action-card matching. Wild Draw Four hand restrictions
 * belong in Table/game logic, not in Card.
 */
public class CardTest {

    @Test
    public void numberCardStoresItsProperties() {
        Card card = new Card(Card.Colour.RED, Card.Type.NUMBER, 7);

        assertEquals(Card.Colour.RED, card.getNormalColour());
        assertEquals(Card.Type.NUMBER, card.getNormalType());
        assertEquals(7, card.getNumber());
    }

    @Test
    public void actionCardDoesNotHaveANumber() {
        Card card = new Card(Card.Colour.BLUE, Card.Type.SKIP, -1);

        assertEquals(Card.Colour.BLUE, card.getNormalColour());
        assertEquals(Card.Type.SKIP, card.getNormalType());
        assertEquals(-1, card.getNumber());
    }

    @Test
    public void numberCardHasExpectedText() {
        Card card = new Card(Card.Colour.GREEN, Card.Type.NUMBER, 4);

        assertEquals("GREEN 4", card.toString());
    }

    @Test
    public void colouredActionCardHasExpectedText() {
        Card card = new Card(Card.Colour.YELLOW, Card.Type.REVERSE, -1);

        assertEquals("YELLOW REVERSE", card.toString());
    }

    @Test
    public void wildCardHasExpectedText() {
        Card card = new Card(Card.Colour.WILD, Card.Type.WILD, -1);

        assertEquals("WILD", card.toString());
    }

/*    @Test
    public void equalCardsAreEqualAndHaveSameHashIndependentOfIdentity() {
        Card first = new Card(Card.Colour.RED, Card.Type.NUMBER, 5);
        Card second = new Card(Card.Colour.RED, Card.Type.NUMBER, 5);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }*/

    @Test
    public void cardsWithDifferentPropertiesAreNotEqual() {
        Card first = new Card(Card.Colour.RED, Card.Type.NUMBER, 5);
        Card differentColour = new Card(Card.Colour.BLUE, Card.Type.NUMBER, 5);
        Card differentNumber = new Card(Card.Colour.RED, Card.Type.NUMBER, 6);

        assertNotEquals(first, differentColour);
        assertNotEquals(first, differentNumber);
    }

    @Test
    public void cardIsEqualToItselfButNotNullOrAnotherType() {
        Card card = new Card(Card.Colour.RED, Card.Type.NUMBER, 1);

        assertEquals(card, card);
        assertNotEquals(card, null);
        assertNotEquals(card, "RED 1");
    }

    @Test
    public void numberCardCanMatchByColour() {
        Card played = new Card(Card.Colour.RED, Card.Type.NUMBER, 3);
        Card top = new Card(Card.Colour.RED, Card.Type.NUMBER, 8);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void numberCardCanMatchByNumber() {
        Card played = new Card(Card.Colour.BLUE, Card.Type.NUMBER, 3);
        Card top = new Card(Card.Colour.RED, Card.Type.NUMBER, 3);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void numberCardCannotMatchDifferentColourAndNumber() {
        Card played = new Card(Card.Colour.BLUE, Card.Type.NUMBER, 3);
        Card top = new Card(Card.Colour.RED, Card.Type.NUMBER, 8);

        assertFalse(played.isPlayableOn(top));
    }

    @Test
    public void actionCardCanMatchByColour() {
        Card played = new Card(Card.Colour.BLUE, Card.Type.SKIP, -1);
        Card top = new Card(Card.Colour.BLUE, Card.Type.NUMBER, 8);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void actionCardCanMatchSameActionType() {
        Card played = new Card(Card.Colour.BLUE, Card.Type.SKIP, -1);
        Card top = new Card(Card.Colour.RED, Card.Type.SKIP, -1);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void wildCardCanBePlayedOnAnyNonNullCard() {
        Card wild = new Card(Card.Colour.WILD, Card.Type.WILD, -1);
        Card top = new Card(Card.Colour.RED, Card.Type.NUMBER, 9);

        assertTrue(wild.isPlayableOn(top));
    }

    @Test
    public void noCardCanBePlayedOnNull() {
        Card card = new Card(Card.Colour.RED, Card.Type.NUMBER, 2);

        assertFalse(card.isPlayableOn(null));
    }

    @Test
    public void setColourChangesWildCardColour() {
        Card wild = new Card(Card.Colour.WILD, Card.Type.WILD, -1);

        wild.setNormalColour(Card.Colour.GREEN);

        assertEquals(Card.Colour.GREEN, wild.getNormalColour());
    }
}
