import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ddl_schema_auditor extends JFrame {
    private static final Pattern TABLE_PATTERN =
        Pattern.compile("CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?([`\"\\[]?[A-Za-z0-9_]+[`\"\\]]?)\\s*\\((.*?)\\);",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern SNAKE_CASE = Pattern.compile("^[a-z][a-z0-9_]*$");

    private final JTextArea ddlArea;
    private final JTextArea reportArea;

    public ddl_schema_auditor() {
        setTitle("Smart DDL Schema & Naming Auditor");
        setSize(600, 470);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🧱 SMART DDL SCHEMA & NAMING AUDITOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weighty = 0;
        add(title, gbc);

        String sample = "CREATE TABLE OrderItems (\n"
            + "  itemId INT,\n"
            + "  order_id BIGINT NOT NULL,\n"
            + "  UnitPrice DECIMAL(10,2),\n"
            + "  INDEX idx_order (order_id)\n"
            + ");";

        ddlArea = new JTextArea(sample, 8, 44);
        ddlArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        ddlArea.setBackground(new Color(45, 45, 45));
        ddlArea.setForeground(Color.WHITE);
        ddlArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridy = 1; gbc.weighty = 0.9;
        add(new JScrollPane(ddlArea), gbc);

        JButton auditBtn = new JButton("Audit DDL Schema");
        auditBtn.setBackground(new Color(76, 175, 80));
        auditBtn.setForeground(Color.WHITE);
        auditBtn.setFont(new Font("Arial", Font.BOLD, 10));
        auditBtn.setFocusPainted(false);
        auditBtn.addActionListener(e -> auditDdl());
        gbc.gridy = 2; gbc.weighty = 0;
        add(auditBtn, gbc);

        reportArea = new JTextArea(9, 44);
        reportArea.setFont(new Font("Courier New", Font.BOLD, 11));
        reportArea.setBackground(new Color(45, 45, 45));
        reportArea.setForeground(new Color(0, 255, 204));
        reportArea.setEditable(false);
        gbc.gridy = 3; gbc.weighty = 1.1;
        add(new JScrollPane(reportArea), gbc);

        auditDdl();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private static String stripQuotes(String raw) {
        return raw.replaceAll("[`\"\\[\\]]", "").trim();
    }

    private void auditDdl() {
        String sql = ddlArea.getText();
        Matcher matcher = TABLE_PATTERN.matcher(sql);

        List<String> findings = new ArrayList<>();
        int tablesAudited = 0;

        while (matcher.find()) {
            tablesAudited++;
            String tableName = stripQuotes(matcher.group(1));
            String body = matcher.group(2);

            if (!SNAKE_CASE.matcher(tableName).matches()) {
                findings.add(String.format("[CASE] Table '%s' is not snake_case", tableName));
            }

            String upperBody = body.toUpperCase(Locale.ROOT);
            boolean hasPk = upperBody.contains("PRIMARY KEY");

            List<String> fkCols = new ArrayList<>();
            List<String> indexedCols = new ArrayList<>();

            for (String rawDef : body.split(",")) {
                String def = rawDef.trim();
                if (def.isEmpty()) continue;
                String upperDef = def.toUpperCase(Locale.ROOT);

                if (upperDef.startsWith("PRIMARY KEY") || upperDef.startsWith("CONSTRAINT")) {
                    if (upperDef.contains("PRIMARY KEY")) hasPk = true;
                    continue;
                }
                if (upperDef.startsWith("INDEX ") || upperDef.startsWith("KEY ") || upperDef.startsWith("UNIQUE ")) {
                    int open = def.indexOf('(');
                    int close = def.indexOf(')');
                    if (open >= 0 && close > open) {
                        for (String col : def.substring(open + 1, close).split(",")) {
                            indexedCols.add(stripQuotes(col).toLowerCase(Locale.ROOT));
                        }
                    }
                    continue;
                }

                String[] tokens = def.split("\\s+");
                if (tokens.length >= 2) {
                    String colName = stripQuotes(tokens[0]);
                    if (upperDef.contains("PRIMARY KEY")) hasPk = true;
                    if (!SNAKE_CASE.matcher(colName).matches()) {
                        findings.add(String.format("[CASE] %s.%s is not snake_case", tableName, colName));
                    }
                    if (colName.toLowerCase(Locale.ROOT).endsWith("_id")) {
                        fkCols.add(colName.toLowerCase(Locale.ROOT));
                    }
                }
            }

            if (!hasPk) {
                findings.add(String.format("[PK] Table '%s' has no PRIMARY KEY defined", tableName));
            }
            for (String fk : fkCols) {
                if (!indexedCols.contains(fk)) {
                    findings.add(String.format("[IDX] %s.%s looks like a FK without an explicit index", tableName, fk));
                }
            }
        }

        if (tablesAudited == 0) {
            reportArea.setText("No valid CREATE TABLE ... (...); statement found.");
            return;
        }

        int score = Math.max(0, 100 - findings.size() * 15);
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Tables Audited : %d | Schema Score: %d/100 | Findings: %d%n",
            tablesAudited, score, findings.size()));
        sb.append("--------------------------------------------------\n");
        if (findings.isEmpty()) {
            sb.append("DDL passed naming, primary key, and FK-index checks.");
        } else {
            for (String f : findings) {
                sb.append(f).append("\n");
            }
        }
        reportArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ddl_schema_auditor::new); // EDT startup
    }
}