import org.junit.Test;


import static org.junit.Assert.*;

/**
 * Unit tests for player hand management.
 * @author Noah Bruce 101352106
 * @version November 2nd 2026
 */
public class PlayerTest {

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
        Card card = createCard(Face.Colour.RED, Face.Type.NUMBER, 5);

        player.addCardToHand(card);

        assertEquals(1, player.getHand().size());
        assertSame(card, player.getHand().get(0));
    }

    @Test
    public void playerCanHoldMultipleCards() {
        Player player = new Player("Alex", 0);

        player.addCardToHand(createCard(Face.Colour.RED, Face.Type.NUMBER, 1));
        player.addCardToHand(createCard(Face.Colour.BLUE, Face.Type.SKIP, -1));
        player.addCardToHand(createCard(Face.Colour.WILD, Face.Type.WILD, -1));

        assertEquals(3, player.getHand().size());
    }

    @Test
    public void playingCardRemovesAndReturnsCorrectCard() {
        Player player = new Player("Alex", 0);
        Card first = createCard(Face.Colour.RED, Face.Type.NUMBER, 1);
        Card second = createCard(Face.Colour.BLUE, Face.Type.NUMBER, 2);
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
        Card first = createCard(Face.Colour.RED, Face.Type.NUMBER, 1);
        Card second = createCard(Face.Colour.BLUE, Face.Type.NUMBER, 2);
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
        player.addCardToHand(createCard(Face.Colour.RED, Face.Type.NUMBER, 1));

        player.playCard(1);
    }
}
