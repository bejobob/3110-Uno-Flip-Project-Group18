import java.awt.*;
import java.io.Serializable;

/**
 * Represents a playing card in the Uno game.
 * @author Benjamin Kealey 101339153
 * @version November 14, 2026
 */
public class Card implements Serializable{
    
    private Face normalFace;
    private Face flipFace;
    private Face currentFace;

    /**
     * Constructor for a Card object.
     * @param colour the colour of the card
     * @param type the card type
     * @param number the number on the card. this is only used if the card type is a NUMBER
     */
    public Card(Face normalFace, Face flipFace){
        this.normalFace = normalFace;
        this.flipFace = flipFace;
        this.currentFace = normalFace;
    }

    public Card (char colourLetter, char typeLetter, int number, int flip){
        
        for (Face.Colour colour : Face.Colour.values()){
            if (colour.getColourLetter() == colourLetter){
                for (Face.Type type : Face.Type.values()){
                    if (type.getTypeLetter() == typeLetter){
                        this.normalFace = new Face(colour, type, number);
                        this.flipFace = new Face(Face.getOtherColour(colour), Face.getOtherType(type), number);
                        this.currentFace = (flip == 0)? this.normalFace : this.flipFace;
                    }
                }
                
            }
        }
    }

    /**
     * Getters for the card's properties
     */
    public Face.Colour getColour(){
        return currentFace.getColour();
    }
    public Face.Type getType(){
        return currentFace.getType();
    }
    public int getNumber(){
        return currentFace.getNumber();
    }

    public Face getNormalFace(){
        return this.normalFace;
    }
    public Face getFlipFace(){
        return this.flipFace;
    }
    public void flipCard(){
        if (currentFace == normalFace){
            currentFace = flipFace;
        } else {
            currentFace = normalFace;
        }
    }


    /**    (non-Javadoc)
     * 
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString(){
        return currentFace.toString();
    }

    /**    (non-Javadoc)
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || !(obj instanceof Card card)) return false;
        return normalFace.equals(card.normalFace) && flipFace.equals(card.flipFace);
    }

    public boolean isPlayableOn(Card otherCard){
        // Check to make sure there is a comparable playable card
        if (otherCard == null) {
            return false;
        }

        if (this.currentFace.getType() == Face.Type.NUMBER){
            return this.currentFace.getColour() == otherCard.currentFace.getColour() || this.currentFace.getNumber() == otherCard.currentFace.getNumber();
        } else {
            return this.currentFace.getColour() == otherCard.currentFace.getColour() || this.currentFace.getType() == otherCard.currentFace.getType() || this.currentFace.getColour() == Face.Colour.WILD;
        }
    }

    /**
     * Sets the colour of the card. This is really only used when a player plays a wild card and needs to choose which colour it represents.
     * @param colour is the preferred card colour
     */
    public void setColour(Face.Colour colour){
        this.normalFace.setColour(colour);
        this.flipFace.setColour(colour);
    }

    public Color getAWTColour(){
        if (currentFace == normalFace){
            return switch (this.normalFace.getColour()) {
            case RED -> Color.RED;
            case BLUE -> Color.BLUE;
            case GREEN -> Color.GREEN;
            case YELLOW -> Color.YELLOW;
            default -> Color.WHITE;
        };
        } else {
            return switch (this.flipFace.getColour()) {
            case PINK -> Color.PINK;
            case ORANGE -> Color.ORANGE;
            case TEAL -> Color.CYAN;
            case PURPLE -> Color.MAGENTA;
            default -> Color.BLACK;
        };
        }
        
            
    }
}