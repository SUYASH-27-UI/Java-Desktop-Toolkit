import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashSet;
import java.util.Set;

public class sql_in_clause_formatter extends JFrame {
    private JTextField columnField;
    private JCheckBox quoteStringsBox, dedupeBox;
    private JTextArea inputArea, outputArea;

    public sql_in_clause_formatter() {
        setTitle("Smart SQL IN Clause Formatter");
        setSize(520, 440);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🗄️ SMART SQL IN CLAUSE FORMATTER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weighty = 0;
        add(title, gbc);

        JPanel optRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        optRow.setBackground(new Color(30, 30, 30));

        JLabel colLbl = new JLabel("Column:");
        colLbl.setForeground(Color.WHITE);
        columnField = new JTextField("user_id", 10);
        columnField.setFont(new Font("Courier New", Font.BOLD, 11));

        quoteStringsBox = new JCheckBox("Quote Strings ('v')", false);
        quoteStringsBox.setBackground(new Color(30, 30, 30));
        quoteStringsBox.setForeground(Color.WHITE);

        dedupeBox = new JCheckBox("Deduplicate", true);
        dedupeBox.setBackground(new Color(30, 30, 30));
        dedupeBox.setForeground(Color.WHITE);

        optRow.add(colLbl);
        optRow.add(columnField);
        optRow.add(quoteStringsBox);
        optRow.add(dedupeBox);
        gbc.gridy = 1; gbc.weighty = 0;
        add(optRow, gbc);

        inputArea = new JTextArea("101, 102, 101\n105  108\n102", 4, 34);
        inputArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        inputArea.setBackground(new Color(45, 45, 45));
        inputArea.setForeground(Color.WHITE);
        inputArea.setCaretColor(new Color(0, 255, 204));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        gbc.gridy = 2; gbc.weighty = 1.0;
        add(new JScrollPane(inputArea), gbc);

        JButton fmtBtn = new JButton("Build SQL IN Clause");
        fmtBtn.setBackground(new Color(76, 175, 80));
        fmtBtn.setForeground(Color.WHITE);
        fmtBtn.setFont(new Font("Arial", Font.BOLD, 10));
        fmtBtn.setFocusPainted(false);
        fmtBtn.addActionListener(e -> formatClause());
        gbc.gridy = 3; gbc.weighty = 0;
        add(fmtBtn, gbc);

        outputArea = new JTextArea(4, 34);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        gbc.gridy = 4; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        formatClause();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void formatClause() {
        String raw = inputArea.getText().trim();
        if (raw.isEmpty()) {
            outputArea.setText("Error: Kam se kam ek value enter karein.");
            return;
        }

        String col = columnField.getText().trim();
        if (col.isEmpty()) {
            col = "id";
        }

        String[] tokens = raw.split("[,\\s]+");
        boolean quote = quoteStringsBox.isSelected();
        boolean dedupe = dedupeBox.isSelected();

        Set<String> uniqueVals = new LinkedHashSet<>();
        java.util.List<String> orderedVals = new java.util.ArrayList<>();

        for (String tok : tokens) {
            String trimmed = tok.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            String formatted = quote ? "'" + trimmed.replace("'", "''") + "'" : trimmed;
            if (dedupe) {
                uniqueVals.add(formatted);
            } else {
                orderedVals.add(formatted);
            }
        }

        java.util.List<String> finalList = dedupe ? new java.util.ArrayList<>(uniqueVals) : orderedVals;
        if (finalList.isEmpty()) {
            outputArea.setText("Error: Koi valid token nahi mila.");
            return;
        }

        String clause = "WHERE " + col + " IN (" + String.join(", ", finalList) + ");";
        outputArea.setText(clause + "\n-- Items: " + finalList.size());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(sql_in_clause_formatter::new);
    }
}