import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class json_path_flattener extends JFrame {
    private JTextArea inputArea, outputArea;

    public json_path_flattener() {
        setTitle("Smart JSON Key-Path Flattener");
        setSize(600, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🧩 SMART JSON KEY-PATH FLATTENER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weighty = 0;
        add(title, gbc);

        String sample = "{\n"
            + "  \"service\": \"billing\",\n"
            + "  \"active\": true,\n"
            + "  \"limits\": { \"rps\": 120, \"burst\": null },\n"
            + "  \"regions\": [\"ap-south-1\", \"eu-west-1\"]\n"
            + "}";

        inputArea = new JTextArea(sample, 8, 44);
        inputArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        inputArea.setBackground(new Color(45, 45, 45));
        inputArea.setForeground(Color.WHITE);
        inputArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridy = 1; gbc.weighty = 1.0;
        add(new JScrollPane(inputArea), gbc);

        JButton flattenBtn = new JButton("Flatten Key Paths");
        flattenBtn.setBackground(new Color(76, 175, 80));
        flattenBtn.setForeground(Color.WHITE);
        flattenBtn.setFont(new Font("Arial", Font.BOLD, 10));
        flattenBtn.setFocusPainted(false);
        flattenBtn.addActionListener(e -> flattenJson());
        gbc.gridy = 2; gbc.weighty = 0;
        add(flattenBtn, gbc);

        outputArea = new JTextArea(9, 44);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        gbc.gridy = 3; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        flattenJson();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private record JsonParser(String src, int pos) {
        char peek() {
            skipWs();
            return pos < src.length() ? src.charAt(pos) : '\0';
        }
        void skipWs() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
                // Handled via advance
                break;
            }
        }
    }

    private static final class Cursor {
        final String s;
        int i = 0;
        Cursor(String s) { this.s = s; }
        void skipWs() {
            while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
        }
        char peek() { skipWs(); return i < s.length() ? s.charAt(i) : '\0'; }
        char take() { skipWs(); return i < s.length() ? s.charAt(i++) : '\0'; }
        boolean match(String kw) {
            skipWs();
            if (s.startsWith(kw, i)) {
                i += kw.length();
                return true;
            }
            return false;
        }
    }

    private void flattenJson() {
        String raw = inputArea.getText().trim();
        if (raw.isEmpty()) {
            outputArea.setText("Error: JSON input empty hai.");
            return;
        }
        Cursor c = new Cursor(raw);
        List<String> rows = new ArrayList<>();
        try {
            parseValue(c, "", rows);
            if (c.peek() != '\0') {
                throw new IllegalArgumentException("Unexpected trailing token at pos " + c.i);
            }
            outputArea.setText(String.join("\n", rows));
        } catch (Exception ex) {
            outputArea.setText("JSON Parse Error: " + ex.getMessage());
        }
    }

    private void parseValue(Cursor c, String path, List<String> rows) {
        char ch = c.peek();
        if (ch == '{') {
            parseObject(c, path, rows);
        } else if (ch == '[') {
            parseArray(c, path, rows);
        } else if (ch == '"') {
            String str = parseString(c);
            rows.add(String.format("%-28s : string = %s", path.isEmpty() ? "$" : path, str));
        } else if (c.match("true") || c.match("false")) {
            String b = c.s.substring(c.i - 4, c.i).trim();
            rows.add(String.format("%-28s : boolean = %s", path.isEmpty() ? "$" : path, b));
        } else if (c.match("null")) {
            rows.add(String.format("%-28s : null", path.isEmpty() ? "$" : path));
        } else if (Character.isDigit(ch) || ch == '-') {
            String num = parseNumber(c);
            rows.add(String.format("%-28s : number = %s", path.isEmpty() ? "$" : path, num));
        } else {
            throw new IllegalArgumentException("Unexpected char '" + ch + "' at " + c.i);
        }
    }

    private void parseObject(Cursor c, String path, List<String> rows) {
        c.take(); // '{'
        if (c.peek() == '}') {
            c.take();
            rows.add(String.format("%-28s : object (empty)", path.isEmpty() ? "$" : path));
            return;
        }
        while (true) {
            String key = parseString(c);
            if (c.take() != ':') throw new IllegalArgumentException("Expected ':' after key " + key);
            String childPath = path.isEmpty() ? key : path + "." + key;
            parseValue(c, childPath, rows);
            char sep = c.take();
            if (sep == '}') break;
            if (sep != ',') throw new IllegalArgumentException("Expected ',' or '}'");
        }
    }

    private void parseArray(Cursor c, String path, List<String> rows) {
        c.take(); // '['
        if (c.peek() == ']') {
            c.take();
            rows.add(String.format("%-28s : array (empty)", path.isEmpty() ? "$" : path));
            return;
        }
        int idx = 0;
        while (true) {
            String childPath = path + "[" + (idx++) + "]";
            parseValue(c, childPath, rows);
            char sep = c.take();
            if (sep == ']') break;
            if (sep != ',') throw new IllegalArgumentException("Expected ',' or ']'");
        }
    }

    private String parseString(Cursor c) {
        if (c.take() != '"') throw new IllegalArgumentException("Expected '\"'");
        StringBuilder sb = new StringBuilder();
        while (c.i < c.s.length()) {
            char ch = c.s.charAt(c.i++);
            if (ch == '"') return sb.toString();
            if (ch == '\\' && c.i < c.s.length()) {
                sb.append(c.s.charAt(c.i++));
            } else {
                sb.append(ch);
            }
        }
        throw new IllegalArgumentException("Unterminated string");
    }

    private String parseNumber(Cursor c) {
        c.skipWs();
        int start = c.i;
        while (c.i < c.s.length()) {
            char ch = c.s.charAt(c.i);
            if (Character.isDigit(ch) || ch == '-' || ch == '+' || ch == '.' || ch == 'e' || ch == 'E') {
                c.i++;
            } else {
                break;
            }
        }
        return c.s.substring(start, c.i);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new json_path_flattener()); // EDT startup
    }
}