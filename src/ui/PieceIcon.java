package ui;

import game.Side;
import game.pieces.Piece;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

record PieceIcon(Piece piece, int size) implements Icon {
	private static final Map<String, ImageIcon> IMAGES = new HashMap<>();

	@Override
	public int getIconWidth() {
		return size;
	}

	@Override
	public int getIconHeight() {
		return size;
	}

	// Например, для белого коня путь будет /pieces/white/knight.png.
	private ImageIcon image() {
		String name = piece.getClass().getSimpleName();
		String path = ("/pieces/" + piece.side() + "/" + name + ".png").toLowerCase(Locale.ROOT);
		ImageIcon cached = IMAGES.get(path);
		if (cached != null && cached.getIconWidth() == size) return cached;

		URL file = PieceIcon.class.getResource(path);
		if (file == null) return null;
		ImageIcon original = new ImageIcon(file);
		if (original.getIconWidth() <= 0) return null;

		// Масштабируем только при изменении размера клетки.
		Image scaled = original.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
		ImageIcon icon = new ImageIcon(scaled);
		IMAGES.put(path, icon);
		return icon;
	}

	@Override
	public void paintIcon(Component component, Graphics graphics, int x, int y) {
		ImageIcon icon = image();
		if (icon != null) {
			icon.paintIcon(component, graphics, x, y);
			return;
		}
		Graphics2D g = (Graphics2D) graphics.create();
		g.translate(x, y);
		drawSymbol(g);
		g.dispose();
	}

	// Новая фигура работает и без своей картинки.
	private void drawSymbol(Graphics2D g) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Font font = new Font("DejaVu Sans", Font.PLAIN, size);
		Shape shape = font.createGlyphVector(g.getFontRenderContext(), piece.symbol()).getOutline();
		Rectangle2D bounds = shape.getBounds2D();
		g.translate(size / 2.0 - bounds.getCenterX(), size / 2.0 - bounds.getCenterY());
		g.setColor(new Color(0x202830));
		if (piece.side() == Side.WHITE) {
			g.setStroke(new BasicStroke(size * 0.045f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(shape);
			g.setColor(new Color(0xFFFEF5));
		}
		g.fill(shape);
	}
}
