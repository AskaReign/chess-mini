import java.awt.*;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.*;

/** Desktop view for Chess. All move validation and history stay in the engine. */
public final class ChessGui {
    private static final String FILES = "abcdefgh";
    private static final String PIECES = "KQRBNPkqrbnp";
    private static final String SYMBOLS = "♔♕♖♗♘♙♚♛♜♝♞♟";
    private static final String[] NAMES = {"king", "queen", "rook", "bishop", "knight", "pawn"};
    private static final Color LIGHT = new Color(242, 229, 204), DARK = new Color(184, 154, 118);
    private static final Color SELECTED = new Color(250, 203, 90), TARGET = new Color(154, 205, 165);

    private Chess game = new Chess();
    private final JFrame frame = new JFrame("Chess Mini");
    private final JLabel status = new JLabel(" ", SwingConstants.CENTER);
    private final Map<String, JButton> squares = new LinkedHashMap<>();
    private final JButton undo = new JButton("Undo");
    private String selected;
    private List<String> moves;
    private Chess.Status state;
    private int plies;

    private ChessGui() {
        JPanel board = new JPanel(new GridLayout(9, 9));
        Font font = new Font("Dialog", Font.PLAIN, 38);
        for (int rank = 8; rank >= 1; rank--) {
            board.add(new JLabel(String.valueOf(rank), SwingConstants.CENTER));
            for (char file : FILES.toCharArray()) {
                String square = "" + file + rank;
                JButton button = new JButton();
                button.setFont(font);
                button.setMargin(new Insets(0, 0, 0, 0));
                button.setOpaque(true);
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setForeground(Color.BLACK);
                button.setPreferredSize(new Dimension(58, 58));
                button.addActionListener(e -> click(square));
                squares.put(square, button);
                board.add(button);
            }
        }
        board.add(new JLabel());
        for (char file : FILES.toCharArray()) board.add(new JLabel(String.valueOf(file), SwingConstants.CENTER));
        JPanel controls = new JPanel();
        JButton restart = new JButton("New game");
        controls.add(undo);
        controls.add(restart);
        undo.addActionListener(e -> {
            if (game.undo()) { plies--; refreshPosition(); }
        });
        restart.addActionListener(e -> {
            if (plies != 0 && JOptionPane.showConfirmDialog(frame, "Start over?", "New game",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            game = new Chess();
            plies = 0;
            refreshPosition();
        });
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        status.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        frame.add(status, BorderLayout.NORTH);
        frame.add(board, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);
        refreshPosition();

        java.io.File iconFile = new java.io.File("assets/chess-icon.jfif");
        if (iconFile.isFile()) {
            frame.setIconImage(new ImageIcon(iconFile.getAbsolutePath()).getImage());
        }

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void refreshPosition() {
        selected = null;
        moves = game.legalMoves();
        state = game.status();
        undo.setEnabled(plies > 0);
        render("");
    }

    private void click(String square) {
        if (moves.isEmpty()) return;
        char piece = game.pieceAt(square);
        if (square.equals(selected)) { selected = null; render(""); return; }
        if (piece != '.' && Character.isUpperCase(piece) == (game.turn() == Chess.Color.WHITE)) {
            selected = square;
            render("Selected " + square);
            return;
        }
        if (selected == null) { render("Select one of your pieces"); return; }
        String move = selected + square;
        if (moves.contains(move + "q")) {
            String[] options = {"Queen", "Rook", "Bishop", "Knight"};
            int choice = JOptionPane.showOptionDialog(frame, "Promote the pawn to:", "Promotion",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice < 0) return;
            move += "qrbn".charAt(choice);
        }
        if (game.play(move)) { plies++; refreshPosition(); }
        else render("Illegal move: " + move);
    }

    private void render(String hint) {
        String side = game.turn() == Chess.Color.WHITE ? "White" : "Black";
        String message = switch (state) {
            case PLAYING -> side + " to move";
            case CHECK -> side + " to move (check)";
            case CHECKMATE -> "Checkmate. " + (game.turn() == Chess.Color.WHITE ? "Black" : "White") + " wins.";
            case STALEMATE -> "Stalemate. Draw.";
        };
        status.setText(hint.isEmpty() ? message : message + "  |  " + hint);
        Set<String> targets = new HashSet<>();
        if (selected != null) for (String move : moves) {
            if (move.startsWith(selected)) targets.add(move.substring(2, 4));
        }
        squares.forEach((square, button) -> {
            char piece = game.pieceAt(square);
            int idx = PIECES.indexOf(piece);
            String text = "", description = square + ": empty";
            if (idx >= 0) {
                char glyph = SYMBOLS.charAt(idx);
                text = String.valueOf(button.getFont().canDisplay(glyph) ? glyph : piece);
                description = square + ": " + (idx < 6 ? "white " : "black ") + NAMES[idx % 6];
            }
            int parity = square.charAt(0) - 'a' + square.charAt(1) - '1';
            button.setBackground(square.equals(selected) ? SELECTED : targets.contains(square) ? TARGET : (parity % 2 == 0 ? DARK : LIGHT));
            button.setText(text);
            button.setToolTipText(description);
            button.getAccessibleContext().setAccessibleName(description);
        });
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(ChessGui::new); }
}
