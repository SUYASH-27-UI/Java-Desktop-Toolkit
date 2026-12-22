import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class text_diff_inspector extends JFrame {
    private JTextArea beforeArea, afterArea, diffArea;

    public text_diff_inspector() {
        setTitle("Smart Text Diff Inspector");
        setSize(620, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("📝 SMART TEXT DIFF & PATCH INSPECTOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weighty = 0;
        add(title, gbc);

        beforeArea = createEditor("port=8080\ndebug=true\nretries=3");
        afterArea = createEditor("port=9090\nretries=3\nworkers=4");

        gbc.gridwidth = 1; gbc.gridy = 1; gbc.weighty = 0.8;
        add(wrapBox("Before", beforeArea), gbc);
        gbc.gridx = 1;
        add(wrapBox("After", afterArea), gbc);

        JButton diffBtn = new JButton("Compute Line Diff");
        diffBtn.setBackground(new Color(76, 175, 80));
        diffBtn.setForeground(Color.WHITE);
        diffBtn.setFont(new Font("Arial", Font.BOLD, 10));
        diffBtn.setFocusPainted(false);
        diffBtn.addActionListener(e -> computeDiff());
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.weighty = 0;
        add(diffBtn, gbc);

        diffArea = new JTextArea(8, 40);
        diffArea.setFont(new Font("Courier New", Font.BOLD, 11));
        diffArea.setBackground(new Color(45, 45, 45));
        diffArea.setForeground(new Color(0, 255, 204));
        diffArea.setEditable(false);
        gbc.gridy = 3; gbc.weighty = 1.2;
        add(wrapBox("Diff Output", diffArea), gbc);

        computeDiff();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JTextArea createEditor(String initial) {
        JTextArea area = new JTextArea(initial, 5, 26);
        area.setFont(new Font("Courier New", Font.PLAIN, 11));
        area.setBackground(new Color(45, 45, 45));
        area.setForeground(Color.WHITE);
        area.setCaretColor(new Color(0, 255, 204));
        return area;
    }

    private JPanel wrapBox(String heading, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout(3, 3));
        panel.setBackground(new Color(30, 30, 30));
        JLabel lbl = new JLabel(heading);
        lbl.setForeground(new Color(0, 255, 204));
        lbl.setFont(new Font("Arial", Font.BOLD, 9));
        panel.add(lbl, BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private void computeDiff() {
        String[] a = beforeArea.getText().split("\\R", -1);
        String[] b = afterArea.getText().split("\\R", -1);
        int m = a.length;
        int n = b.length;

        // LCS DP table for sequence alignment
        int[][] dp = new int[m + 1][n + 1];
        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {
                if (a[i].equals(b[j])) {
                    dp[i][j] = 1 + dp[i + 1][j + 1];
                } else {
                    dp[i][j] = Math.max(dp[i + 1][j], dp[i][j + 1]);
                }
            }
        }

        List<String> lines = new ArrayList<>();
        int added = 0;
        int removed = 0;
        int unchanged = 0;

        int i = 0;
        int j = 0;
        while (i < m && j < n) {
            if (a[i].equals(b[j])) {
                lines.add("  " + a[i]);
                unchanged++;
                i++;
                j++;
            } else if (dp[i + 1][j] >= dp[i][j + 1]) {
                lines.add("- " + a[i]);
                removed++;
                i++;
            } else {
                lines.add("+ " + b[j]);
                added++;
                j++;
            }
        }
        while (i < m) {
            lines.add("- " + a[i++]);
            removed++;
        }
        while (j < n) {
            lines.add("+ " + b[j++]);
            added++;
        }

        String header = String.format(
            "Summary: +%d added | -%d removed | %d unchanged%n----------------------------------------%n",
            added, removed, unchanged
        );
        diffArea.setText(header + String.join("\n", lines));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(text_diff_inspector::new);
    }
}