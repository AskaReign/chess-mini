# Chess Mini

A two-player terminal chess game and a UI-independent rules engine. Requires JDK 17 or newer; no libraries or build tool needed.

## Run

From this directory:

```sh
javac -d out src/Chess.java src/Main.java test/ChessTest.java
java -cp out ChessTest
java -cp out Main
```

White plays first. Enter `e2e4` to move the piece on e2 to e4. Enter `moves` for all legal moves, `undo` to take back one ply, or `quit`. Castle by moving the king two squares (for example `e1g1`). For promotion append `q`, `r`, `b`, or `n`, as in `a7a8n`. Uppercase pieces are White. A dot is an empty square.

## Engine

`Chess` owns the position, side to move, castling rights, en passant target, and undo history. The same validation is used to play moves and generate the legal move list: check movement and occupancy, apply the full move on a copy, and reject it if the moving king is attacked. A rejected move never changes the game. `Main` handles all input and display.

For a future GUI, read squares with `pieceAt("e4")`, submit input with `play("e2e4")`, and refresh from `turn()`, `status()`, and `legalMoves()`. `undo()` restores the entire previous position.

## Scope

Includes captures, blocked paths, king safety, castling, en passant, promotion and underpromotion, checkmate, and stalemate. Does not adjudicate repetition, the fifty/seventy-five-move rules, dead positions, timeouts, or draws by agreement. No AI, networking, or algebraic-notation parser.

## Tests

`ChessTest` is a dependency-free regression runner. It checks the opening move-tree count at three plies (8,902), illegal moves, special moves, undo, Fool's Mate, and stalemate.
