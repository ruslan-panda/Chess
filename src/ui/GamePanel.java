package ui;

import game.Board;
import game.Cell;
import game.Move;
import game.Side;
import game.pieces.Piece;
import javax.swing.*;
import java.awt.*;
import java.util.List;

@SuppressWarnings("serial")
public final class GamePanel extends JPanel {
	private static final Color BACKGROUND = new Color(0x182223);
	private static final Color SURFACE = new Color(0x2C393A);
	private static final Color ACCENT = new Color(0xC4EA92);

	private final Board initial;
	private Board board;
	private Cell selected;
	private List<Move> options = List.of();
	private boolean finished;

	private final JLabel status = new JLabel();
	private final JPanel controls = new JPanel(new GridLayout(1, 0, 10, 0));
	private final JButton undo = button("Отменить ход", SURFACE, () -> showBoard(board.previous()));
	private final JButton draw = button("Ничья", SURFACE, this::claimDraw);
	private final BoardPanel field = new BoardPanel(this::click);

	public GamePanel(Board initial) {
		super(new BorderLayout(0, 16));
		this.initial = initial;
		setBackground(BACKGROUND);
		setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));

		JPanel header = new JPanel(new BorderLayout(10, 0));
		header.setOpaque(false);
		JLabel logo = new JLabel("♞");
		logo.setFont(new Font("DejaVu Sans", Font.PLAIN, 38));
		logo.setForeground(ACCENT);
		JLabel title = new JLabel("Шахматы");
		title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
		title.setForeground(Color.WHITE);
		status.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
		header.add(logo, BorderLayout.WEST);
		header.add(title, BorderLayout.CENTER);
		header.add(status, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);
		add(field, BorderLayout.CENTER);

		controls.setOpaque(false);
		controls.add(undo);
		controls.add(button("Перевернуть", SURFACE, field::flip));
		controls.add(button("Новая партия", ACCENT, this::restart));
		add(controls, BorderLayout.SOUTH);
		showBoard(initial);
	}

	private JButton button(String text, Color color, Runnable action) {
		JButton button = new JButton(text) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D bg = (Graphics2D) g.create();
				bg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				bg.setColor(getModel().isRollover() && isEnabled() ? color.brighter() : color);
				if (getModel().isPressed()) bg.setColor(color.darker());
				bg.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
				bg.dispose();
				super.paintComponent(g);
			}
		};
		button.setContentAreaFilled(false);
		button.setBorder(BorderFactory.createEmptyBorder(14, 4, 14, 4));
		button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
		button.setForeground(color.equals(ACCENT) ? BACKGROUND : Color.WHITE);
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		button.addActionListener(e -> action.run());
		return button;
	}

	@Override
	protected void paintChildren(Graphics g) {
		Graphics2D canvas = (Graphics2D) g.create();
		canvas.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		super.paintChildren(canvas);
		canvas.dispose();
	}

	private void restart() {
		if (finished || board == initial || JOptionPane.showConfirmDialog(this,
				"Начать новую партию?", "Шахматы", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
			showBoard(initial);
		}
	}

	private void showBoard(Board position) {
		board = position;
		undo.setEnabled(board.previous() != null);
		setStatus(board.result());
	}

	private void claimDraw() {
		if (board.canClaimDraw()) {
			setStatus("Ничья по заявлению");
			return;
		}
		String[] moves = board.drawDeclarations().stream()
				.map(m -> m.from() + "–" + m.to()).toArray(String[]::new);
		Object choice = JOptionPane.showInputDialog(this, "Объявите ход для ничьей:",
				"Ничья", JOptionPane.PLAIN_MESSAGE, null, moves, moves[0]);
		if (choice != null) setStatus("Ничья · " + choice);
	}

	private void setStatus(String result) {
		finished = result != null;
		String turn = board.turn() == Side.WHITE ? "Ход белых" : "Ход чёрных";
		boolean check = board.inCheck();
		status.setText(finished ? result : (check ? "Шах!  " : "") + turn);
		status.setForeground(check && !finished ? new Color(0xFFAB91) : ACCENT);
		controls.remove(draw);
		if (!finished && (board.canClaimDraw() || !board.drawDeclarations().isEmpty())) {
			controls.add(draw, 2);
		}
		controls.revalidate();
		select(null);
	}

	private void select(Cell cell) {
		selected = cell;
		options = board.moves().stream().filter(m -> m.from().equals(cell)).toList();
		field.showPosition(board, selected, options);
	}

	private void click(Cell cell) {
		if (finished) return;
		List<Move> choices = options.stream().filter(m -> m.to().equals(cell)).toList();
		if (choices.isEmpty()) {
			Piece piece = board.at(cell);
			boolean own = piece != null && piece.side() == board.turn();
			select(own && !cell.equals(selected) ? cell : null);
			return;
		}

		int index = 0;
		if (choices.size() > 1) {
			Object[] icons = choices.stream().map(m -> new PieceIcon(m.promotion(), 48)).toArray();
			index = JOptionPane.showOptionDialog(this, "В какую фигуру превратить пешку?",
					"Превращение пешки", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
					null, icons, icons[0]);
			if (index < 0) return;
		}
		showBoard(board.play(choices.get(index)));
	}
}
