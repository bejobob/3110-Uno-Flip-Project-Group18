import java.awt.*;

/**
 * Represents a playing card in the Uno game.
 * @author Benjamin Kealey 101339153,
 * @author Jayden Lin 101342813
 * @version November 16, 2026
 */
public class Card{

    /**
     * Represents the colour of the card.
     */
    public enum Colour{
        RED, GREEN, BLUE, YELLOW, WILD
    }

    /**
     * Represents the type of the card.
     */
    public enum Type{
        SKIP, REVERSE, DRAW_ONE, WILD, WILD_DRAW_TWO, NUMBER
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
            if(colour == Colour.WILD){
                return type.toString();
            }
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
        if (obj == null || !(obj instanceof Card card)) return false;
        return colour == card.colour && type == card.type && number == card.number;
    }

    /**
     * Determines if this card can be played on another given card
     * @param otherCard the card we want to play this card on
     * @return a boolean, true if we can play, false otherwise
     */
    public boolean isPlayableOn(Card otherCard){
        // Check to make sure there is a comparable playable card
        if (otherCard == null) {
            return false;
        }

        if (this.type == Type.NUMBER){
            System.out.println(otherCard.colour + " "+(this.colour == otherCard.colour || this.number == otherCard.number));
            return this.colour == otherCard.colour || this.number == otherCard.number;
        } else {
            System.out.println("hh");
            return this.colour == otherCard.colour || this.type == otherCard.type || this.colour == Colour.WILD;
        }
    }

    /**
     * Sets the colour of the card. This is really only used when a player plays a wild card and needs to choose which colour it represents.
     * @param colour is the preferred card colour
     */
    public void setColour(Colour colour){
        this.colour = colour;
    }

    public Color getAWTColour(){
        return switch (this.colour) {
            case RED -> Color.RED;
            case BLUE -> Color.BLUE;
            case GREEN -> Color.GREEN;
            case YELLOW -> Color.YELLOW;
            case WILD -> Color.WHITE;
            default -> Color.BLACK;
        };
    }
}