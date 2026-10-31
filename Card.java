/**
 * Represents a playing card in the Uno game.
 * @author Benjamin Kealey 101339153
 * @version October 31 2026
 */
public class Card{
    /**
     * Represents the colour of the card.
     */
    private enum Colour{
        RED, GREEN, BLUE, YELLOW, WILD
    }
    /**
     * Represents the type of the card.
     */
    private enum Type{
        SKIP, REVERSE, DRAW_TWO, WILD_DRAW_FOUR, NUMBER
    }

    private Colour colour;
    private Type type;
    private int number;

    /**
     * Constructor for a Card object.
     * @param colour the colour of the card
     * @param type the card type
     * @param number the number on the card. this is only used if the card type is a NUMBER
     */
    public Card(Colour colour, Type type, int number){
        this.colour = colour;
        this.type = type;
        if (type == Type.NUMBER){
            this.number = number;
        } else {
            this.number = -1; // if the card doesn't have a number, we just set it to -1
        }
    }

    /**
     * Getters for the card's properties
     */
    public Colour getColour(){
        return colour;
    }
    public Type getType(){
        return type;
    }
    public int getNumber(){
        return number;
    }

    /**    (non-Javadoc)
     * 
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString(){
        if (type == Type.NUMBER){
            return colour + " " + number;
        } else {
            return colour + " " + type;
        }
    }

    /**    (non-Javadoc)
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || !(obj instanceof Card)) return false;
        Card card = (Card) obj;
        return colour == card.colour && type == card.type && number == card.number;
    }
}