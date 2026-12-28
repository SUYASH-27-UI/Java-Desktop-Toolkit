import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

public class cron_field_auditor extends JFrame {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm (EEE)");
    private static final String[] DOW_NAMES = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private final JTextField cronField;
    private final JTextField runsField;
    private final JTextArea outputArea;

    public cron_field_auditor() {
        setTitle("Smart Cron Field Explainer & Auditor");
        setSize(560, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🗓️ SMART CRON FIELD EXPLAINER & AUDITOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        add(createLabel("Cron (min hr dom mon dow):"), gbc);
        cronField = new JTextField("*/30 9-17 * * 1-5", 22);
        cronField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1;
        add(cronField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(createLabel("Preview Runs:"), gbc);
        runsField = new JTextField("5", 6);
        runsField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.WEST;
        add(runsField, gbc);

        JButton auditBtn = new JButton("Explain & Preview Schedule");
        auditBtn.setBackground(new Color(76, 175, 80));
        auditBtn.setForeground(Color.WHITE);
        auditBtn.setFont(new Font("Arial", Font.BOLD, 10));
        auditBtn.setFocusPainted(false);
        auditBtn.addActionListener(e -> runAudit());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        add(auditBtn, gbc);

        outputArea = new JTextArea(12, 44);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        gbc.gridy = 4; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        runAudit();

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
        for (String raw : expr.split(",")) {
            String part = raw.trim();
            if (part.isEmpty()) throw new IllegalArgumentException("Empty cron token");

            int step = 1;
            String base = part;
            int slash = part.indexOf('/');
            if (slash >= 0) {
                base = part.substring(0, slash).trim();
                step = Integer.parseInt(part.substring(slash + 1).trim());
                if (step <= 0) throw new IllegalArgumentException("Step must be > 0");
            }

            int start, end;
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
                throw new IllegalArgumentException("Out of range (" + min + "-" + max + ")");
            }

            for (int v = start; v <= end; v += step) {
                bits.set(isDow && v == 7 ? 0 : v);
            }
        }
        if (bits.isEmpty()) throw new IllegalArgumentException("No matching values");
        return bits;
    }

    private String summarizeBits(BitSet bits, int min, int max, boolean isDow) {
        int count = 0;
        for (int i = min; i <= max; i++) if (bits.get(i)) count++;
        if (count == (max - min + 1)) return "every " + (isDow ? "day" : "value");

        List<String> labels = new ArrayList<>();
        for (int i = min; i <= max; i++) {
            if (bits.get(i)) {
                labels.add(isDow ? DOW_NAMES[i] : String.valueOf(i));
                if (labels.size() >= 6) {
                    labels.add("+" + (count - 6) + " more");
                    break;
                }
            }
        }
        return String.join(", ", labels);
    }

    private void runAudit() {
        String[] parts = cronField.getText().trim().split("\\s+");
        if (parts.length != 5) {
            outputArea.setText("Error: Exact 5 fields enter karein (min hour dom mon dow).");
            return;
        }

        int previewCount;
        try {
            previewCount = Integer.parseInt(runsField.getText().trim());
            if (previewCount < 1 || previewCount > 30) {
                outputArea.setText("Error: Preview Runs 1 se 30 ke beech rakhein.");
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
            List<String> nextRuns = new ArrayList<>();
            int horizon = 366 * 24 * 60;

            for (int i = 0; i < horizon && nextRuns.size() < previewCount; i++) {
                int dow = cursor.getDayOfWeek().getValue() % 7;
                if (mins.get(cursor.getMinute())
                    && hours.get(cursor.getHour())
                    && doms.get(cursor.getDayOfMonth())
                    && mons.get(cursor.getMonthValue())
                    && dows.get(dow)) {
                    nextRuns.add(cursor.format(FMT));
                }
                cursor = cursor.plusMinutes(1);
            }

            StringBuilder sb = new StringBuilder();
            sb.append("Minutes : ").append(summarizeBits(mins, 0, 59, false)).append("\n");
            sb.append("Hours   : ").append(summarizeBits(hours, 0, 23, false)).append("\n");
            sb.append("Day/Mo  : ").append(summarizeBits(doms, 1, 31, false)).append("\n");
            sb.append("Months  : ").append(summarizeBits(mons, 1, 12, false)).append("\n");
            sb.append("Weekdays: ").append(summarizeBits(dows, 0, 6, true)).append("\n");
            sb.append("----------------------------------------\n");
            sb.append("Next Runs:\n");
            if (nextRuns.isEmpty()) {
                sb.append("  No matches within 1 year.\n");
            } else {
                for (int i = 0; i < nextRuns.size(); i++) {
                    sb.append(String.format("  %d. %s%n", i + 1, nextRuns.get(i)));
                }
            }
            outputArea.setText(sb.toString());
        } catch (Exception ex) {
            outputArea.setText("Cron Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(cron_field_auditor::new);
    }
}