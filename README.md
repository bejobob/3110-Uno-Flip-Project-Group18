# UNO Card Game - SYSC 3110



## Project Summary

This project is a Java implementation of the UNO Flip version of the card game UNO.
The game allows multiple players to play UNO at the same time, using a deck of double-sided cards. Players take turns matching cards by colour, or number/symbol while using special action cards to affect gameplay. The objective of the game is to be the first player to get rid of all of their cards, with an added rule of declaring UNO once a player has only 1 card left.
The project focuses on object-oriented programming principles, including classes, object interaction, encapsulation, and modular design. It also uses JUnit tests to verify the functionality of the individual components, making troubleshooting and modification much easier.
For Milestone 2, we changed the game from console-based input to a graphical interface using Java Swing and a `JFrame`. We also use the Model-View-Controller (MVC) pattern and Java Event Model so players can use the mouse to play the game.



For Milestone 4, we added replay functionality, multilevel undo and redo, and the ability to save and loaded games using Java serialization and deserialization.

## Game Features

The current Milestone 4 implementation includes:

- Player creation and hand management for 2-4 human and AI players combined
- Double-sided UNO Flip cards with light and dark faces
- Light side colours: Red, Green, Yellow, Blue
- Dark side colours: Teal, Purple, Pink, Orange
- Number cards and special action cards:
  - Skip: Skips the next player's turn
  - Reverse: Reverses rotation of players' turns
  - Draw One: Forces the next player to draw one card and skips their turn
  - Wild: Allows the player to choose the next card's colour
  - Wild Draw Two: Allows the player to choose a colour and forces the next player to draw two cards, skipping their turn
  - Flip: Flips the deck, discard pile and all players' hands to the opposite side
  - Draw Five: Forces the next player to draw five cards and skips their turn
  - Skip Everyone: Skips all other players, allowing the current player to play again
  - Wild Draw Colour: Allows the player to choose a dark side colour and forces the next player to draw until they receive a card of that colour, skipping their turn
- Card matching by colour, number, or type
- Drawing cards when a player cannot or chooses not to play
- Discard pile management and deck reshuffling
- Detection of when a player has emptied their hand, and scoring at the end of each round
- AI players using Priority or Random strategies
- Replay functionality for starting new rounds and games
- Multilevel undo and redo of player moves
- Saving and loading game states using Java serialization

The graphical interface includes:

- A `JFrame` displaying the current player's hand and the top card of the discard pile
- Buttons to play a card, draw a card, call UNO, and start the next round
- A popup to select a colour when playing a Wild card
- Visual feedback when a player tries to play an invalid card
- A display for the current player, game status, and scores
- AI move popups and a dark mode option
- Undo and redo controls for restoring previous game states
- Options to save, load, and start a new game



## How to Play

For a more detailed view of how to play, please see `User manual.pdf` in the `MS4` folder.

The objective of the game is to get rid of every card in your hand first.

### Starting the Game

1. Start the program.
2. Select the number of human and AI players, and select a strategy for each AI player.
3. Cards are dealt.
4. A starting card is placed on the discard pile.
5. The first turn begins!

### Taking a Turn

Each turn, you are shown the top card of the discard pile and your hand. You can:

1. Call UNO if you will have 1 card left after playing.
2. Play a card by clicking on it.
3. Draw a card using the Draw Card button.

Turns advance automatically after a card is played or drawn.

Only valid cards can be played. A card must match the top card's colour or number/symbol, unless you're playing a Wild card. When a Wild card is played, you can choose a colour from the popup.
A round is over once a player has emptied their hand. The winner receives points based on the cards remaining in the other players’ hands. Use Next Round to continue until a player reaches 500 points.


### Replay, Undo/Redo, and Save/Load
- Next round: starts another round while preserving player scores
- New game: starts a fresh game with all player scores reset
- Undo: restores the previous game state
- Redo: restores the previously undone game state
- Save game: saves the current game to a file
- Load game: restores a previously saved game

Players are able to undo and redo multiple moves in succession. Making a new move after undoing clears the redo history.



## Project Structure / Design Decisions

The project uses Java objects, enums, and collection data structures to represent and manage the different components of UNO. The choices were made to make card management flexible, simplify common game operations, and keep the implementation modular.

### Card Class

