import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class retry_backoff_simulator extends JFrame {
    private final JTextField baseMsField;
    private final JTextField multField;
    private final JTextField capMsField;
    private final JTextField attemptsField;
    private final JComboBox<String> jitterBox;
    private final JTextArea outputArea;
    private final Random rng = new Random(42L);

    public retry_backoff_simulator() {
        setTitle("Smart Retry Backoff & Jitter Simulator");
        setSize(560, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🔁 SMART RETRY BACKOFF & JITTER SIMULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        baseMsField = addRow(gbc, 1, "Base Delay (ms):", "250");
        multField = addRow(gbc, 2, "Multiplier:", "2.0");
        capMsField = addRow(gbc, 3, "Max Cap (ms):", "8000");
        attemptsField = addRow(gbc, 4, "Max Retries:", "6");

        gbc.gridx = 0; gbc.gridy = 5;
        JLabel jLbl = new JLabel("Jitter Mode:");
        jLbl.setForeground(Color.WHITE);
        add(jLbl, gbc);

        jitterBox = new JComboBox<>(new String[]{"EQUAL", "FULL", "NONE"});
        jitterBox.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1;
        add(jitterBox, gbc);

        JButton simBtn = new JButton("Simulate Retry Budget");
        simBtn.setBackground(new Color(76, 175, 80));
        simBtn.setForeground(Color.WHITE);
        simBtn.setFont(new Font("Arial", Font.BOLD, 10));
        simBtn.setFocusPainted(false);
        simBtn.addActionListener(e -> simulate());
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        add(simBtn, gbc);

        outputArea = new JTextArea(10, 44);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        gbc.gridy = 7; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        simulate();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JTextField addRow(GridBagConstraints gbc, int row, String label, String defVal) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(Color.WHITE);
        add(lbl, gbc);

        gbc.gridx = 1;
        JTextField tf = new JTextField(defVal, 12);
        tf.setFont(new Font("Courier New", Font.BOLD, 11));
        add(tf, gbc);
        return tf;
    }

    private void simulate() {
        try {
            double baseMs = Double.parseDouble(baseMsField.getText().trim());
            double mult = Double.parseDouble(multField.getText().trim());
            double capMs = Double.parseDouble(capMsField.getText().trim());
            int retries = Integer.parseInt(attemptsField.getText().trim());

            if (baseMs < 0 || mult < 1.0 || capMs < baseMs || retries < 1 || retries > 25) {
                outputArea.setText("Error: base >= 0, mult >= 1, cap >= base, retries 1..25 rakhein.");
                return;
            }

            String mode = (String) jitterBox.getSelectedItem();
            double totalMs = 0.0;
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Mode: %s | Cap: %.0f ms%n", mode, capMs));
            sb.append("--------------------------------------------------\n");

            for (int i = 1; i <= retries; i++) {
                double expDelay = Math.min(capMs, baseMs * Math.pow(mult, i - 1.0));
                double waitMs = switch (mode) {
                    case "FULL" -> rng.nextDouble() * expDelay;
                    case "EQUAL" -> (expDelay / 2.0) + (rng.nextDouble() * (expDelay / 2.0));
                    default -> expDelay;
                };
                totalMs += waitMs;
                sb.append(String.format(
                    "Retry #%02d : exp=%7.1f ms | wait=%7.1f ms | cum=%.2f s%n",
                    i, expDelay, waitMs, totalMs / 1000.0
                ));
            }

            sb.append("--------------------------------------------------\n");
            sb.append(String.format("Total Retry Budget: %.2f s (Circuit trip after %d failures)",
                totalMs / 1000.0, retries));
            outputArea.setText(sb.toString());
        } catch (NumberFormatException ex) {
            outputArea.setText("Error: Valid numeric values enter karein.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(retry_backoff_simulator::new);
    }
}