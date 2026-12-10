/**
 * 
 * Face
 * Represents one of the two faces on an Uno Flip card. Has a type, a colour, and a value.
 * @author Benjamin Kealey 101339153
 * @version December 10, 2026
 */
public class Face{
    /**
     * Represents the colour of the card.
     */
    public enum Colour{
        RED('r'), GREEN('g'), BLUE('b'), YELLOW('y'), WILD('w'),
        PINK('k'), TEAL('t'), ORANGE('o'), PURPLE('p');

        private final char letter;

        Colour (char letter){
            this.letter = letter;
        }

        public char getColourLetter(){return this.letter;}
    }
    /**
     * Represents the type of the card.
     */
    public enum Type{
        SKIP(2, 20, 's'),
        REVERSE(2, 20, 'r'),
        DRAW_ONE(4, 10, '1'),
        WILD(0, 40, 'w'), 
        WILD_DRAW_TWO(7, 50, '2'), 
        NUMBER(0, 0, 'n'),

        DRAW_FIVE(9, 20, '5'),
        SKIP_ALL(9, 30, 'a'),
        DRAW_COLOUR(10, 60, 'c'), 
        FLIP(0, 20, 'f');

        private final int offensiveScore;
        private final int value;
        private final char letter;

        Type(int offensiveScore, int value, char letter){
            this.offensiveScore = offensiveScore;
            this.value = value;
            this.letter = letter;
        }
        public int getOffensiveScore(){return this.offensiveScore;}
        public int getValue(){return this.value;}
        public char getTypeLetter(){return this.letter;}
    }

    private Colour colour;
    private Type type;
    private int number;

    /**
     * Constructor for a Face object.
     * @param colour the colour of the card
     * @param type the card type
     * @param number the number on the card. this is only used if the card type is a NUMBER
     */
    public Face(Colour colour, Type type, int number){
        this.colour = colour;
        this.type = type;
        if (type == Type.NUMBER){
            this.number = number;
        } else {
            this.number = 0; // if the card doesn't have a number, we just set it to -1
        }
    }

    public void setColour(Colour colour){
        this.colour = colour;
    }

    public Colour getColour(){
        return colour;
    }

    public static Colour getOtherColour(Colour colour){
        return switch (colour) {
            case RED -> Colour.PINK;
            case GREEN -> Colour.TEAL;
            case BLUE -> Colour.ORANGE;
            case YELLOW -> Colour.PURPLE;
            case PINK -> Colour.RED;
            case TEAL -> Colour.GREEN;
            case ORANGE -> Colour.BLUE;
            case PURPLE -> Colour.YELLOW;
            default -> Colour.WILD;
        };
    }

    public static Type getOtherType(Type type){
        return switch (type){
            case SKIP -> Type.SKIP_ALL;
            case REVERSE -> Type.REVERSE;
            case DRAW_ONE-> Type.DRAW_FIVE;
            case WILD_DRAW_TWO-> Type.DRAW_COLOUR;
            case WILD -> Type.WILD;
            case DRAW_FIVE -> Type.DRAW_ONE;
            case SKIP_ALL -> Type.SKIP;
            case DRAW_COLOUR -> Type.WILD_DRAW_TWO;
            case FLIP -> Type.FLIP;
            default -> Type.NUMBER;
        };
    }

    public Type getType(){
        return type;
    }

    public int getNumber(){
        return number;
    }

    /**    (non-Javadoc)
     * 
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override 
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || !(obj instanceof Face face)) return false;
        return colour == face.colour && type == face.type && number == face.number;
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
}