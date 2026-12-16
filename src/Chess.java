import game.Setup;
import ui.GamePanel;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;

public final class Chess {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			JFrame window = new JFrame("Шахматы");
			window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			window.setContentPane(new GamePanel(Setup.standard()));
			window.pack();
			window.setMinimumSize(new Dimension(520, 620));
			int height = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height;
			if (window.getHeight() > height) window.setSize(height - 155, height - 20);
			window.setLocationRelativeTo(null);
			window.setVisible(true);
		});
	}
}
