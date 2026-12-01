import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit tests for UNO Flip functionality
 * @version November 30 2026
 */
public class UnoFlipTest {

    // Verify that a new card starts on the light side
    @Test
    public void testCardStartsOnLightSide() {
        Card card = new Card(
                new Face(Face.Colour.RED, Face.Type.NUMBER, 5),
                new Face(Face.Colour.PINK, Face.Type.NUMBER, 8)
                );

        assertEquals(Face.Colour.RED, card.getColour());
        assertEquals(Face.Type.NUMBER, card.getType());
        assertEquals(5, card.getNumber());
    }

    // Verify that flipping changes the active face
    @Test
    public void testFlipToDarkSide() {
        Card card = new Card(
                new Face(Face.Colour.RED, Face.Type.FLIP, -1),
                new Face(Face.Colour.PINK, Face.Type.FLIP, -1)
        );

        card.flipCard();

        assertEquals(Face.Colour.PINK, card.getColour());
        assertEquals(Face.Type.FLIP, card.getType());
    }

    // Verify that flipping twice restores to light side
    @Test
    public void testFlipBackToLightSide() {
        Card card = new Card(
                new Face(Face.Colour.RED, Face.Type.FLIP, -1),
                new Face(Face.Colour.PINK, Face.Type.FLIP, -1)
        );

        card.flipCard();
        card.flipCard();

        assertEquals(Face.Colour.RED, card.getColour());
        assertEquals(Face.Type.FLIP, card.getType());
    }

    // Verify Card properties after Flip (Colour, type, and number)
    @Test
    public void testCardPropertiesAfterFlip() {
        Card card = new Card(
                new Face(Face.Colour.RED, Face.Type.NUMBER, 5),
                new Face(Face.Colour.PINK, Face.Type.DRAW_FIVE, -1)
        );

        assertEquals(Face.Colour.RED, card.getColour());
        assertEquals(Face.Type.NUMBER, card.getType());
        assertEquals(5, card.getNumber());

        card.flipCard();

        assertEquals(Face.Colour.PINK, card.getColour());
        assertEquals(Face.Type.DRAW_FIVE, card.getType());
        assertEquals(-1, card.getNumber());
    }

    // Ensure that the cards drawn and discard cards are flipped
    @Test
    public void testDeckFlip() {
        Deck deck = new Deck();

        deck.discardCard(deck.drawCard());
        deck.discardCard(deck.drawCard());

        int deckSize = deck.getSize();

        deck.flipDeck();

        // Verify the discard pile is flipped
        for (Card card : deck.getDiscard()) {
            assertEquals(card.getFlipFace().getColour(), card.getColour());
            assertEquals(card.getFlipFace().getType(), card.getType());
            assertEquals(card.getFlipFace().getNumber(), card.getNumber());
        }

        // Verify that the discard cards are flipped
        for (int i = 0; i < deckSize; i++) {
            Card card = deck.drawCard();

            assertEquals(card.getFlipFace().getColour(), card.getColour());
            assertEquals(card.getFlipFace().getType(), card.getType());
            assertEquals(card.getFlipFace().getNumber(), card.getNumber());
        }
    }

    // Verify that Draw Five works as expected
    @Test
    public void testDrawFive() {
        Table table = new Table(2,0);

        // Switch to dark side
        if (!table.getFlipValue()) {
            Card flip = new Card(
                    new Face(Face.Colour.RED, Face.Type.FLIP, -1),
                    new Face(Face.Colour.PINK, Face.Type.DRAW_FIVE, -1)
            );

            table.handleCard(flip);
        }

        Player current = table.getCurrentPlayer();
        Player next = table.getNextPlayer();

        int originalSize = next.getHand().size();

        Card card = new Card(
                new Face(Face.Colour.RED, Face.Type.DRAW_ONE, -1),
                new Face(Face.Colour.PINK, Face.Type.DRAW_FIVE, -1)
        );

        card.flipCard();

        table.handleCard(card);

        // The next player draws five cards
        assertEquals(originalSize + 5, next.getHand().size());

        // The next player's turn is skipped
        assertSame(current, table.getCurrentPlayer());
    }

    // Verify that Skip everyone works as expected
    @Test
    public void testSkipEveryone() {
        Table table = new Table(3,0);

        // Switch to dark side
        if (!table.getFlipValue()) {
            Card flip = new Card(
                    new Face(Face.Colour.RED, Face.Type.FLIP, -1),
                    new Face(Face.Colour.PINK, Face.Type.FLIP, -1)
            );

            table.handleCard(flip);
        }

        Player current = table.getCurrentPlayer();

        Card card = new Card(
                new Face(Face.Colour.RED, Face.Type.SKIP, -1),
                new Face(Face.Colour.PINK, Face.Type.SKIP_ALL, -1)
        );

        card.flipCard();
        table.handleCard(card);

        // The current player receives another turn (skipping all players turns)
        assertSame(current, table.getCurrentPlayer());
    }

    // Verify that Wild Draw Colour works as expected
    @Test (timeout = 2000)
    public void testWildDrawColour() {
        Table table = new Table(2,0);

        // Switch to dark side
        if (!table.getFlipValue()) {
            Card flip = new Card(
                    new Face(Face.Colour.RED, Face.Type.FLIP, -1),
                    new Face(Face.Colour.PINK, Face.Type.FLIP, -1)
            );

            table.handleCard(flip);
        }

        Player current = table.getCurrentPlayer();
        Player next = table.getNextPlayer();

        int originalSize = next.getHand().size();

        // Create a Wild Draw Colour card
        Card card = new Card(
                new Face(Face.Colour.WILD, Face.Type.WILD_DRAW_TWO, -1),
                new Face(Face.Colour.WILD, Face.Type.DRAW_COLOUR, -1)
        );

        card.flipCard();
        card.setColour(Face.Colour.PINK);

        table.handleCard(card);

        //Verify the next player draws at least one card
        assertTrue(next.getHand().size() > originalSize);

        // Verify no cards drawn before the final card are pink
        for (int i = originalSize; i < next.getHand().size() - 1; i++) {
            assertNotEquals(Face.Colour.PINK, next.getHand().get(i).getColour());
        }

        // Verify the final drawn card is pink
        assertEquals(Face.Colour.PINK, next.getHand().getLast().getColour());

        // Verify the next player's turn is skipped
        assertSame(current, table.getCurrentPlayer());
    }

}