The `Card` class represents an individual UNO card. Each card now stores two `Face` objects, one for the light side and one for the dark side. Each face stores its colour, type, and numerical value where applicable. Java enums restrict these properties to predefined valid values rather than arbitrary strings or numbers. The active face determines which attributes are used during gameplay.
Relevant operations include `getColour()`, `getType()`, `getNumber()`, `setColour()`, `toString()`, `equals()`, and `isPlayableOn()`. Using a separate object for every card keeps card-related logic inside the `Card` class instead of spreading it throughout the game.

### Face Class

The `Face` class represents one side of a card and uses enums for its colour and type. Card types also store point values and offensive scores, which are used for scoring and AI decisions.

### Deck Class

The `Deck` class uses two `List<Card>` collections: `cardsInDeck` for cards available to draw, and `discardedCards` for cards that have already been played.
Lists were chosen because the number of cards changes throughout the game. Relevant operations include adding and removing cards, `drawCard()`, `discardCard()`, `shuffle()`, `reshuffleDeck()`, and `getSize()`. When the draw deck becomes empty, the other discarded cards can be shuffled back into the deck while keeping the top discard card in place.

### Player Class

The `Player` class represents an individual player and uses a `List<Card>` to store their hand. Each player maintains their name, position in the turn order, and current cards.
A list is useful because players gain cards when drawing and lose cards when playing them. It also allows cards to be selected by index. Relevant operations include `addCardToHand()`, `playCard(index)`, `getHand()`, `printHand()`, `getName()`, and `getTurn()`.

### Table Class

The `Table` class coordinates the overall game and connects the other classes together. It handles player setup, dealing cards, the turn order, card placement, special card effects, scoring, and game-ending conditions.
The game logic works with the controller rather than relying on console input. It also manages flipping the cards, AI turns, and the new action card effects. This allows the GUI to send player actions to the game without putting all of the game rules inside the frame.

### AI Player and Strategy Classes

The `AIPlayer` class extends `Player` and uses a `Strategy` object to decide which card to play. Both strategies check the cards in the AI player’s hand against the top card of the discard pile using `isPlayableOn()`. If there are no playable cards, the AI draws a card.

- Priority (`StrategyOne`): If the next player has fewer than 3 cards, the AI chooses a playable card with the highest offensive score. Otherwise, it chooses a playable card with the highest card type point value.
- Random (`RandomStrategy`): Randomly selects one of the playable cards in the AI player’s hand.

The strategy returns the index of the selected card, and the Table handles the move using the same card placement logic as human players. The AI calls UNO when playing from a hand of two cards and chooses a colour for Wild cards based on the colours in its hand. A popup displays the AI’s move before gameplay continues.

### GUI, MVC, and Java Event Model

Milestone 2 adds the View and Controller to the existing game Model:

- Model: `Card`, `Deck`, `Player`, and `Table` manage the cards, players, and game logic.
- View: `UnoFrame` displays the game using Swing buttons, panels, labels, and popups. `UnoView` provides the view update interface.
- Controller: `UnoController` handles button clicks and communicates with the model.

The Java Event Model uses `ActionListener` and `ActionEvent` to respond to mouse clicks. For example, card buttons use commands such as `PLAY 0`, `PLAY 1`, etc., while the other buttons use `DRAW`, `UNO`, and `NEXT` (for the next round). For Milestone 3, we also added `UnoEvent`, which extends `EventObject` and passes the current game state from the Table to its registered `UnoView` listeners. `UnoView` extends `EventListener`. This allows the view to update the cards, current player, scores, and flipped state when the model changes.
This separation keeps the project modular and makes troubleshooting and testing much easier.

### Changes From Milestone 1

The main card and player lists are still useful, so we did not need to replace them just because we added a GUI. The main data structure change is that the frame now keeps a list of `JButton` objects to display the cards in a player's hand. Each button is connected to a card index and sends an action to the controller when clicked.
The UML class diagram also needs to show the new `UnoFrame`, `UnoController`, and `UnoView` components, along with their fields, methods, interfaces, and relationships to the existing model. This reflects the change from the original game logic to the MVC design.

### Changes From Milestone 2

The main card and player lists are still used. We changed the Card class to store two Face objects instead of a single set of card attributes, allowing cards to be flipped without replacing the lists or creating new cards. The player list can now contain both Player and AIPlayer objects, and each AIPlayer has its own Strategy object. This allows us to add different AI strategies without changing the main game logic.

