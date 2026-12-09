import java.util.List;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Represents a player in the Uno game.
 * @author Benjamin Kealey 101339153
 * @version November 16, 2026
 */

public class Player implements Serializable {
    protected String name;
    protected int turnOrder;
    protected List<Card> hand;
    protected int points;

    /**
     * Constructor
     * @param name the name of the player
     * @param turnOrder which direction the turns progress
     */
    public Player(String name, int turnOrder) {
        this.name = name;
        this.turnOrder = turnOrder;
        this.hand = new ArrayList<>();
        points = 0;
    }

    /**
     * A getter for the name of the player
     * @return a String representation of the name of the player
     */
    public String getName() {
        return name;
    }

    /**
     * A getter for the turn position of the player
     * @return the integer position of this player's turn order
     */
    public int getTurn(){
        return turnOrder;
    }

    /**
     * Prints this player's hand to the terminal
     * @deprecated we have moved on from a text-based interface, so we no longer need to print the players' hands
     */
    @Deprecated
    public void printHand() {
        int i = 1;
        for (Card card : hand) {
            System.out.println("Card " + i + ": " + card);
            i++;
        }
    }

    /**
     * Adds the given card to this player's hand
     * @param card the card to be added
     */
    public void addCardToHand(Card card) {
        hand.add(card);
    }

    /**
     * Removes the card at the given index in this player's hand from their hand
     * @param index the index of the card to be played
     * @throws IndexOutOfBoundsException if the index is beyond the size of the hand
     * @return the card that is being removed
     */
    public Card playCard(int index) {
        if (index < 0 || index >= hand.size()) {
            throw new IndexOutOfBoundsException("Invalid card index.");
        }
        return hand.remove(index);
    }

    /**
     * A getter for this player's hand
     * @return a List of cards in the player's hand
     */
    public List<Card> getHand() {
        return hand;
    }

    /**
     * Increments this player's point total by the given amount
     * @param points the amount of points to be added to this player's total
     */
    public void addPoint(int points) {
        this.points += points;
    }

    /**
     * A getter for the player's point total
     * @return an int: this player's point total
     */
    public int getPoints() {
        return points;
    }

    /**
     * Removes all the cards from this player's hand
     */
    public void clearHand() {
        hand.clear();
    }
}
