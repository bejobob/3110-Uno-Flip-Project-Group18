import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Main class for an UNO game. This class is responsible for managing the state of the game (players, cards, turns).
 * It also manages the deck and dealing
 * @author Benjamin Kealey 101339153
 * @version October 31 2026
 */

public class Table{
    private Scanner scanner;
    private List<Player> players;
    private Deck deck;
    private List<Card> discardPile;
    private int playerCount;
    private int direction; // used to move on to the next player. 1 is clockwise, -1 is counter-clockwise
    private Player currentPlayer;
    
    public Table(int playerCount){
        this.playerCount = playerCount;
        this.players = new ArrayList<>();
        this.discardPile = new ArrayList<>();
        for (int i = 0; i < playerCount; i++){
            System.out.println("Enter the name for player " + (i + 1) + ":");
            String name = scanner.nextLine();
            players.add(new Player(name, i));
        }
        this.deck = new Deck();
        this.direction = 1;
        for (int i = 0; i < 7; i++){
            for (Player player : players){
                player.addCardToHand(deck.drawCard()); // you start with 7 cards in UNO
            }
        }
        discardPile.add(deck.drawCard()); // place the first card on the discard pile
        currentPlayer = players.get(0); // the first player is the starting player
    }

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter the number of players (2-10):");
        int playerCount = scanner.nextInt();
        scanner.close();
        if (playerCount < 2 || playerCount > 10){
            System.out.println("Invalid number of players. Please enter a number between 2 and 10.");
            return;
        }
        Table table = new Table(playerCount);
        table.playGame();
    }

    public void playGame(){
        Scanner scanner = new Scanner(System.in);
        while (!isGameOver()){
            System.out.println("The current player is " + currentPlayer.getName());
            System.out.println("YOUR HAND: \n");
            currentPlayer.printHand();
            System.out.println("\nThe top card of the discard pile is: " + discardPile.get(discardPile.size() - 1));
            System.out.println("Enter the index of the card you want to play (1-" + currentPlayer.getHand().size() + "), or 0 to draw a card:");
            int handSize = currentPlayer.getHand().size();
            while (true){
                int cardIndex = scanner.nextInt();
                if (cardIndex == 0){
                    Card drawnCard = deck.drawCard();
                    currentPlayer.addCardToHand(drawnCard);
                    System.out.println("You drew: " + drawnCard);
                    break;
                } else if (cardIndex < 1 || cardIndex > handSize){
                    System.out.println("Invalid index. Please enter a number between 1 and " + handSize + ", or 0 to draw a card:");
                } else {
                    Card playedCard = currentPlayer.playCard(cardIndex - 1);
                    System.out.println("You played: " + playedCard);
                    
                    if (playedCard.isPlayableOn(discardPile.get(discardPile.size()-1))){
                        discardPile.add(playedCard);
                        currentPlayer.playCard(cardIndex - 1);
                        
                        if (currentPlayer.getHand().isEmpty()){
                            System.out.println(currentPlayer.getName() + " has won the game!");
                            scanner.close();
                            return;
                        }
                    } else {
                        System.out.println("You cannot play that card on the current top card of the discard pile. Please choose another card or draw a card.");
                        // we don't need to add the card back to the player's hand because we make sure the card is valid to be played before we remove it from the hand.
                    }
                    break;
                }
            }
            currentPlayer = players.get((currentPlayer.getTurn() + direction + playerCount) % playerCount);
        }
        scanner.close();
    }

    public void handleCard(Card card){
        Scanner scanner = new Scanner(System.in);
        switch (card.getType()){
            case SKIP:
                currentPlayer = players.get((currentPlayer.getTurn() +2*direction) % playerCount);
                break;
            case REVERSE:
                direction *= -1;
                currentPlayer = players.get((currentPlayer.getTurn() + direction + playerCount) % playerCount);
                break;
            case DRAW_TWO:
                currentPlayer = players.get((currentPlayer.getTurn() + direction)% playerCount);
                currentPlayer.addCardToHand(deck.drawCard());
                currentPlayer.addCardToHand(deck.drawCard());
                break;
            case WILD:
                System.out.println("Choose a colour for the wild card (R, Y, G, B): ");
                while (true){
                    String colourInput = scanner.nextLine().toUpperCase();
                    if (colourInput.equals("R") || colourInput.equals("Y") || colourInput.equals("G") || colourInput.equals("B")){
                        card.setColour(colourInput.equals("R")? Card.Colour.RED : colourInput.equals("Y")? Card.Colour.YELLOW : colourInput.equals("G")? Card.Colour.GREEN : Card.Colour.BLUE);
                        break;
                    } else {
                        System.out.println("Invalid input. Please enter R, Y, G, or B: ");
                    }
                }
                break;
            case WILD_DRAW_FOUR:
                System.out.println("Choose a colour for the wild card (R, Y, G, B): ");
                while (true){
                    String colourInput = scanner.nextLine().toUpperCase();
                    if (colourInput.equals("R") || colourInput.equals("Y") || colourInput.equals("G") || colourInput.equals("B")){
                        card.setColour(colourInput.equals("R")? Card.Colour.RED : colourInput.equals("Y")? Card.Colour.YELLOW : colourInput.equals("G")? Card.Colour.GREEN : Card.Colour.BLUE);
                        break;
                    } else {
                        System.out.println("Invalid input. Please enter R, Y, G, or B: ");
                    }
                }
                currentPlayer = players.get((currentPlayer.getTurn() + direction)% playerCount);
                currentPlayer.addCardToHand(deck.drawCard());
                currentPlayer.addCardToHand(deck.drawCard());
                currentPlayer.addCardToHand(deck.drawCard());
                currentPlayer.addCardToHand(deck.drawCard());
                break;
            case NUMBER:
                currentPlayer = players.get((currentPlayer.getTurn() + direction + playerCount) % playerCount);
                break;
            default:
                scanner.close();
                throw new IllegalStateException("Unexpected value: " + card.getType());
        }
        scanner.close();
    }

    /*
    Start game:
        get player count
        deal cards
        set starting player
    
    Turn:
        get action from current player
        validate action
        perform action
        check if player won
        pass turn if game is not over, perform game end if game is over
    
    Game end:
        count points
        establish winner
        ask to play again?
    */

    public boolean isGameOver(){
        for (Player player : players){
            if (player.getHand().isEmpty()){
                return true;
            }
        }
        return false;
    }
}