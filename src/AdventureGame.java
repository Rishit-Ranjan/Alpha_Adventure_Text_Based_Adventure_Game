import javax.swing.SwingUtilities;

public class AdventureGame {
    public static void main(String[] args) {
        // Use SwingUtilities.invokeLater to ensure GUI is created on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            Game game = new Game();
            GameUI ui = new GameUI(game);
            ui.setVisible(true);
        });
    }
}
