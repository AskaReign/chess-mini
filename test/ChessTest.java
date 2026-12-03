public final class ChessTest {
    private static void expect(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void play(Chess g, String sequence) {
        for (String m : sequence.split(" ")) expect(g.play(m), "Rejected " + m);
    }
    private static long perft(Chess g, int depth) {
        if (depth == 0) return 1;
        long total = 0;
        for (String m : g.legalMoves()) {
            expect(g.play(m), m);
            total += perft(g, depth - 1);
            expect(g.undo(), "Undo failed");
        }
        return total;
    }
    public static void main(String[] args) {
        Chess g = new Chess();
        expect(!g.play("a1a4") && !g.play("a7a6") && !g.play("e2e4q"), "Invalid move accepted");
        expect(!g.undo() && g.turn() == Chess.Color.WHITE, "Rejected move changed state");
        expect(perft(g, 3) == 8902, "Wrong count of legal three-ply continuations");
        play(g, "f2f3 e7e5 g2g4 d8h4");
        expect(g.status() == Chess.Status.CHECKMATE, "Missed Fool's Mate");
        g = new Chess();
        play(g, "e2e4 a7a6 e4e5 d7d5 e5d6");
        expect(g.pieceAt("d5") == '.' && g.pieceAt("d6") == 'P', "En passant capture");
        expect(g.undo() && g.pieceAt("d5") == 'p' && g.legalMoves().contains("e5d6"), "Undo en passant");
        play(g, "h2h3 a6a5");
        expect(!g.play("e5d6"), "Expired en passant");
        g = new Chess();
        play(g, "e2e4 e7e5 g1f3 b8c6 f1e2 g8f6 e1g1");
        expect(g.pieceAt("f1") == 'R' && g.pieceAt("g1") == 'K', "Castling placement");
        expect(g.undo() && g.play("e1g1"), "Undo castling rights");
        g = new Chess();
        play(g, "a2a4 h7h5 a4a5 h5h4 a5a6 h4h3 a6b7 h3g2");
        expect(!g.play("b7a8"), "Promotion choice required");
        play(g, "b7a8n");
        expect(g.pieceAt("a8") == 'N', "Underpromotion");
        g = new Chess();
        play(g, "e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 h2h4 a6h6 a5c7 f7f6 c7d7 e8f7 d7b7 d8d3 b7b8 d3h7 b8c8 f7g6");
        play(g, "c8e6");
        expect(g.status() == Chess.Status.STALEMATE, "Missed stalemate");
        System.out.println("All chess tests passed.");
    }
}
