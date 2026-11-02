import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Represents a player in the Uno game.
 * @author Benjamin Kealey 101339153
 * @version October 31 2026
 */

public class Player {
    private String name;
    private int turnOrder;
    private List<Card> hand;
    private int points;

    public Player(String name, int turnOrder) {
        this.name = name;
        this.turnOrder = turnOrder;
        this.hand = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public int getTurn(){
        return turnOrder;
    }

    public void printHand() {
        int i = 1;
        for (Card card : hand) {
            System.out.println("Card " + i + ": " + card);
            i++;
        }
    }

    public void addCardToHand(Card card) {
        hand.add(card);
    }
    public Card playCard(int index) {
        if (index < 0 || index >= hand.size()) {
            throw new IndexOutOfBoundsException("Invalid card index.");
        }
        return hand.remove(index);
    }

    /**
     *
     * @return a List of cards in the player's hand
     */
    public List<Card> getHand() {
        return hand;
    }

    public void addPoint(int points) {
        this.points += points;
    }

    public int getPoints() {
        return points;
    }
    public void clearHand() {
        hand.clear();
    }
}
