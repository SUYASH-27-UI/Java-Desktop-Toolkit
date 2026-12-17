import javax.swing.*;
import java.awt.*;

public class caesar_cipher_tool extends JFrame {
    private JTextField shiftField;
    private JTextArea inputArea, outputArea;

    public caesar_cipher_tool() {
        setTitle("Smart Caesar & ROT13 Cipher Tool");
        setSize(490, 410);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🔐 SMART CAESAR & ROT13 CIPHER TOOL", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weighty = 0;
        add(title, gbc);

        JPanel shiftRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        shiftRow.setBackground(new Color(30, 30, 30));
        JLabel shiftLbl = new JLabel("Shift Key (0-25):");
        shiftLbl.setForeground(Color.WHITE);
        shiftField = new JTextField("3", 5);
        shiftField.setFont(new Font("Courier New", Font.BOLD, 11));

        JButton rot13Btn = new JButton("Set ROT13 (13)");
        rot13Btn.setBackground(new Color(255, 152, 0));
        rot13Btn.setForeground(Color.WHITE);
        rot13Btn.setFont(new Font("Arial", Font.BOLD, 9));
        rot13Btn.setFocusPainted(false);
        rot13Btn.addActionListener(e -> {
            shiftField.setText("13");
            transformText(13);
        });

        shiftRow.add(shiftLbl);
        shiftRow.add(shiftField);
        shiftRow.add(rot13Btn);
        gbc.gridy = 1; gbc.weighty = 0;
        add(shiftRow, gbc);

        inputArea = new JTextArea("Hello Swing 2026!", 4, 32);
        inputArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        inputArea.setBackground(new Color(45, 45, 45));
        inputArea.setForeground(Color.WHITE);
        inputArea.setCaretColor(new Color(0, 255, 204));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        gbc.gridy = 2; gbc.weighty = 1.0;
        add(new JScrollPane(inputArea), gbc);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        actionRow.setBackground(new Color(30, 30, 30));

        JButton encBtn = new JButton("Encrypt");
        encBtn.setBackground(new Color(76, 175, 80));
        encBtn.setForeground(Color.WHITE);
        encBtn.setFont(new Font("Arial", Font.BOLD, 10));
        encBtn.setFocusPainted(false);
        encBtn.addActionListener(e -> runWithShift(true));

        JButton decBtn = new JButton("Decrypt");
        decBtn.setBackground(new Color(33, 150, 243));
        decBtn.setForeground(Color.WHITE);
        decBtn.setFont(new Font("Arial", Font.BOLD, 10));
        decBtn.setFocusPainted(false);
        decBtn.addActionListener(e -> runWithShift(false));

        actionRow.add(encBtn);
        actionRow.add(decBtn);
        gbc.gridy = 3; gbc.weighty = 0;
        add(actionRow, gbc);

        outputArea = new JTextArea(4, 32);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        gbc.gridy = 4; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        runWithShift(true);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void runWithShift(boolean encrypt) {
        try {
            int rawShift = Integer.parseInt(shiftField.getText().trim());
            int effectiveShift = encrypt ? rawShift : -rawShift;
            transformText(effectiveShift);
        } catch (NumberFormatException ex) {
            outputArea.setText("Error: Shift key ke liye valid integer (0-25) enter karein!");
        }
    }

    private void transformText(int shift) {
        String text = inputArea.getText();
        int normShift = ((shift % 26) + 26) % 26;
        StringBuilder sb = new StringBuilder(text.length());

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch >= 'A' && ch <= 'Z') {
                sb.append((char) ('A' + (ch - 'A' + normShift) % 26));
            } else if (ch >= 'a' && ch <= 'z') {
                sb.append((char) ('a' + (ch - 'a' + normShift) % 26));
            } else {
                sb.append(ch);
            }
        }
        outputArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(caesar_cipher_tool::new);
    }
}