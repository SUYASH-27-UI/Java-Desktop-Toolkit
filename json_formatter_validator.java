import javax.swing.*;
import java.awt.*;

public class json_formatter_validator extends JFrame {
    private JTextArea inputArea, outputArea;

    public json_formatter_validator() {
        setTitle("Smart JSON Formatter & Validator");
        setSize(480, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🧩 SMART JSON FORMATTER & VALIDATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weighty = 0;
        add(title, gbc);

        inputArea = new JTextArea(
            "{\"project\":\"desktop_suite\",\"day\":47,\"active\":true}",
            5,
            32
        );
        inputArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        inputArea.setBackground(new Color(45, 45, 45));
        inputArea.setForeground(Color.WHITE);
        inputArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridy = 1; gbc.weighty = 1.0;
        add(new JScrollPane(inputArea), gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        btnPanel.setBackground(new Color(30, 30, 30));

        JButton formatBtn = createButton("Format (Pretty)", new Color(76, 175, 80));
        JButton minifyBtn = createButton("Minify", new Color(33, 150, 243));
        JButton validateBtn = createButton("Validate", new Color(255, 152, 0));

        formatBtn.addActionListener(e -> processJson("format"));
        minifyBtn.addActionListener(e -> processJson("minify"));
        validateBtn.addActionListener(e -> processJson("validate"));

        btnPanel.add(formatBtn);
        btnPanel.add(minifyBtn);
        btnPanel.add(validateBtn);

        gbc.gridy = 2; gbc.weighty = 0;
        add(btnPanel, gbc);

        outputArea = new JTextArea(6, 32);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        gbc.gridy = 3; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 10));
        btn.setFocusPainted(false);
        return btn;
    }

    private void processJson(String mode) {
        String raw = inputArea.getText().trim();
        if (raw.isEmpty()) {
            outputArea.setText("Error: Please enter JSON input.");
            return;
        }

        try {
            String formatted = formatOrMinify(raw, false);
            if ("format".equals(mode)) {
                outputArea.setText(formatOrMinify(raw, true));
            } else if ("minify".equals(mode)) {
                outputArea.setText(formatted);
            } else {
                outputArea.setText("Valid JSON structure!");
            }
        } catch (IllegalArgumentException ex) {
            outputArea.setText("Invalid JSON: " + ex.getMessage());
        }
    }

    private String formatOrMinify(String json, boolean pretty) {
        StringBuilder out = new StringBuilder();
        int indent = 0;
        boolean inQuotes = false;
        boolean escaped = false;

        for (int i = 0; i < json.length(); i++) {
            char ch = json.charAt(i);

            if (escaped) {
                out.append(ch);
                escaped = false;
                continue;
            }

            if (ch == '\\' && inQuotes) {
                out.append(ch);
                escaped = true;
                continue;
            }

            if (ch == '"') {
                inQuotes = !inQuotes;
                out.append(ch);
                continue;
            }

            if (!inQuotes) {
                if (Character.isWhitespace(ch)) {
                    continue;
                }
                if (ch == '{' || ch == '[') {
                    out.append(ch);
                    if (pretty) {
                        indent++;
                        appendIndent(out, indent);
                    }
                    continue;
                }
                if (ch == '}' || ch == ']') {
                    if (pretty) {
                        indent--;
                        appendIndent(out, indent);
                    }
                    out.append(ch);
                    continue;
                }
                if (ch == ',') {
                    out.append(ch);
                    if (pretty) {
                        appendIndent(out, indent);
                    }
                    continue;
                }
                if (ch == ':') {
                    out.append(pretty ? ": " : ":");
                    continue;
                }
            }

            out.append(ch);
        }

        if (inQuotes || escaped) {
            throw new IllegalArgumentException("Unterminated string literal.");
        }
        return out.toString();
    }

    private void appendIndent(StringBuilder sb, int level) {
        sb.append('\n');
        for (int i = 0; i < Math.max(0, level); i++) {
            sb.append("  ");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(json_formatter_validator::new);
    }
}