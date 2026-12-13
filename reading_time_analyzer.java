import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class reading_time_analyzer extends JFrame {
    private JTextArea inputArea, summaryArea;
    private JTextField wpmField;

    public reading_time_analyzer() {
        setTitle("Smart Reading Time & Keywords Analyzer");
        setSize(490, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("📖 SMART READING TIME & KEYWORDS ANALYZER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weighty = 0;
        add(title, gbc);

        JPanel wpmRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        wpmRow.setBackground(new Color(30, 30, 30));
        JLabel wpmLbl = new JLabel("Reading Speed (WPM):");
        wpmLbl.setForeground(Color.WHITE);
        wpmField = new JTextField("200", 6);
        wpmField.setFont(new Font("Courier New", Font.BOLD, 11));
        wpmRow.add(wpmLbl);
        wpmRow.add(wpmField);
        gbc.gridy = 1; gbc.weighty = 0;
        add(wpmRow, gbc);

        inputArea = new JTextArea(
            "Clean code and modular utilities make desktop tools easier to test, "
            + "maintain, and reuse across projects. Test every utility carefully.",
            5,
            32
        );
        inputArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        inputArea.setBackground(new Color(45, 45, 45));
        inputArea.setForeground(Color.WHITE);
        inputArea.setCaretColor(new Color(0, 255, 204));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        gbc.gridy = 2; gbc.weighty = 1.0;
        add(new JScrollPane(inputArea), gbc);

        JButton analyzeBtn = new JButton("Analyze Text");
        analyzeBtn.setBackground(new Color(76, 175, 80));
        analyzeBtn.setForeground(Color.WHITE);
        analyzeBtn.setFont(new Font("Arial", Font.BOLD, 10));
        analyzeBtn.setFocusPainted(false);
        analyzeBtn.addActionListener(e -> analyzeText());
        gbc.gridy = 3; gbc.weighty = 0;
        add(analyzeBtn, gbc);

        summaryArea = new JTextArea(5, 32);
        summaryArea.setFont(new Font("Courier New", Font.BOLD, 11));
        summaryArea.setBackground(new Color(45, 45, 45));
        summaryArea.setForeground(new Color(0, 255, 204));
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        gbc.gridy = 4; gbc.weighty = 1.0;
        add(new JScrollPane(summaryArea), gbc);

        analyzeText();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void analyzeText() {
        String raw = inputArea.getText().trim();
        if (raw.isEmpty()) {
            summaryArea.setText("Error: Kripya analyze karne ke liye text enter karein.");
            return;
        }

        int wpm;
        try {
            wpm = Integer.parseInt(wpmField.getText().trim());
            if (wpm <= 0) {
                summaryArea.setText("Error: WPM positive integer hona chahiye!");
                return;
            }
        } catch (NumberFormatException ex) {
            summaryArea.setText("Error: Valid numeric WPM enter karein!");
            return;
        }

        String[] tokens = raw.toLowerCase(Locale.ROOT).split("[^a-z0-9']+");
        Map<String, Integer> freqMap = new HashMap<>();
        int wordCount = 0;

        for (String tok : tokens) {
            String cleaned = tok.replaceAll("^'+|'+$", "");
            if (!cleaned.isEmpty()) {
                wordCount++;
                freqMap.put(cleaned, freqMap.getOrDefault(cleaned, 0) + 1);
            }
        }

        double totalSeconds = (wordCount / (double) wpm) * 60.0;
        int roundedSec = (int) Math.ceil(totalSeconds);
        int mins = roundedSec / 60;
        int secs = roundedSec % 60;

        List> sorted = new ArrayList<>(freqMap.entrySet());
        sorted.sort((a, b) -> {
            int cmp = Integer.compare(b.getValue(), a.getValue());
            return (cmp != 0) ? cmp : a.getKey().compareTo(b.getKey());
        });

        int topLimit = Math.min(5, sorted.size());
        List<String> topItems = new ArrayList<>();
        for (int i = 0; i < topLimit; i++) {
            Map.Entry<String, Integer> entry = sorted.get(i);
            topItems.add(entry.getKey() + " (" + entry.getValue() + ")");
        }

        summaryArea.setText(String.format(
            "Words        : %d%nRead Time    : %dm %02ds (at %d WPM)%nTop Keywords : %s",
            wordCount, mins, secs, wpm,
            topItems.isEmpty() ? "--" : String.join(", ", topItems)
        ));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(reading_time_analyzer::new);
    }
}