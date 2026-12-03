import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        Chess game = new Chess();
        System.out.println("Chess | e2e4 to move, moves to list, undo, quit. Uppercase = White.");
        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                for (int rank = 8; rank >= 1; rank--) {
                    System.out.print(rank + "  ");
                    for (char file = 'a'; file <= 'h'; file++) System.out.print(game.pieceAt("" + file + rank) + " ");
                    System.out.println();
                }
                System.out.println("   a b c d e f g h");
                System.out.print(game.turn() + " | " + game.status() + " > ");
                if (!input.hasNextLine()) return;
                String line = input.nextLine().strip();
                if (line.equalsIgnoreCase("quit")) return;
                if (line.equalsIgnoreCase("undo")) {
                    if (!game.undo()) System.out.println("Nothing to undo.");
                } else if (line.equalsIgnoreCase("moves")) {
                    System.out.println(String.join(" ", game.legalMoves()));
                } else if (!game.play(line)) System.out.println("Illegal move. Type moves to see legal options.");
            }
        }
    }
}