The UML diagram was updated to include Face, AIPlayer, Strategy, StrategyOne, RandomStrategy, and UnoEvent, along with their relationships to the existing classes. These changes reflect the addition of UNO Flip, AI players, and the updated Java Event Model.


### Changes from Milestone 3
For this milestone, we added two Deque<String> collections using ArrayDeque to store game states for undo and redo functionality. Also, in order to restore the most recent game states, we used stacks as they retrieve the most recently added item. Furthermore, we added GameTextConverter to convert and restore game states and implemented Serializable in the relevant classes to allow games to be saved and loaded.

The changes to the UML class diagram includes the addition of GameTextConverter, the undo and redo stacks, the Serializable interface, and additional helper methods in UnoController and UnoFrame. These changes were made to support replay, undo/redo, and save/load functionalities while maintaining the existing MVC structure.


### Changes from Milestone 4
Selected Feature: Winner Celebration

A winner celebration was implemented to enhance the gameplay experience when a player wins a round or the overall game. A popup displays a congratulatory message with celebration emojis, the winner player and their score. There is also animated text colour changes to further enhance and emphasize the players victory.

Different messages are displayed depending on whether the player wins a round or the overall game.

This feature is implemented in UnoFrame.java within the showWinnerCelebration() method. Java Swing components including JPanel, JLabel, GridLayout, and JOptionPane are used to display the popup. A Swing Timer is also used to animate the celebration text. And Segeo UI emojis are used to display the emojis.

The method inside handleStatusUpdate() is called when a winner is detected. The animation stops when the popup is closed.


## Development and Contributions

This project was made by a team of four members:

- Noah Bruce (101352106)
- Sy Justin (101265596)
- Benjamin Kealy (101339153)
- Jayden Lin (101342813)


A brief lists of their contributions are as follows:

### Milestone 1

- Noah: Development, README file, test files
- Justin: Development, Table.java, debugging, testing handleCard functionalities
- Benjamin: Development, initialized starting code files, made sequence diagrams, Player.java
- Jayden: Development, made UML diagram, Deck.java and Table.java, tried their best

### Milestone 2

- Noah: UnoFrame file, README file, GuiTest file (For personal testing, not submission)
- Benjamin: Created Frame, Controller, and View files. Worked on many features. Managed most of the bugs that came from putting all the work from different group members together. Also made sure the JavaDoc was in order.
- Justin: Improved GUI, implemented button actions, integrated MVC, added some popups
- Jayden: Modified Table.java to be compatible with MVC format, created Sequence Diagrams

### Milestone 3

- Noah: Implemented AI players' interactions in GUI, UI design choices, AI player behaviour (Random), README
- Benjamin: Wrote and implemented AI players and StrategyOne
- Justin: Helped fix Java Event Model, Improved GUI cancellation handling, Debugged UNO Flip and AI functionality, created JUnit tests for UNO Flip and AI Players 
- Jayden: Rewrote the Table to be compatible with Java Event model, created Sequence Diagrams

### Milestone 4 and 5

- Noah: 
- Benjamin: Created `GameTextConverter.java` and the logic to turn a gamestate into a String and vice-versa. Helped a little on the user manual. Did some final cleanup in the files. Also made the UML diagram.
- Justin: Created JUnit tests for the new functionalities and updated ReadMe
- Jayden: Fixed some legacy JUnit tests to accomodate changes to the Card class, created Sequence Diagrams

### Milestone 5
- Noah: N/a
- Benjamin: N/a 
- Justin: Implemented Winner celebration feature with emojis and Text colour animations. Updated Readme to align with new changes
- Jayden: N/a


## Known Issues and Failing Tests
For this milestone, eight additional tests were created in GameStateTest.java to test game state restoration, undo/redo, save/load, and replay functionality. All eight tests passed. Some older milestone tests may require updates to reflect changes to the game implementation

Known issues from code review: Card and Face override equals() without overriding hashCode(). The Wild card legality check currently uses card matching and does not check the entire hand for matching-colour restrictions on Wild Draw cards. These issues should be rechecked before submission. Cancelling the load game file selection may cause an exception.

## Deliverables

The Milestone 4 and 5 submission includes:

- Java files for the game logic, GUI, controller, AI players, strategies and supporting interfaces
- JUnit test files
- UML class diagram
- Sequence diagrams
- README (the one you're reading right now)
- Runnable `.jar` file containing the application, Java source files, and JUnit test source files
- User's manual in PDF format
