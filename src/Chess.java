import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/** Standard chess movement on an 8x8 board. Square 0 is a1; square 63 is h8. */
public final class Chess {
    public enum Status { PLAYING, CHECK, CHECKMATE, STALEMATE }
    public enum Color { WHITE, BLACK }

    private static final String BACK = "RNBQKBNR";
    private static final int WK = 1, WQ = 2, BK = 4, BQ = 8;
    private static final char EMPTY = '.';

    // Each accepted move gets a fresh array. Never modify an older position.
    private record Position(char[] board, boolean white, int rights, int ep) {}
    private record Move(int from, int to, char promotion) {
        String notation() {
            return name(from) + name(to) + (promotion == EMPTY ? "" : String.valueOf(promotion));
        }
    }

    private Position position;
    private final Deque<Position> history = new ArrayDeque<>();

    public Chess() {
        char[] board = (BACK + "PPPPPPPP" + ".".repeat(32) + "pppppppp" + BACK.toLowerCase(Locale.ROOT)).toCharArray();
        position = new Position(board, true, WK | WQ | BK | BQ, -1);
    }

    public Color turn() { return position.white ? Color.WHITE : Color.BLACK; }

    public char pieceAt(String square) {
        if (square == null || !square.matches("[a-h][1-8]")) throw new IllegalArgumentException("Expected a1 through h8");
        return position.board[index(square, 0)];
    }

    public boolean inCheck() { return kingAttacked(position.board, position.white); }

    public Status status() {
        boolean check = inCheck();
        if (legalMoves().isEmpty()) return check ? Status.CHECKMATE : Status.STALEMATE;
        return check ? Status.CHECK : Status.PLAYING;
    }

    /** Coordinate notation, e.g. e2e4, e1g1 (castle), or a7a8n (promote). */
    public boolean play(String text) {
        if (text == null) return false;
        text = text.strip().toLowerCase(Locale.ROOT);
        if (!text.matches("[a-h][1-8][a-h][1-8][qrbn]?")) return false;
        Move move = new Move(index(text, 0), index(text, 2), text.length() == 5 ? text.charAt(4) : EMPTY);
        Position next = after(position, move);
        if (next == null) return false;
        history.push(position);
        position = next;
        return true;
    }

    public boolean undo() {
        if (history.isEmpty()) return false;
        position = history.pop();
        return true;
    }

    public List<String> legalMoves() {
        List<String> result = new ArrayList<>();
        for (int from = 0; from < 64; from++) {
            char p = position.board[from];
            if (p == EMPTY || white(p) != position.white) continue;
            for (int to = 0; to < 64; to++) {
                String choices = type(p) == 'p' && (to / 8 == 0 || to / 8 == 7) ? "qrbn" : ".";
                for (int i = 0; i < choices.length(); i++) {
                    Move m = new Move(from, to, choices.charAt(i));
                    if (after(position, m) != null) result.add(m.notation());
                }
            }
        }
        return List.copyOf(result);
    }

    private static int index(String s, int offset) {
        return s.charAt(offset) - 'a' + 8 * (s.charAt(offset + 1) - '1');
    }
    private static String name(int square) { return "" + (char) ('a' + square % 8) + (1 + square / 8); }
    private static boolean white(char p) { return Character.isUpperCase(p); }
    private static char type(char p) { return Character.toLowerCase(p); }

    /** Attack geometry ignores pins and does not confuse pawn pushes with attacks. */
    private static boolean attacks(char[] b, int from, int to) {
        if (from == to) return false;
        int dx = to % 8 - from % 8, dy = to / 8 - from / 8;
        int x = Math.abs(dx), y = Math.abs(dy);
        switch (type(b[from])) {
            case 'p': return x == 1 && dy == (white(b[from]) ? 1 : -1);
            case 'n': return x * y == 2;
            case 'k': return Math.max(x, y) == 1;
            case 'b': if (x != y) return false; break;
            case 'r': if (x != 0 && y != 0) return false; break;
            case 'q': if (x != y && x != 0 && y != 0) return false; break;
            default: return false;
        }
        int step = Integer.signum(dx) + 8 * Integer.signum(dy);
        for (int i = from + step; i != to; i += step) if (b[i] != EMPTY) return false;
        return true;
    }

    private static boolean attacked(char[] b, int square, boolean byWhite) {
        for (int i = 0; i < 64; i++) {
            if (b[i] != EMPTY && white(b[i]) == byWhite && attacks(b, i, square)) return true;
        }
        return false;
    }

    private static boolean kingAttacked(char[] b, boolean isWhite) {
        for (int i = 0; i < 64; i++) if (b[i] == (isWhite ? 'K' : 'k')) return attacked(b, i, !isWhite);
        throw new IllegalStateException("Missing king");
    }

    private static int cornerRight(int square) {
        return switch (square) { case 0 -> WQ; case 7 -> WK; case 56 -> BQ; case 63 -> BK; default -> 0; };
    }

    /** Null means illegal. All edits are made on a copy, including special captures. */
    private static Position after(Position s, Move m) {
        int a = m.from, z = m.to;
        char[] b = s.board;
        char p = b[a], target = b[z];
        if (a == z || p == EMPTY || white(p) != s.white || (target != EMPTY && white(target) == s.white) || type(target) == 'k') return null;
        int dx = z % 8 - a % 8, dy = z / 8 - a / 8, dir = s.white ? 1 : -1;
        boolean pawn = type(p) == 'p', king = type(p) == 'k';
        boolean promotes = pawn && z / 8 == (s.white ? 7 : 0);
        if (promotes != (m.promotion != EMPTY)) return null;
        int captured = z, ep = -1, rook = -1, transit = -1;
        if (pawn) {
            if (dx == 0 && target == EMPTY) {
                if (dy == 2 * dir && a / 8 == (s.white ? 1 : 6) && b[a + dir * 8] == EMPTY) ep = a + dir * 8;
                else if (dy != dir) return null;
            } else if (Math.abs(dx) == 1 && dy == dir) {
                if (target == EMPTY) {
                    if (z != s.ep) return null;
                    captured = z - dir * 8;
                }
            } else return null;
        } else if (king && Math.abs(dx) == 2 && dy == 0) {
            int home = s.white ? 4 : 60, step = Integer.signum(dx);
            if (a != home) return null;
            rook = home + (step > 0 ? 3 : -4);
            if ((s.rights & cornerRight(rook)) == 0 || b[rook] != (s.white ? 'R' : 'r')) return null;
            for (int i = a + step; i != rook; i += step) if (b[i] != EMPTY) return null;
            if (attacked(b, a, !s.white)) return null;
            transit = a + step;
            char[] crossing = b.clone();
            crossing[a] = EMPTY;
            crossing[transit] = p;
            if (attacked(crossing, transit, !s.white)) return null;
        } else if (!attacks(b, a, z)) return null;

        char[] next = b.clone();
        next[a] = next[captured] = EMPTY;
        next[z] = promotes ? (s.white ? Character.toUpperCase(m.promotion) : m.promotion) : p;
        if (rook != -1) { next[transit] = next[rook]; next[rook] = EMPTY; }
        if (kingAttacked(next, s.white)) return null;
        int rights = s.rights & ~(cornerRight(a) | cornerRight(z));
        if (king) rights &= ~(s.white ? WK | WQ : BK | BQ);
        return new Position(next, !s.white, rights, ep);
    }
}
