import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public class cron_next_run_evaluator extends JFrame {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm (EEE)");

    private final JTextField cronField;
    private final JTextField countField;
    private final JTextArea outputArea;

    public cron_next_run_evaluator() {
        setTitle("Smart Cron Next-Run Evaluator");
        setSize(540, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("⏱️ SMART CRON NEXT-RUN EVALUATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        add(createLabel("5-Field Cron:"), gbc);
        cronField = new JTextField("*/15 9-17 * * 1-5", 22);
        cronField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1;
        add(cronField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(createLabel("Next Runs:"), gbc);
        countField = new JTextField("6", 8);
        countField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST;
        add(countField, gbc);

        JButton evalBtn = new JButton("Evaluate Next Runs");
        evalBtn.setBackground(new Color(76, 175, 80));
        evalBtn.setForeground(Color.WHITE);
        evalBtn.setFont(new Font("Arial", Font.BOLD, 10));
        evalBtn.setFocusPainted(false);
        evalBtn.addActionListener(e -> evaluateCron());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        add(evalBtn, gbc);

        outputArea = new JTextArea(11, 42);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        gbc.gridy = 4; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        evaluateCron();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private BitSet parseField(String expr, int min, int max, boolean isDow) {
        BitSet bits = new BitSet(max + 1);
        for (String rawPart : expr.split(",")) {
            String part = rawPart.trim();
            if (part.isEmpty()) {
                throw new IllegalArgumentException("Empty cron token");
            }
            int step = 1;
            String base = part;
            int slashIdx = part.indexOf('/');
            if (slashIdx >= 0) {
                base = part.substring(0, slashIdx).trim();
                step = Integer.parseInt(part.substring(slashIdx + 1).trim());
                if (step <= 0) {
                    throw new IllegalArgumentException("Step must be > 0");
                }
            }

            int start;
            int end;
            if ("*".equals(base)) {
                start = min;
                end = max;
            } else if (base.contains("-")) {
                String[] bounds = base.split("-", 2);
                start = Integer.parseInt(bounds[0].trim());
                end = Integer.parseInt(bounds[1].trim());
            } else {
                start = Integer.parseInt(base);
                end = start;
            }

            if (isDow) {
                if (start == 7) start = 0;
                if (end == 7) end = 0;
            }
            if (start < min || end > max || start > end) {
                throw new IllegalArgumentException("Range out of bounds (" + min + "-" + max + ")");
            }

            for (int v = start; v <= end; v += step) {
                bits.set(isDow && v == 7 ? 0 : v);
            }
        }
        if (bits.isEmpty()) {
            throw new IllegalArgumentException("No values matched");
        }
        return bits;
    }

    private void evaluateCron() {
        String[] parts = cronField.getText().trim().split("\\s+");
        if (parts.length != 5) {
            outputArea.setText("Error: Exact 5 fields enter karein (min hour dom mon dow).");
            return;
        }

        int runs;
        try {
            runs = Integer.parseInt(countField.getText().trim());
            if (runs < 1 || runs > 50) {
                outputArea.setText("Error: Next Runs 1 se 50 ke beech rakhein.");
                return;
            }
        } catch (NumberFormatException ex) {
            outputArea.setText("Error: Valid integer count enter karein.");
            return;
        }

        try {
            BitSet mins = parseField(parts[0], 0, 59, false);
            BitSet hours = parseField(parts[1], 0, 23, false);
            BitSet doms = parseField(parts[2], 1, 31, false);
            BitSet mons = parseField(parts[3], 1, 12, false);
            BitSet dows = parseField(parts[4], 0, 6, true);

            LocalDateTime cursor = LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(1);
            List<String> hits = new ArrayList<>();
            int maxMinutes = 366 * 24 * 60;

            for (int i = 0; i < maxMinutes && hits.size() < runs; i++) {
                int cronDow = cursor.getDayOfWeek().getValue() % 7; // Sun=0..Sat=6
                if (mins.get(cursor.getMinute())
                    && hours.get(cursor.getHour())
                    && doms.get(cursor.getDayOfMonth())
                    && mons.get(cursor.getMonthValue())
                    && dows.get(cronDow)) {
                    hits.add(cursor.format(FMT));
                }
                cursor = cursor.plusMinutes(1);
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Expression : ").append(String.join(" ", parts)).append("\n");
            if (hits.isEmpty()) {
                sb.append("No matching timestamps found within 1 year.");
            } else {
                for (int i = 0; i < hits.size(); i++) {
                    sb.append(String.format("  %d. %s%n", i + 1, hits.get(i)));
                }
            }
            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            outputArea.setText("Cron Parse Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(cron_next_run_evaluator::new);
    }
}