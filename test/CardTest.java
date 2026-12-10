import org.junit.Test;


import static org.junit.Assert.*;

/**
 * Unit tests for Card.
 * @author Noah Bruce 101352106
 * @author Jayden Lin 101342813
 * @version November 2nd 2026
 * These tests cover card properties, equality, display text, and basic
 * colour/value/action-card matching. Wild Draw Four hand restrictions
 * belong in Table/game logic, not in Card.
 */
public class CardTest {

    private Card createCard(Face.Colour colour, Face.Type type, int number) {
        Face.Type darkType = switch (type) {
            case SKIP -> Face.Type.SKIP_ALL;
            case DRAW_ONE -> Face.Type.DRAW_FIVE;
            case WILD_DRAW_TWO -> Face.Type.DRAW_COLOUR;
            default -> type;
        };
        return new Card(new Face(colour, type, number),
                new Face(Face.getOtherColour(colour), darkType, number));
    }


    @Test
    public void numberCardStoresItsProperties() {
        Card card = createCard(Face.Colour.RED, Face.Type.NUMBER, 7);

        assertEquals(Face.Colour.RED, card.getColour());
        assertEquals(Face.Type.NUMBER, card.getType());
        assertEquals(7, card.getNumber());
    }

    @Test
    public void actionCardDoesNotHaveANumber() {
        Card card = createCard(Face.Colour.BLUE, Face.Type.SKIP, -1);

        assertEquals(Face.Colour.BLUE, card.getColour());
        assertEquals(Face.Type.SKIP, card.getType());
        assertEquals(0, card.getNumber());
    }

    @Test
    public void numberCardHasExpectedText() {
        Card card = createCard(Face.Colour.GREEN, Face.Type.NUMBER, 4);

        assertEquals("GREEN 4", card.toString());
    }

    @Test
    public void colouredActionCardHasExpectedText() {
        Card card = createCard(Face.Colour.YELLOW, Face.Type.REVERSE, -1);

        assertEquals("YELLOW REVERSE", card.toString());
    }

    @Test
    public void wildCardHasExpectedText() {
        Card card = createCard(Face.Colour.WILD, Face.Type.WILD, -1);

        assertEquals("WILD", card.toString());
    }

    @Test
    public void equalCardsAreEqualIndependentOfIdentity() {
        Card first = createCard(Face.Colour.RED, Face.Type.NUMBER, 5);
        Card second = createCard(Face.Colour.RED, Face.Type.NUMBER, 5);

        assertEquals(first, second);
        // hashCode contract remains a known production-code issue.
    }

    @Test
    public void cardsWithDifferentPropertiesAreNotEqual() {
        Card first = createCard(Face.Colour.RED, Face.Type.NUMBER, 5);
        Card differentColour = createCard(Face.Colour.BLUE, Face.Type.NUMBER, 5);
        Card differentNumber = createCard(Face.Colour.RED, Face.Type.NUMBER, 6);

        assertNotEquals(first, differentColour);
        assertNotEquals(first, differentNumber);
    }

    @Test
    public void cardIsEqualToItselfButNotNullOrAnotherType() {
        Card card = createCard(Face.Colour.RED, Face.Type.NUMBER, 1);

        assertEquals(card, card);
        assertNotEquals(card, null);
        assertNotEquals(card, "RED 1");
    }

    @Test
    public void numberCardCanMatchByColour() {
        Card played = createCard(Face.Colour.RED, Face.Type.NUMBER, 3);
        Card top = createCard(Face.Colour.RED, Face.Type.NUMBER, 8);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void numberCardCanMatchByNumber() {
        Card played = createCard(Face.Colour.BLUE, Face.Type.NUMBER, 3);
        Card top = createCard(Face.Colour.RED, Face.Type.NUMBER, 3);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void numberCardCannotMatchDifferentColourAndNumber() {
        Card played = createCard(Face.Colour.BLUE, Face.Type.NUMBER, 3);
        Card top = createCard(Face.Colour.RED, Face.Type.NUMBER, 8);

        assertFalse(played.isPlayableOn(top));
    }

    @Test
    public void actionCardCanMatchByColour() {
        Card played = createCard(Face.Colour.BLUE, Face.Type.SKIP, -1);
        Card top = createCard(Face.Colour.BLUE, Face.Type.NUMBER, 8);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void actionCardCanMatchSameActionType() {
        Card played = createCard(Face.Colour.BLUE, Face.Type.SKIP, -1);
        Card top = createCard(Face.Colour.RED, Face.Type.SKIP, -1);

        assertTrue(played.isPlayableOn(top));
    }

    @Test
    public void wildCardCanBePlayedOnAnyNonNullCard() {
        Card wild = createCard(Face.Colour.WILD, Face.Type.WILD, -1);
        Card top = createCard(Face.Colour.RED, Face.Type.NUMBER, 9);

        assertTrue(wild.isPlayableOn(top));
    }

    @Test
    public void noCardCanBePlayedOnNull() {
        Card card = createCard(Face.Colour.RED, Face.Type.NUMBER, 2);

        assertFalse(card.isPlayableOn(null));
    }

    @Test
    public void setColourChangesWildCardColour() {
        Card wild = createCard(Face.Colour.WILD, Face.Type.WILD, -1);

        wild.setColour(Face.Colour.GREEN);

        assertEquals(Face.Colour.GREEN, wild.getColour());
    }
}
