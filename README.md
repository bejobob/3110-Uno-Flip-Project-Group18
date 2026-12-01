# UNO Card Game - SYSC 3110



## Project Summary

This project is a Java implementation of the classic version of the card game UNO.
The game allows multiple players to play UNO at the same time, using a standard deck. Players take turns matching cards by colour, or number/symbol while using special action cards to affect gameplay. The objective of the game is to be the first player to get rid of all of their cards, with an added rule of declaring UNO once a player has only 1 card left.
The project focuses on object-oriented programming principles, including classes, object interaction, encapsulation, and modular design. It also uses JUnit tests to verify the functionality of the individual components, making troubleshooting and modification much easier.
For Milestone 2, we are changing the game from console-based input to a graphical interface using Java Swing and a `JFrame`. We are also using the Model-View-Controller (MVC) pattern and Java Event Model so players can use the mouse to play the game.



## Game Features

The original Milestone 1 implementation includes:

- Player creation and hand management
- A standard UNO deck containing 108 cards (including duplicates)
- Card colours: Red, Green, Yellow, Blue
- Number cards from 0 to 9
- Special action cards:
  - Skip: Skips the next player's turn
  - Reverse: Reverses rotation of players' turns
  - Draw Two: Forces the next player to draw two cards and skips their turn
  - Wild: Allows the player to set the next card's colour, regardless of the previous colour
  - Wild Draw Four: Allows the player to choose the next card's colour and forces the next player to draw four cards, skipping their turn
- Card matching by colour, number, or type
- Drawing cards when a player cannot or chooses not to play
- Discard pile management and deck reshuffling
- Detection of when a player has emptied their hand

For Milestone 2, the interface adds:

- A `JFrame` displaying the current player's hand and the top card of the discard pile
- Buttons to play a card, draw a card, call UNO, and move to the next player
- A popup to select a colour when playing a Wild card
- Visual feedback when a player tries to play an invalid card
- A display for the current player, game status, and scores



## How to Play

The objective of the game is to get rid of every card in your hand first.

### Starting the Game

1. Start the program.
2. Select the number of players and enter player names, where prompted.
3. Cards are dealt.
4. A starting card is placed on the discard pile.
5. The first turn begins!

### Taking a Turn

Each turn, you are shown the top card of the discard pile and your hand. You can:

1. Call UNO if you will have 1 card left after playing.
2. Play a card by clicking on it.
3. Draw a card using the Draw Card button.
4. Use Next Player to continue after your turn.

Only valid cards can be played. A card must match the top card's colour or number/symbol, unless you're playing a Wild card. When a Wild card is played, you can choose a colour from the popup.
The game is over once a player has completed the objective!



## Project Structure / Design Decisions

The project uses Java objects, enums, and collection data structures to represent and manage the different components of UNO. The choices were made to make card management flexible, simplify common game operations, and keep the implementation modular.

### Card Class

The `Card` class represents an individual UNO card. Each card stores its colour, type, and numerical value where applicable. It uses Java enums to represent card colours and types, which restricts these properties to predefined valid values rather than arbitrary strings or numbers.
Relevant operations include `getColour()`, `getType()`, `getNumber()`, `setColour()`, `toString()`, `equals()`, and `isPlayableOn()`. Using a separate object for every card keeps card-related logic inside the `Card` class instead of spreading it throughout the game.

### Deck Class

The `Deck` class uses two `List<Card>` collections: `cardsInDeck` for cards available to draw, and `discardedCards` for cards that have already been played.
Lists were chosen because the number of cards changes throughout the game. Relevant operations include adding and removing cards, `drawCard()`, `discardCard()`, `shuffle()`, `reshuffleDeck()`, and `getSize()`. When the draw deck becomes empty, the other discarded cards can be shuffled back into the deck while keeping the top discard card in place.

### Player Class

The `Player` class represents an individual player and uses a `List<Card>` to store their hand. Each player maintains their name, position in the turn order, and current cards.
A list is useful because players gain cards when drawing and lose cards when playing them. It also allows cards to be selected by index. Relevant operations include `addCardToHand()`, `playCard(index)`, `getHand()`, `printHand()`, `getName()`, and `getTurn()`.

### Table Class

The `Table` class coordinates the overall game and connects the other classes together. It handles player setup, dealing cards, the turn order, card placement, special card effects, scoring, and game-ending conditions.
For Milestone 2, the game logic needs to work with the controller rather than relying on console input. This allows the GUI to send player actions to the game without putting all of the game rules inside the frame.

### GUI, MVC, and Java Event Model

Milestone 2 adds the View and Controller to the existing game Model:

- Model: `Card`, `Deck`, `Player`, and `Table` manage the cards, players, and game logic.
- View: `UnoFrame` displays the game using Swing buttons, panels, labels, and popups. `UnoView` provides the view update interface.
- Controller: `UnoController` handles button clicks and communicates with the model.

The Java Event Model uses `ActionListener` and `ActionEvent` to respond to mouse clicks. For example, card buttons use commands such as `PLAY 0`, `PLAY 1`, etc., while the other buttons use `DRAW`, `UNO`, and `NEXT`. After the game state changes, the view needs to update so that the cards, current player, and scores stay consistent.
This separation keeps the project modular and makes troubleshooting and testing much easier.

### Changes From Milestone 1

The main card and player lists are still useful, so we did not need to replace them just because we added a GUI. The main data structure change is that the frame now keeps a list of `JButton` objects to display the cards in a player's hand. Each button is connected to a card index and sends an action to the controller when clicked.
The UML class diagram also needs to show the new `UnoFrame`, `UnoController`, and `UnoView` components, along with their fields, methods, interfaces, and relationships to the existing model. This reflects the change from the original game logic to the MVC design.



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

- Noah: Implemented AI players' interactions in GUI, UI design choices, AI player behaviour (Random)
- Benjamin: Wrote and implemented AI players and StrategyOne
- Justin: Helped fix Java Event Model, Improved GUI cancellation handling, Debugged UNO Flip and AI functionality, created JUnit tests for UNO Flip and AI Players 
- Jayden: 

## Known Issues and Failing Tests
There are no known issues at the moment or failing tests

## Deliverables

The Milestone 3 submission includes:

- Java files for the game logic, GUI, controller, AI players, strategies and supporting interfaces
- JUnit test files
- UML class diagram
- Sequence diagrams
- README (the one you're reading right now)
- Runnable `.jar` file containing the application, Java source files, and JUnit test source files
