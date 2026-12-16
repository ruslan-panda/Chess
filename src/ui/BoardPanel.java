package ui;

import game.Board;
import game.Cell;
import game.Move;
import game.pieces.Piece;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Consumer;

@SuppressWarnings("serial")
final class BoardPanel extends JPanel {
	private static final Color LIGHT = new Color(0xF1ECD7);
	private static final Color DARK = new Color(0x7B9E89);

	private Board board;
	private Cell selected;
	private List<Move> options = List.of();
	private boolean flipped;

	BoardPanel(Consumer<Cell> onClick) {
		setPreferredSize(new Dimension(640, 640));
		setOpaque(false);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				Rectangle area = boardArea();
				if (!area.contains(e.getPoint())) return;
				int x = (e.getX() - area.x) * 8 / area.width;
				int y = (e.getY() - area.y) * 8 / area.height;
				onClick.accept(cellAt(x, y));
			}
		});
	}

	void showPosition(Board board, Cell selected, List<Move> options) {
		this.board = board;
		this.selected = selected;
		this.options = options;
		repaint();
	}

	void flip() {
		flipped = !flipped;
		repaint();
	}

	private Rectangle boardArea() {
		int size = Math.min(getWidth(), getHeight()) / 8 * 8;
		return new Rectangle((getWidth() - size) / 2, (getHeight() - size) / 2, size, size);
	}

	// Рисование и клики используют один и тот же поворот доски.
	private Cell cellAt(int x, int y) {
		int index = y * 8 + x;
		return Cell.ALL.get(flipped ? 63 - index : index);
	}

	@Override
	protected void paintComponent(Graphics graphics) {
		super.paintComponent(graphics);
		Graphics2D g = (Graphics2D) graphics.create();
		Rectangle area = boardArea();
		int size = area.width / 8;
		g.translate(area.x, area.y);
		g.clip(new RoundRectangle2D.Double(0, 0, area.width, area.height, 22, 22));
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, size / 6)));
		Cell checked = board.checkedKing();

		for (int row = 0; row < 8; row++) {
			for (int col = 0; col < 8; col++) {
				Cell cell = cellAt(col, row);
				int x = col * size;
				int y = row * size;
				boolean light = (col + row) % 2 == 0;
				g.setColor(light ? LIGHT : DARK);
				Move last = board.last();
				if (last != null && (cell.equals(last.from()) || cell.equals(last.to()))) {
					g.setColor(light ? new Color(0xDBEC99) : new Color(0xACC96C));
				}
				if (cell.equals(selected)) g.setColor(new Color(0xF5CE71));
				if (cell.equals(checked)) g.setColor(new Color(0xEF8775));
				g.fillRect(x, y, size, size);

				g.setColor(light ? new Color(0x4C715F) : LIGHT);
				if (col == 0) g.drawString("" + (8 - cell.y()), x + 3, y + g.getFont().getSize() + 1);
				if (row == 7) {
					String file = "" + (char) ('a' + cell.x());
					g.drawString(file, x + size - g.getFontMetrics().stringWidth(file) - 3, y + size - 4);
				}

				Piece piece = board.at(cell);
				if (piece != null) new PieceIcon(piece, size).paintIcon(this, g, x, y);
				if (options.stream().anyMatch(m -> m.to().equals(cell))) {
					drawHint(g, x, y, size, piece != null);
				}
			}
		}
		g.dispose();
	}

	private void drawHint(Graphics2D g, int x, int y, int size, boolean capture) {
		g.setColor(new Color(25, 52, 48, 105));
		if (capture) {
			g.setStroke(new BasicStroke(size / 14f));
			g.drawOval(x + 4, y + 4, size - 8, size - 8);
		} else {
			g.fillOval(x + size * 3 / 8, y + size * 3 / 8, size / 4, size / 4);
		}
	}
}
