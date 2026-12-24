import javax.swing.*;
import java.awt.*;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class log_level_profiler extends JFrame {
    private enum Level { DEBUG, INFO, WARN, ERROR, OTHER }

    private static final Pattern LEVEL_PATTERN =
        Pattern.compile("\\b(DEBUG|INFO|WARN|WARNING|ERROR|ERR|FATAL)\\b", Pattern.CASE_INSENSITIVE);

    private JTextField spikeField;
    private JTextArea logArea, reportArea;

    public log_level_profiler() {
        setTitle("Smart Log Level & Spike Profiler");
        setSize(580, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("📈 SMART LOG LEVEL & SPIKE PROFILER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weighty = 0;
        add(title, gbc);

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setBackground(new Color(30, 30, 30));
        JLabel lbl = new JLabel("Error Spike Threshold (streak):");
        lbl.setForeground(Color.WHITE);
        spikeField = new JTextField("3", 5);
        spikeField.setFont(new Font("Courier New", Font.BOLD, 11));
        topRow.add(lbl);
        topRow.add(spikeField);
        gbc.gridy = 1; gbc.weighty = 0;
        add(topRow, gbc);

        logArea = new JTextArea(
            "2026-12-24 INFO Service started\n"
            + "2026-12-24 DEBUG Pool initialized\n"
            + "2026-12-24 ERROR DB timeout\n"
            + "2026-12-24 ERROR DB timeout\n"
            + "2026-12-24 ERROR DB timeout\n"
            + "2026-12-24 WARN Retry queued\n"
            + "2026-12-24 INFO Recovered",
            6,
            40
        );
        logArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        logArea.setBackground(new Color(45, 45, 45));
        logArea.setForeground(Color.WHITE);
        logArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridy = 2; gbc.weighty = 1.0;
        add(new JScrollPane(logArea), gbc);

        JButton runBtn = new JButton("Analyze Logs");
        runBtn.setBackground(new Color(76, 175, 80));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFont(new Font("Arial", Font.BOLD, 10));
        runBtn.setFocusPainted(false);
        runBtn.addActionListener(e -> profileLogs());
        gbc.gridy = 3; gbc.weighty = 0;
        add(runBtn, gbc);

        reportArea = new JTextArea(7, 40);
        reportArea.setFont(new Font("Courier New", Font.BOLD, 11));
        reportArea.setBackground(new Color(45, 45, 45));
        reportArea.setForeground(new Color(0, 255, 204));
        reportArea.setEditable(false);
        gbc.gridy = 4; gbc.weighty = 1.0;
        add(new JScrollPane(reportArea), gbc);

        profileLogs();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private Level classify(String line) {
        Matcher m = LEVEL_PATTERN.matcher(line);
        if (!m.find()) {
            return Level.OTHER;
        }
        String tok = m.group(1).toUpperCase(Locale.ROOT);
        return switch (tok) {
            case "DEBUG" -> Level.DEBUG;
            case "INFO" -> Level.INFO;
            case "WARN", "WARNING" -> Level.WARN;
            case "ERROR", "ERR", "FATAL" -> Level.ERROR;
            default -> Level.OTHER;
        };
    }

    private void profileLogs() {
        int threshold;
        try {
            threshold = Integer.parseInt(spikeField.getText().trim());
            if (threshold <= 0) {
                reportArea.setText("Error: Threshold >= 1 hona chahiye.");
                return;
            }
        } catch (NumberFormatException ex) {
            reportArea.setText("Error: Valid integer threshold enter karein.");
            return;
        }

        String[] lines = logArea.getText().split("\\R");
        Map<Level, Integer> counts = new EnumMap<>(Level.class);
        for (Level lvl : Level.values()) {
            counts.put(lvl, 0);
        }

        int total = 0;
        int streak = 0;
        int maxStreak = 0;
        int spikeEvents = 0;

        for (String line : lines) {
            if (line.trim().isEmpty()) {
                continue;
            }
            total++;
            Level lvl = classify(line);
            counts.put(lvl, counts.get(lvl) + 1);

            if (lvl == Level.ERROR) {
                streak++;
                if (streak > maxStreak) {
                    maxStreak = streak;
                }
                if (streak == threshold) {
                    spikeEvents++;
                }
            } else {
                streak = 0;
            }
        }

        if (total == 0) {
            reportArea.setText("Error: Koi non-empty log line nahi mili.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Total Lines : %d%n", total));
        for (Level lvl : new Level[]{Level.INFO, Level.WARN, Level.ERROR, Level.DEBUG, Level.OTHER}) {
            int c = counts.get(lvl);
            double pct = (c * 100.0) / total;
            sb.append(String.format("%-6s      : %4d (%5.1f%%)%n", lvl, c, pct));
        }
        sb.append(String.format(
            "Max Error Streak : %d | Spikes (>=%d): %d",
            maxStreak, threshold, spikeEvents
        ));
        reportArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(log_level_profiler::new);
    }
}