import javax.swing.SwingUtilities;

import acsse.csc3a.UI.AppGUI;

public class Main {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			AppGUI app = new AppGUI();
			app.show();
		});
	}
}