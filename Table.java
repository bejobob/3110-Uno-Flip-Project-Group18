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
    String lastTurn;
    
    //public Table(int playerCount){
    //    this(playerCount, new Scanner(System.in));
    //}

    public Table(int playerCount, Scanner scanner){
        this.playerCount = playerCount;
        this.scanner = scanner;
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
        if (discardPile.getFirst().getType() == Card.Type.DRAW_TWO || discardPile.getFirst().getType() == Card.Type.REVERSE || discardPile.getFirst().getType() == Card.Type.SKIP){
            handleCard(discardPile.getFirst()); // the rules state that if the first card to be turned over is an action card, it still takes effect
        }
        if (discardPile.getFirst().getType() == Card.Type.WILD){
            System.out.println("The first card is a wild card. Choose a colour for the wild card (R, Y, G, B): ");
            while (true){
                String colourInput = scanner.nextLine().toUpperCase();
                if (colourInput.equals("R") || colourInput.equals("Y") || colourInput.equals("G") || colourInput.equals("B")){
                    discardPile.getFirst().setColour(colourInput.equals("R")? Card.Colour.RED : colourInput.equals("Y")? Card.Colour.YELLOW : colourInput.equals("G")? Card.Colour.GREEN : Card.Colour.BLUE);
                    break;
                } else {
                    System.out.println("Invalid input. Please enter R, Y, G, or B: ");
                }
            }
        }
        if (discardPile.getFirst().getType() == Card.Type.WILD_DRAW_FOUR){
            deck.reshuffleDeck(discardPile);
            System.out.println("The first card is a wild draw four card. Reshuffling the deck and drawing a new starting card.");
            deck.shuffle();
            
        }
        lastTurn = "";
    }

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter the number of players (2-10):");
        int playerCount = scanner.nextInt();
        scanner.nextLine(); // consume the newline before reading player names
        if (playerCount < 2 || playerCount > 10){
            System.out.println("Invalid number of players. Please enter a number between 2 and 10.");
            return;
        }
        Table table = new Table(playerCount, scanner);
        table.playGame();
    }

    public void playGame(){
        while (!isGameOver()){
            System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n#########################################################################\n");

            System.out.println(currentPlayer.getName().toUpperCase() + "'S TURN");
            System.out.println(lastTurn);
            System.out.println("YOUR HAND:");
            currentPlayer.printHand();
            System.out.println("\nThe top card of the discard pile is: " + discardPile.get(discardPile.size() - 1));
            System.out.println("Enter the index of the card you want to play (1-" + currentPlayer.getHand().size() + "), or 0 to draw a card:");
            int handSize = currentPlayer.getHand().size();
            while (true){
                int cardIndex = scanner.nextInt();
                scanner.nextLine(); // consume the newline so wild-card colour input can use nextLine()
                if (cardIndex == 0){
                    Card drawnCard = deck.drawCard();
                    currentPlayer.addCardToHand(drawnCard);
                    System.out.println("You drew: " + drawnCard);
                    lastTurn = "LAST TURN: " + currentPlayer.getName().toUpperCase() + " DREW A CARD.\n";
                    currentPlayer = players.get(Math.abs(currentPlayer.getTurn() + direction) % playerCount);
                    break;
                } else if (cardIndex < 1 || cardIndex > handSize){
                    System.out.println("Invalid index. Please enter a number between 1 and " + handSize + ", or 0 to draw a card:");
                } else {
                    Card playedCard = currentPlayer.getHand().get(cardIndex - 1);
                    System.out.println("You played: " + playedCard);
                    lastTurn = "LAST TURN: " + currentPlayer.getName().toUpperCase() + " PLAYED " + playedCard + ".\n";

                    if (playedCard.isPlayableOn(discardPile.get(discardPile.size()-1))){
                        discardPile.add(playedCard);
                        currentPlayer.playCard(cardIndex - 1);
                        
                        if (currentPlayer.getHand().isEmpty()){
                            System.out.println(currentPlayer.getName() + " has won the game!");
                            return;
                        }
                        handleCard(playedCard);
                        break;
                    } else {
                        System.out.println("You cannot play that card on the current top card of the discard pile. Please choose another card or draw a card.");
                        // we don't need to add the card back to the player's hand because we make sure the card is valid to be played before we remove it from the hand.
                    }
                }
            }

            System.out.println("\nPress Enter to end your turn...");
            scanner.nextLine();
        }
    }

    public void handleCard(Card card){
        switch (card.getType()){
            case SKIP:
                currentPlayer = players.get(Math.abs(currentPlayer.getTurn() +2*direction) % playerCount);
                break;
            case REVERSE:
                direction *= -1;
                currentPlayer = players.get(Math.abs(currentPlayer.getTurn() + direction) % playerCount);
                break;
            case DRAW_TWO: {
                // Find the next player who must draw two cards
                int nextPlayerIndex = Math.floorMod(currentPlayer.getTurn() + direction, playerCount);

                Player nextPlayer = players.get(nextPlayerIndex);

                // Draw two cards
                nextPlayer.addCardToHand(deck.drawCard());
                nextPlayer.addCardToHand(deck.drawCard());

                // Skip the next players turn and gives turn to player who is allowed
                int followingPlayerIndex = Math.floorMod(nextPlayerIndex + direction, playerCount);
                currentPlayer = players.get(followingPlayerIndex);

//                currentPlayer = players.get(Math.abs(currentPlayer.getTurn() + direction)% playerCount);
//                currentPlayer.addCardToHand(deck.drawCard());
//                currentPlayer.addCardToHand(deck.drawCard());
                break;
            }
            case WILD:
                currentPlayer = players.get(Math.abs(currentPlayer.getTurn() + direction) % playerCount);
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
            case WILD_DRAW_FOUR: {
                System.out.println("Choose a colour for the wild card (R, Y, G, B): ");

                while (true) {
                    String colourInput = scanner.nextLine().toUpperCase();
                    if (colourInput.equals("R") || colourInput.equals("Y") || colourInput.equals("G") || colourInput.equals("B")) {
                        card.setColour(colourInput.equals("R") ? Card.Colour.RED : colourInput.equals("Y") ? Card.Colour.YELLOW : colourInput.equals("G") ? Card.Colour.GREEN : Card.Colour.BLUE);
                        break;
                    } else {
                        System.out.println("Invalid input. Please enter R, Y, G, or B: ");
                    }
                }

                // Find the player who must draw four cards
                int nextPlayerIndex = Math.floorMod(currentPlayer.getTurn() + direction, playerCount);

                Player nextPlayer = players.get(nextPlayerIndex);

                //currentPlayer = players.get(Math.abs(currentPlayer.getTurn() + direction) % playerCount);
                nextPlayer.addCardToHand(deck.drawCard());
                nextPlayer.addCardToHand(deck.drawCard());
                nextPlayer.addCardToHand(deck.drawCard());
                nextPlayer.addCardToHand(deck.drawCard());

                int followingPlayerIndex = Math.floorMod(nextPlayerIndex + direction, playerCount);

                currentPlayer = players.get(followingPlayerIndex);
                break;
            }
            case NUMBER:
                currentPlayer = players.get(Math.abs(currentPlayer.getTurn() + direction) % playerCount);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + card.getType());
        }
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