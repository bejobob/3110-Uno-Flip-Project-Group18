import java.util.List;
import java.util.ArrayList;
import java.util.Scanner;


/**
 * Main class for an UNO game. This class is responsible for managing the state of the game (players, cards, turns).
 * It also manages the deck and dealing
 * @author Benjamin Kealey 101339153, Jayden Lin 101342813, Justin Sy 101265596
 * @version October 31 2026
 */

public class Table{
    private Scanner scanner;
    private List<Player> players;
    private Deck deck;
    private int playerCount;
    private int direction; // used to move on to the next player. 1 is clockwise, -1 is counter-clockwise
    private Player currentPlayer;
    String lastTurn;

    final int INITIAL_CARDS = 7;
    final int WINNING_SCORE = 500;

    boolean called_uno = false;

    //public Table(int playerCount){
    //    this(playerCount, new Scanner(System.in));
    //}

    public Table(int playerCount, Scanner scanner){
        this.playerCount = playerCount;
        this.scanner = scanner;
        players = new ArrayList<>();
        for (int i = 0; i < playerCount; i++){
            System.out.println("Enter the name for player " + (i + 1) + ":");
            String name = scanner.nextLine();
            players.add(new Player(name, i));
        }
        innit();
    }

    public void innit(){
        deck = new Deck();
        direction = 1;
        for (Player player : players){
            player.clearHand();
            for (int i = 0; i < INITIAL_CARDS; i++){
                player.addCardToHand(deck.drawCard()); // you start with 7 cards in UNO
            }
        }

//        deck.forceTopCard(Card.Type.NUMBER);

        deck.discardCard(deck.drawCard()); // place the first card on the discard pile
        currentPlayer = players.get(0); // the first player is the starting player
        if (deck.getDiscard().getFirst().getType() == Card.Type.DRAW_TWO || deck.getDiscard().getFirst().getType() == Card.Type.REVERSE || deck.getDiscard().getFirst().getType() == Card.Type.SKIP){
            handleCard(deck.getDiscard().getFirst()); // the rules state that if the first card to be turned over is an action card, it still takes effect
        }
        if (deck.getDiscard().getFirst().getType() == Card.Type.WILD){
            System.out.println("The first card is a wild card. Choose a colour for the wild card (R, Y, G, B): ");
            while (true){
                String colourInput = scanner.nextLine().toUpperCase();
                if (colourInput.equals("R") || colourInput.equals("Y") || colourInput.equals("G") || colourInput.equals("B")){
                    deck.getDiscard().getFirst().setColour(colourInput.equals("R")? Card.Colour.RED : colourInput.equals("Y")? Card.Colour.YELLOW : colourInput.equals("G")? Card.Colour.GREEN : Card.Colour.BLUE);
                    break;
                } else {
                    System.out.println("Invalid input. Please enter R, Y, G, or B: ");
                }
            }
        }
        // for if wild_draw_four comes first
        while(deck.getDiscard().getLast().getType() == Card.Type.WILD_DRAW_FOUR) {
            System.out.println("Drew a Wild Draw Four.");
            deck.discardCard(deck.drawCard());
            if (deck.getDiscard().getLast().getType() != Card.Type.WILD_DRAW_FOUR){
                deck.reshuffleDeck(deck.getDiscard());
            }
        }
        lastTurn = "";
    }

    public static void main(String[] args){
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter the number of players (2-4):");
        int playerCount = scanner.nextInt();
        scanner.nextLine(); // consume the newline before reading player names
        if (playerCount < 2 || playerCount > 4){
            System.out.println("Invalid number of players. Please enter a number between 2 and 4.");
            return;
        }
        Table table = new Table(playerCount, scanner);
        table.playGame();
    }

