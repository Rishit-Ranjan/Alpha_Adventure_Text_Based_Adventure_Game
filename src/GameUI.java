import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GameUI extends JFrame {

    private final Game game;
    private final JTextArea outputArea;
    private final JTextField inputField;
    private final JPanel buttonPanel;

    public GameUI(Game game) {
        this.game = game;

        setTitle("Alpha Adventure");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        add(scrollPane, BorderLayout.CENTER);

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        JLabel inputLabel = new JLabel(" > ");
        inputField = new JTextField();
        inputPanel.add(inputLabel, BorderLayout.WEST);
        inputPanel.add(inputField, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        // Action buttons
        buttonPanel = new JPanel(new FlowLayout());
        createButton("Go North");
        createButton("Go South");
        createButton("Go East");
        createButton("Go West");
        createButton("Look");
        createButton("Inventory");
        createButton("Status");
        createUseHelperButton("Use...");
        createRestartButton("Restart");
        add(buttonPanel, BorderLayout.NORTH);

        // Add action listener for the input field
        inputField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                processPlayerInput();
            }
        });

        // Start the game
        outputArea.setText(game.getInitialDescription());
    }

    private void createButton(String command) {
        JButton button = new JButton(command);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // We don't display the command, just process it
                String result = game.processCommand(command.toLowerCase());
                outputArea.append("\n> " + command + "\n");
                outputArea.append(result + "\n");

                // Disable input if game is over
                if (!game.isRunning()) {
                    inputField.setEnabled(false);
                }
            }
        });
        buttonPanel.add(button);
    }

    private void createRestartButton(String command) {
        JButton button = new JButton(command);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                game.restart();
                outputArea.setText("Game has been restarted.\n\n");
                outputArea.append(game.getInitialDescription());
                inputField.setEnabled(true);
                inputField.requestFocusInWindow();
            }
        });
        buttonPanel.add(button);
    }

    private void createUseHelperButton(String command) {
        JButton button = new JButton(command);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                inputField.setText("use ");
                inputField.requestFocusInWindow();
            }
        });
        buttonPanel.add(button);
    }

    private void processPlayerInput() {
        String inputText = inputField.getText().trim();
        if (!inputText.isEmpty()) {
            outputArea.append("\n> " + inputText + "\n");
            String result = game.processCommand(inputText.toLowerCase());
            outputArea.append(result + "\n");

            inputField.setText("");

            // Disable input if game is over
            if (!game.isRunning()) {
                inputField.setEnabled(false);
            }
        }
    }
}