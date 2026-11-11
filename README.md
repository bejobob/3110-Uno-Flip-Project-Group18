UNO Card Game - SYSC 3110

############ Project summary: ############

This project is a Java implementation of the classic version of the card game UNO.

The game allows multiple players to play UNO at the same time, using a standard deck. Players take turns matching cards by colour, or number/symbol while using special action cards to affect gameplay.
The objective of the game is to be the first player to get rid of all of their cards, with an added rule of declaring UNO once a player has only 1 card left.

The project focuses on object-oriented programming principles, including classes, object interaction, encapsulation, and modular design. 
It also uses JUnit tests to verify the functionality of the individual components, making trouble shooting and modulation much easier.


############ Game Features: ############

The current (Milestone 1) implementation includes:
  -Player creation and hand management
  -A standard UNO deck containing 108 cards (Including duplicates)
  -Card colours: Red, Green, Yellow, Blue
  -Number cards from 0 to 9
  -Special action cards:
    -Skip: Skips next player's turn  
    -Reverse: Reverses rotation of players turns
    -Draw Two: Forces the next player to draw two cards and skips turn
    -Wild: Allows the player to set the next cards colour, from any previous colour
    -Wild Draw Four: Allows the player to choose the next cards colour and forces the next player to draw four cards, skipping their turn
  -Card matching: by colour, number, or type
  -Drawing cards when a player cannot or chooses not to play
  -Discard pile management and deck reshuffling
  -Detection of when a player has emptied their hand


############ How to play: ############

The objective of the game is to get rid of every card in your hand, first.

Starting the game:
  1. Start program
  2. Enter player names
  3. Cards are dealt
  4. Starting card is placed
  5. Turn begins!

Taking a turn:
Each turn, you are shown the top card of the discard pile, and your hand, there are 2 actions available:
  1. Enter "uno" if you will have 1 card left after playing.
  2. Play a card (By entering its index)
  3. Draw a card (By entering "0")

Only valid cards can be played, and to be valid a card must match the top card's colour or number/symbol. Unless you're playing a Wild card, which can be played on any card.

The game is over once a player has completed the objective!


############ Project Structure/Design Decisions: ############

The project uses Java objects, enums, and collection data structures to represent and manage the different components of UNO. 
The choices were made to make card management flexible, simplify common game operations, and keep the implementation modular.

------Card Class------

The Card class represents an individual UNO card. Each card stores its colour, type, and numerical value where applicable.
The class uses Java enums to represent card colours and types. Enums restrict these properties to a predefined set of valid values, rather than relying on strings or arbitrary numbers. 
For example, a card's colour must be one of Red, Green, Blue, Yellow, or Wild.

Relevant operations include:
  -Getters: Retrieve the card's colour, type, and number.
  -setColour(): Changes the colour of a Wild card after a player selects a colour.
  -toString(): Returns a readable representation of the card for display.
  -equals(): Compares two cards based on their attributes rather than whether they are the exact same object.
  -isPlayableOn(): Determines whether a card can legally be played on top of another card by comparing their colours, numbers, or types.

Using a separate object for every card allows each card to maintain its own attributes and behaviour. It also keeps card-related logic inside the Card class instead of spreading it throughout the game.

------Deck Class------

The Deck class uses two List<Card> collections to manage cards:
cardsInDeck: Stores all cards currently available to be drawn.
discardedCards: Stores cards that have already been played.
A list was chosen because the number of cards in each collection changes throughout the game. Cards are frequently added, removed, shuffled, and transferred between collections. 
A fixed-size array would require additional management whenever the number of cards changed.

Relevant operations include:
-add(): Adds cards to the deck or discard pile.
-remove(): Removes a card when it is drawn or transferred.
-shuffle(): Randomizes the order of cards in the deck.
-drawCard(): Removes and returns a card from the available deck.
-discardCard(): Adds a played card to the discard pile.
-reshuffleDeck(): Returns eligible discarded cards to the deck and shuffles them.
-getSize(): Returns the number of cards remaining in the draw deck.

The use of two separate lists makes it easy to distinguish between cards available to draw and cards that have already been played.
When the draw deck becomes empty, the discard pile can be recycled into the deck. 
The top discard card is preserved so that the current game state is not lost, while the other discarded cards are shuffled back into the draw pile.

------Player Class------

The Player class represents an individual player and uses a List<Card> collection to store their hand.

Each player maintains:
  -Their name.
  -Their position in the turn order.
  -Their current hand of cards.

A list is appropriate for a player's hand because the number of cards is not fixed. Players gain cards when drawing and lose cards when playing them. 
The list also provides convenient index-based access, which allows players to select cards through the console interface.

Relevant operations include:
  -addCardToHand(): Adds a drawn card to the player's hand.
  -playCard(index): Removes and returns the card at the selected index.
  -getHand(): Provides access to the player's current hand.
  -printHand(): Displays the player's cards.
  -getName(): Returns the player's name.
  -getTurn(): Returns the player's turn-order value.

Using a separate list for each player keeps their cards independent from the draw and discard piles. 
It also makes it straightforward to determine whether a player has emptied their hand.

------Table Class------

The Table class coordinates the overall game and connects the other classes together.
It is responsible for:
  -Initializing players and dealing cards.
  -Managing the current game state.
  -Controlling the order and direction of turns.
  -Managing card placement.
  -Checking whether cards can legally be played.
  -Applying special-card effects.
  -Detecting when a player has emptied their hand.

The class uses collections to manage groups of players and cards, while the Player, Deck, and Card classes manage their own individual responsibilities.

------Overall Design Rationale------

The project uses object-oriented design to separate responsibilities between the main components.
  -Encapsulation: Each class manages its own data and provides methods for interacting with it.
  -Modularity: Cards, decks, players, and game management are implemented separately.  
  -Reusability: Card and player objects can be created and used throughout the game.
  -Maintainability: Changes to card behaviour or deck operations can be made without rewriting the entire game.
  -Testability: Separating the main components allows individual classes and methods to be tested independently using JUnit.


############ Development and Contributions: ############

This project was made by a team of four members:
Noah Bruce (101352106)
Sy Justin (101265596)
Benjamin Kealy (101339153)
Jayden Lin (101342813)

A brief lists of their contributions are as follows:
  -Noah: Development, README file, test files
  -Justin: Development, Table.java, debugging, testing handleCard functionalities
  -Benjamin: Development, initialized starting code files, made sequence diagrams, Player.java
  -Jayden: Development, made UML diagram, Deck.java and Table.java, tried their best

As of now, there are no known issues with the project except:
  -The test case equalCardsAreEqualAndHaveSameHashIndependentOfIdentity() does not pass consistently
    -This test verifies that two equal cards have the same hash independent of identity, and no corresponding gameplay issue has been identified.
  

Deliverables include:
  -4 java files managing the project
  -4 test files
  -UML diagrams
  -README (The one you're reading right now)
  -Sequence diagrams



  