    public void playGame(){
        while (!isGameOver()){
            while (!isRoundOver()){
                called_uno = false;

                System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n#########################################################################\n");

                System.out.println(currentPlayer.getName().toUpperCase() + "'S TURN");
                System.out.println(lastTurn);
                System.out.println("YOUR HAND:");
                currentPlayer.printHand();
                System.out.println("\nThe top card of the discard pile is: " + deck.getDiscard().get(deck.getDiscard().size() - 1));
                System.out.println("Enter the index of the card you want to play (1-" + currentPlayer.getHand().size() + "), or 0 to draw a card:");
                int handSize = currentPlayer.getHand().size();
                while (true){
                    String input = scanner.nextLine().trim();
                    int cardIndex = -1;

                    if(input.equalsIgnoreCase("UNO")) {
                        if(handSize == 2) {
                            called_uno = true;
                            System.out.println("Called Uno!");
                        } else {
                            System.out.println("You can't call UNO with more than 2 cards!");
                        }
                        continue;
                    }

                    try {
                        cardIndex = Integer.parseInt(input);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input.");
                        continue;
                    }

                    if (cardIndex == 0){
                        drawCards(currentPlayer, 1);
                        currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));
                        break;
                    } else if (cardIndex < 1 || cardIndex > handSize){
                        System.out.println("Invalid index. Please enter a number between 1 and " + handSize + ", 0 to draw a card, or UNO to declare Uno:");
                    } else {
                        Card playedCard = currentPlayer.getHand().get(cardIndex - 1);
                        System.out.println("You played: " + playedCard);
                        lastTurn = "LAST TURN: " + currentPlayer.getName().toUpperCase() + " PLAYED " + playedCard + ".\n";

                        if (playedCard.isPlayableOn(deck.getDiscard().get(deck.getDiscard().size()-1))){
                            deck.getDiscard().add(playedCard);
                            currentPlayer.playCard(cardIndex - 1);

                            if (currentPlayer.getHand().isEmpty()){
                                System.out.println(currentPlayer.getName() + " has won the round!");
                                Player winner = currentPlayer;
                                handleCard(playedCard);
                                countPoints(winner);
                                System.out.println("Round over! Current scores:");
                                for (Player player : players){
                                    System.out.println(player.getName() + ": " + player.getPoints() + " points");
                                }
                                System.out.println("Press Enter to start the next round...");
                                scanner.nextLine();
                                innit();
                                break;
                            } else if (currentPlayer.getHand().size() == 1 && !called_uno) {
                                System.out.println(currentPlayer.getName() + " forgot to call UNO! Draw two!");
                                drawCards(currentPlayer, 2);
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
        System.out.println("Game over! Final scores:");
        for (Player player : players){
            System.out.println(player.getName() + ": " + player.getPoints() + " points");
        }
        return;
    }


    private void drawCards(Player player, int numCards) {
        for(int i = 0; i < numCards; i++) {
            Card drawnCard = deck.drawCard();
            player.addCardToHand(drawnCard);
            System.out.println(player.getName() + " drew: " + drawnCard);
        }

        lastTurn = "LAST TURN: " + player.getName().toUpperCase() + " DREW A CARD.\n";

    }

    public void handleCard(Card card){
        switch (card.getType()){
            case SKIP:
                //currentPlayer = players.get(Math.abs(currentPlayer.getTurn() +2*direction) % playerCount);

                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + 2 * direction, playerCount));
                break;
            case REVERSE:
                direction *= -1;

                // If there are only 2 players, Reverse acts as a skip
                if (playerCount == 2) {
                    break;
                }

                currentPlayer = players.get(Math.floorMod(currentPlayer.getTurn() + direction, playerCount));
                break;
            case DRAW_TWO: {
                int nextPlayerIndex = Math.floorMod(currentPlayer.getTurn() + direction, playerCount);

                Player nextPlayer = players.get(nextPlayerIndex);

                // Draw two cards
                nextPlayer.addCardToHand(deck.drawCard());
                nextPlayer.addCardToHand(deck.drawCard());

                // Skip the next players turn and gives turn to player who is allowed
                int followingPlayerIndex = Math.floorMod(nextPlayerIndex + direction, playerCount);
                currentPlayer = players.get(followingPlayerIndex);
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

                break;}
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

    public boolean isRoundOver(){
        for (Player player : players){
            if (player.getHand().isEmpty()){
                return true;
            }
        }
        return false;
    }

    public boolean isGameOver(){
        for (Player player : players){
            if (player.getPoints() >= WINNING_SCORE){
                return true;
            }
        }
        return false;
    }



    public void countPoints(Player winner){
        int points = 0;
        for (Player player : players){
            if (player != winner){
                for (Card card : player.getHand()){
                    switch (card.getType()){
                        case NUMBER:
                            points += card.getNumber();
                            break;
                        case SKIP:
                            points += 20;
                            break;
                        case REVERSE:
                            points += 20;
                            break;
                        case DRAW_TWO:
                            points += 20;
                            break;
                        case WILD:
                            points += 50;
                            break;
                        case WILD_DRAW_FOUR:
                            points += 50;
                            break;
                    }
                }
            }
        }
        winner.addPoint(points);
    }
}