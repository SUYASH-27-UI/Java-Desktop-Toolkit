import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class regex_pattern_tester extends JFrame {
    private JTextField patternField;
    private JCheckBox ignoreCaseBox;
    private JTextArea sampleArea, resultArea;

    public regex_pattern_tester() {
        setTitle("Smart Regex Pattern Tester");
        setSize(490, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🔎 SMART REGEX PATTERN TESTER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3; gbc.weighty = 0;
        add(title, gbc);

        JLabel patLbl = new JLabel("Regex:");
        patLbl.setForeground(Color.WHITE);
        gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0;
        add(patLbl, gbc);

        patternField = new JTextField("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b");
        patternField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(patternField, gbc);

        ignoreCaseBox = new JCheckBox("Ignore Case");
        ignoreCaseBox.setBackground(new Color(30, 30, 30));
        ignoreCaseBox.setForeground(new Color(0, 255, 204));
        ignoreCaseBox.setFont(new Font("Arial", Font.BOLD, 9));
        gbc.gridx = 2; gbc.weightx = 0;
        add(ignoreCaseBox, gbc);

        sampleArea = new JTextArea(
            "Contact dev.team@example.org or support@utility.in for desktop tools.",
            4,
            30
        );
        sampleArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        sampleArea.setBackground(new Color(45, 45, 45));
        sampleArea.setForeground(Color.WHITE);
        sampleArea.setCaretColor(new Color(0, 255, 204));
        sampleArea.setLineWrap(true);
        sampleArea.setWrapStyleWord(true);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(sampleArea), gbc);

        JButton testBtn = new JButton("Find Matches");
        testBtn.setBackground(new Color(76, 175, 80));
        testBtn.setForeground(Color.WHITE);
        testBtn.setFont(new Font("Arial", Font.BOLD, 10));
        testBtn.setFocusPainted(false);
        testBtn.addActionListener(e -> findMatches());
        gbc.gridy = 3; gbc.weighty = 0;
        add(testBtn, gbc);

        resultArea = new JTextArea(5, 30);
        resultArea.setFont(new Font("Courier New", Font.BOLD, 11));
        resultArea.setBackground(new Color(45, 45, 45));
        resultArea.setForeground(new Color(0, 255, 204));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        gbc.gridy = 4; gbc.weighty = 1.0;
        add(new JScrollPane(resultArea), gbc);

        findMatches();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void findMatches() {
        String regex = patternField.getText();
        String text = sampleArea.getText();

        if (regex.isEmpty()) {
            resultArea.setText("Error: Kripya regex pattern enter karein.");
            return;
        }

        int flags = ignoreCaseBox.isSelected() ? Pattern.CASE_INSENSITIVE : 0;
        try {
            Pattern compiled = Pattern.compile(regex, flags);
            Matcher matcher = compiled.matcher(text);
            List<String> hits = new ArrayList<>();

            while (matcher.find()) {
                hits.add(matcher.group());
            }

            if