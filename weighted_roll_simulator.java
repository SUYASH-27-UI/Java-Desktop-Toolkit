import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class weighted_roll_simulator extends JFrame {
    private JTextArea entriesArea, resultArea;
    private JTextField trialsField;
    private final Random rng = new Random();

    private record WeightedItem(String label, double weight) {}

    public weighted_roll_simulator() {
        setTitle("Smart Weighted Roll Simulator");
        setSize(520, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🎲 SMART WEIGHTED ROLL SIMULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weighty = 0;
        add(title, gbc);

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setBackground(new Color(30, 30, 30));
        JLabel lbl = new JLabel("Trials:");
        lbl.setForeground(Color.WHITE);
        trialsField = new JTextField("10000", 8);
        trialsField.setFont(new Font("Courier New", Font.BOLD, 11));
        topRow.add(lbl);
        topRow.add(trialsField);
        gbc.gridy = 1; gbc.weighty = 0;
        add(topRow, gbc);

        entriesArea = new JTextArea(
            "Common:70\nRare:20\nEpic:8\nLegendary:2",
            4,
            32
        );
        entriesArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        entriesArea.setBackground(new Color(45, 45, 45));
        entriesArea.setForeground(Color.WHITE);
        entriesArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridy = 2; gbc.weighty = 0.8;
        add(new JScrollPane(entriesArea), gbc);

        JButton runBtn = new JButton("Run Simulation");
        runBtn.setBackground(new Color(76, 175, 80));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFont(new Font("Arial", Font.BOLD, 10));
        runBtn.setFocusPainted(false);
        runBtn.addActionListener(e -> runSimulation());
        gbc.gridy = 3; gbc.weighty = 0;
        add(runBtn, gbc);

        resultArea = new JTextArea(7, 32);
        resultArea.setFont(new Font("Courier New", Font.BOLD, 11));
        resultArea.setBackground(new Color(45, 45, 45));
        resultArea.setForeground(new Color(0, 255, 204));
        resultArea.setEditable(false);
        gbc.gridy = 4; gbc.weighty = 1.2;
        add(new JScrollPane(resultArea), gbc);

        runSimulation();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void runSimulation() {
        int trials;
        try {
            trials = Integer.parseInt(trialsField.getText().trim());
            if (trials <= 0 || trials > 5_000_000) {
                resultArea.setText("Error: Trials 1 se 5,000,000 ke beech rakhein.");
                return;
            }
        } catch (NumberFormatException ex) {
            resultArea.setText("Error: Valid integer trials enter karein.");
            return;
        }

        List<WeightedItem> items = new ArrayList<>();
        double totalWeight = 0.0;

        for (String line : entriesArea.getText().split("[\\r\\n,]+")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || !trimmed.contains(":")) {
                continue;
            }
            String[] parts = trimmed.split(":", 2);
            String label = parts[0].trim();
            try {
                double weight = Double.parseDouble(parts[1].trim());
                if (!label.isEmpty() && weight > 0) {
                    items.add(new WeightedItem(label, weight));
                    totalWeight += weight;
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed weight line
            }
        }

        if (items.isEmpty() || totalWeight <= 0) {
            resultArea.setText("Error: Kam se kam ek valid 'Label:PositiveWeight' entry dein.");
            return;
        }

        int[] counts = new int[items.size()];
        for (int t = 0; t < trials; t++) {
            double pick = rng.nextDouble() * totalWeight;
            double cumulative = 0.0;
            for (int i = 0; i < items.size(); i++) {
                cumulative += items.get(i).weight();
                if (pick <= cumulative) {
                    counts[i]++;
                    break;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            WeightedItem item = items.get(i);
            double expectedPct = (item.weight() / totalWeight) * 100.0;
            double actualPct = (counts[i] / (double) trials) * 100.0;
            sb.append(String.format(
                "%-10s | Hit: %6d | Actual: %5.2f%% (Exp: %5.2f%%)%n",
                item.label(), counts[i], actualPct, expectedPct
            ));
        }
        resultArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(weighted_roll_simulator::new);
    }
}