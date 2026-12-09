import java.io.Serializable;
import java.util.ArrayList;

public abstract class Strategy implements Serializable{
    Table table;
    public Strategy(Table table){
        this.table = table;
    }

    public abstract int pickCardToPlay(ArrayList<Card> hand);

    public Face.Colour chooseWildColour(ArrayList<Card> hand){
        int[] colourCounts = new int[8]; 
        for (Card card : hand){
            switch (card.getColour()){
                case RED:
                    colourCounts[0]++;
                    break;
                case YELLOW:
                    colourCounts[1]++;
                    break;
                case GREEN:
                    colourCounts[2]++;
                    break;
                case BLUE:
                    colourCounts[3]++;
                    break;
                case PURPLE:
                    colourCounts[4]++;
                    break;
                case TEAL:
                    colourCounts[5]++;
                    break;
                case ORANGE:
                    colourCounts[6]++;
                    break;
                case PINK:
                    colourCounts[7]++;
                    break;
                default:
                    break; // if the hand is only wild cards, then the first colour will be chosen.
            }
        }
        int max = 0;
        for (int i = 1; i < colourCounts.length; i++){
            if (colourCounts[i] > colourCounts[max]){
                max = i;
            }
        }
        return Face.Colour.values()[max];
    }
}
