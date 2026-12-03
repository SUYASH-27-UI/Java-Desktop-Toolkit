import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class csv_data_inspector extends JFrame {
    private JTextArea csvArea, summaryArea;

    public csv_data_inspector() {
        setTitle("Smart CSV Data Inspector");
        setSize(490, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("📊 SMART CSV DATA INSPECTOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weighty = 0;
        add(title, gbc);

        csvArea = new JTextArea(
            "tool,score,ms\n"
            + "uuid_gen,97,11\n"
            + "json_fmt,95,18\n"
            + "subnet_calc,99,9",
            5,
            32
        );
        csvArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        csvArea.setBackground(new Color(45, 45, 45));
        csvArea.setForeground(Color.WHITE);
        csvArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridy = 1; gbc.weighty = 1.0;
        add(new JScrollPane(csvArea), gbc);

        JButton inspectBtn = new JButton("Inspect CSV");
        inspectBtn.setBackground(new Color(76, 175, 80));
        inspectBtn.setForeground(Color.WHITE);
        inspectBtn.setFont(new Font("Arial", Font.BOLD, 10));
        inspectBtn.setFocusPainted(false);
        inspectBtn.addActionListener(e -> inspectCsv());
        gbc.gridy = 2; gbc.weighty = 0;
        add(inspectBtn, gbc);

        summaryArea = new JTextArea(6, 32);
        summaryArea.setFont(new Font("Courier New", Font.BOLD, 11));
        summaryArea.setBackground(new Color(45, 45, 45));
        summaryArea.setForeground(new Color(0, 255, 204));
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        gbc.gridy = 3; gbc.weighty = 1.0;
        add(new JScrollPane(summaryArea), gbc);

        inspectCsv();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (ch == ',' && !inQuotes) {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }

    private void inspectCsv() {
        String raw = csvArea.getText().trim();
        if (raw.isEmpty()) {
            summaryArea.setText("Error: Kripya inspect karne ke liye CSV data enter karein.");
            return;
        }

        String[] lines = raw.split("\\R");
        List<String> headers = parseCsvLine(lines[0]);
        List<List<String>> dataRows = new ArrayList<>();

        for (int i = 1; i < lines.length; i++) {
            if (!lines[i].trim().isEmpty()) {
                dataRows.add(parseCsvLine(lines[i]));
            }
        }

        StringBuilder out = new StringBuilder();
        out.append(String.format("Data Rows : %d | Columns: %d%n", dataRows.size(), headers.size()));
        out.append("Headers   : ").append(String.join(", ", headers)).append("\n");

        for (int col = 0; col < headers.size(); col++) {
            List<Double> nums = new ArrayList<>();
            for (List<String> row : dataRows) {
                if (col < row.size()) {
                    try {
                        nums.add(Double.parseDouble(row.get(col)));
                    } catch (NumberFormatException ignored) {
                        // Non-numeric column value skipped
                    }
                }
            }
            if (!nums.isEmpty()) {
                double min = nums.get(0);
                double max = nums.get(0);
                double sum = 0.0;
                for (double v : nums) {
                    if (v < min) min = v;
                    if (v > max) max = v;
                    sum += v;
                }
                double avg = sum / nums.size();
                out.append(String.format(
                    "  [%s] min=%.2f, max=%.2f, avg=%.2f%n",
                    headers.get(col), min, max, avg
                ));
            }
        }

        summaryArea.setText(out.toString().trim());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(csv_data_inspector::new);
    }
}