import org.junit.Test;
import java.util.ArrayList;
import static org.junit.Assert.*;

/**
 * JUnit tests for AI Players functionality
 * @version November 30 2026
 */
public class AIPlayerTest {

    // Verify that the correct number of human and AI players are created
    @Test
    public void testPlayerConfiguration() {
        for (int humans = 1; humans <= 4; humans++) {
            for (int ai = 0; ai <= 4 - humans; ai++) {
                if (humans + ai < 2) {
                    continue;
                }

                Table table = new Table(humans, ai);

                int humanCount = 0;
                int aiCount = 0;

                for (Player player : table.getPlayers()) {
                    if (player instanceof AIPlayer) {
                        aiCount++;
                    } else {
                        humanCount++;
                    }
                }

                assertEquals(humans + ai, table.getPlayers().size());
                assertEquals(humans, humanCount);
                assertEquals(ai, aiCount);
            }
        }
    }

    // Verify that AI players are assigned their selected strategies
    @Test
    public void testStrategyAssignment() {

        Table table = new Table(1, 2, new String[]{"Priority", "Random"});

        AIPlayer ai1 = (AIPlayer) table.getPlayers().get(1);
        AIPlayer ai2 = (AIPlayer) table.getPlayers().get(2);

        assertTrue(ai1.getStrategy() instanceof StrategyOne);
        assertTrue(ai2.getStrategy() instanceof RandomStrategy);
    }

    // Verify that Priority strategy works as expected
    @Test
    public void testPriorityStrategy() {
        Table table = new Table(1,1);
        Strategy strategy = new StrategyOne(table);

        Card top = table.getTopCard();
        ArrayList<Card> hand = new ArrayList<>();

        Face.Colour colour = top.getColour() == Face.Colour.RED ? Face.Colour.BLUE : Face.Colour.RED;

        int number = top.getNumber() == 5 ? 6 : 5;

        // Create an Illegal Card
        Card invalid = new Card(
                new Face(colour, Face.Type.NUMBER, number),
                new Face(Face.Colour.PINK, Face.Type.NUMBER, 5)
        );

        // Create a legal Wild Card
        Card valid = new Card(
                new Face(Face.Colour.WILD, Face.Type.WILD, -1),
                new Face(Face.Colour.WILD, Face.Type.WILD, -1)
        );

        hand.add(invalid);
        hand.add(valid);

        assertFalse(invalid.isPlayableOn(top));
        assertTrue(valid.isPlayableOn(top));

        int index = strategy.pickCardToPlay(hand);

        assertEquals(1, index);
        assertTrue(hand.get(index).isPlayableOn(top));
    }

    // Verify that the Random Strategy only selects legal cards
    @Test
    public void testRandomStrategy() {

        Table table = new Table(1,1);
        Strategy strategy = new StrategyOne(table);

        Card top = table.getTopCard();
        ArrayList<Card> hand = new ArrayList<>();

        Face.Colour colour = top.getColour() == Face.Colour.RED ? Face.Colour.BLUE : Face.Colour.RED;

        int number = top.getNumber() == 5 ? 6 : 5;

        // Create an Illegal Card
        Card invalid = new Card(
                new Face(colour, Face.Type.NUMBER, number),
                new Face(Face.Colour.PINK, Face.Type.NUMBER, 5)
        );

        // Create a legal Wild Card
        Card valid = new Card(
                new Face(Face.Colour.WILD, Face.Type.WILD, -1),
                new Face(Face.Colour.WILD, Face.Type.WILD, -1)
        );

        hand.add(invalid);
        hand.add(valid);

        assertFalse(invalid.isPlayableOn(top));
        assertTrue(valid.isPlayableOn(top));

        // Repeat to verify random selection remains legal
        for (int i = 0; i < 20; i++) {
            int index = strategy.pickCardToPlay(hand);

            assertEquals(1, index);
            assertTrue(hand.get(index).isPlayableOn(top));
        }
    }

    // Verify that AI automatically plays a legal card and game plays as expected
    @Test
    public void testAIPlayCard() {

        Table table = new Table(1,1);

        // Ensure it is the AI players turn
        if (!(table.getCurrentPlayer() instanceof AIPlayer)) {
            table.drawForTurn();;
        }

        Player ai = table.getCurrentPlayer();
        Card top = table.getTopCard();

        assertTrue(ai instanceof AIPlayer);

        ai.clearHand();

        // Give the AI a playable number of cards
        for (int i = 0; i < 3; i++) {
            Card card = new Card(
                    new Face(top.getColour(), Face.Type.NUMBER, 5),
                    new Face(top.getColour(), Face.Type.NUMBER, 5)
            );

            if (table.getFlipValue()) {
                card.flipCard();
            }

            ai.addCardToHand(card);
        }
        Card expected = ai.getHand().get(0);

        assertTrue(expected.isPlayableOn(top));

        table.playAITurn();

        // Verify that a card was removed from the AI's hand
        assertEquals(2, ai.getHand().size());

        // Verify that the card was placed on the discard pile
        assertSame(expected, table.getTopCard());

        // Verify that the turn advanced
        assertNotSame(ai, table.getCurrentPlayer());
    }

    // Verify that both AI Strategies return -1 when no legal card exists,
    // which leads to AI automatically drawing a card
    @Test
    public void testAIDrawCard() {

        Table table = new Table(1,1);

        // Ensure it is the AI players turn
        if (!(table.getCurrentPlayer() instanceof AIPlayer)) {
            table.drawForTurn();;
        }

        Player ai = table.getCurrentPlayer();
        Card top = table.getTopCard();

        assertTrue(ai instanceof AIPlayer);

        ai.clearHand();

        // Select a colour that does not match the top card
        Face.Colour colour;

        if (table.getFlipValue()) {
            colour = top.getColour() == Face.Colour.PINK ? Face.Colour.TEAL : Face.Colour.PINK;
        }
        else {
            colour = top.getColour() == Face.Colour.RED ? Face.Colour.BLUE : Face.Colour.RED;
        }

        int number = top.getNumber() == 5 ? 6 : 5;

        // Create an Illegal Card
        Card invalid = new Card(
                new Face(colour, Face.Type.NUMBER, number),
                new Face(colour, Face.Type.NUMBER, number)
        );

        if (table.getFlipValue()) {
            invalid.flipCard();
        }

        ai.addCardToHand(invalid);

        assertFalse(invalid.isPlayableOn(top));

        ArrayList<Card> hand = new ArrayList<>(ai.getHand());

        // Verify that neither strategy can select a legal card
        assertEquals(-1, new StrategyOne(table).pickCardToPlay(hand));
        assertEquals(-1, new RandomStrategy(table).pickCardToPlay(hand));

        int originalSize = ai.getHand().size();

        table.playAITurn();

        // Verify that AI drew a card and no card was played
        assertEquals(originalSize + 1, ai.getHand().size());
        assertSame(top, table.getTopCard());

        // Verify that the turn advanced
        assertNotSame(ai, table.getCurrentPlayer());
    }

}
