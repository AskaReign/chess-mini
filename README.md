# Chess Mini

<p>
  <a href="https://dev.java/"><img src="https://cdn.jsdelivr.net/gh/devicons/devicon@v2.16.0/icons/java/java-original.svg" height="36" alt="Java logo"></a>
  <img src="https://img.shields.io/badge/Java-17%2B-27658D" height="22" alt="Java 17 or newer">
  <img src="https://img.shields.io/badge/UI-Swing%20%2B%20AWT-496D47" height="22" alt="User interface: Swing and AWT">
</p>

Play chess with a friend on the same computer, either on a Swing board or in the terminal. Both interfaces use the same Java rules engine: a move that leaves your king in check is rejected in either interface, without changing the board or costing you a turn.
</br>
![Chess Mini board with the white pawn on e2 selected and its legal moves to e3 and e4 highlighted](assets/chess-board.JPG)

## Quick start

Install a **JDK 17 or newer**. Check that `javac -version` and `java -version` both report 17 or newer. No external libraries, Maven, or Gradle are required.

From the project root (the folder containing `src` and `test`), compile once:

```sh
javac -encoding UTF-8 --release 17 -d out src/Chess.java src/ChessGui.java src/Main.java test/ChessTest.java
```

Launch the graphical board:

```sh
java -cp out ChessGui
```

Click the white pawn on **e2** to highlight its legal destinations, then click **e4** to move it. White and Black take turns at the same board. To castle, select the king and click its destination. When a pawn reaches the last rank, choose its promotion piece. **Undo** takes back the most recent player's move; **New game** resets the board.

## Play in the terminal

```sh
java -cp out Main
```

Enter an origin square followed by a destination square and press Enter. For example, `e2e4` moves the pawn from e2 to e4, `e1g1` castles White kingside when legal, and `a7a8n` promotes a pawn to a knight. Promotion choices are `q`, `r`, `b`, and `n`. Uppercase pieces are White, lowercase pieces are Black, and `.` marks an empty square.

| Command | Action |
| --- | --- |
| `moves` | List legal moves for the current player. |
| `undo` | Restore the position before the last move. |
| `quit` | Exit the game. |

## How the rules engine works

[`Chess.java`](src/Chess.java) owns the position: the board, whose turn it is, castling rights, and the en passant target. It checks how a piece moves, applies the candidate move to a copy of the board, and checks whether the moving side's king is attacked. Only then does it commit the move. This matters for a pinned piece: a bishop may have a clear diagonal, but moving along it is illegal if doing so exposes its king. Undo restores the previous position, not just the piece that moved.

[`ChessGui.java`](src/ChessGui.java) handles mouse input and rendering; [`Main.java`](src/Main.java) handles terminal input and output. Neither interface needs its own castling or capture logic.

## Tests

After compiling, run the dependency-free [test suite](test/ChessTest.java):

```sh
java -cp out ChessTest
```

Expected success message: `All chess tests passed.` The suite checks illegal moves, castling, en passant, underpromotion, undo, Fool's Mate, and stalemate. It also counts legal continuations from the starting position: after three half-moves (White, Black, White), the expected count is **8,902**.

## Scope

The game detects check, checkmate, and stalemate. It does not adjudicate repetition, fifty- or seventy-five-move draws, dead positions, or draws by agreement. It is a local two-player game with no computer opponent, clock, or network play.
