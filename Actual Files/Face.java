public class Face {
    /**
     * Represents the colour of the card.
     */
    public enum Colour{
        RED, GREEN, BLUE, YELLOW, WILD,
        PINK, TEAL, ORANGE, PURPLE
    }
    /**
     * Represents the type of the card.
     */
    public enum Type{
        SKIP(2, 20),
        REVERSE(2, 20),
        DRAW_ONE(4, 10),
        WILD(0, 40), WILD_DRAW_TWO(7, 50), NUMBER(0, 0),

        DRAW_FIVE(9, 20),
        SKIP_ALL(9, 30),
        DRAW_COLOUR(10, 60), FLIP(0, 20);

        private final int offensiveScore;
        private final int value;

        Type(int offensiveScore, int value){
            this.offensiveScore = offensiveScore;
            this.value = value;
        }
        public int getOffensiveScore(){return this.offensiveScore;}
        public int getValue(){return this.value;}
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
            this.number = -1; // if the card doesn't have a number, we just set it to -1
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
