import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class bitwise_mask_inspector extends JFrame {
    private JTextField maskAField, maskBField;
    private JTextArea outputArea;

    public bitwise_mask_inspector() {
        setTitle("Smart Bitwise Mask Inspector");
        setSize(490, 390);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🧮 SMART BITWISE MASK INSPECTOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Mask A (dec or 0x..):"), gbc);
        maskAField = new JTextField("0x0D", 14);
        maskAField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(maskAField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Mask B (dec or 0x..):"), gbc);
        maskBField = new JTextField("0x07", 14);
        maskBField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(maskBField, gbc);

        JButton inspectBtn = new JButton("Inspect Bitwise Operations");
        inspectBtn.setBackground(new Color(76, 175, 80));
        inspectBtn.setForeground(Color.WHITE);
        inspectBtn.setFont(new Font("Arial", Font.BOLD, 10));
        inspectBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        inspectBtn.addActionListener(e -> inspectBits());
        add(inspectBtn, gbc);

        outputArea = new JTextArea(7, 34);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        gbc.gridy = 4; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        inspectBits();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private int parseIntFlexible(String raw) {
        String s = raw.trim().toLowerCase();
        if (s.startsWith("0x")) {
            return Integer.parseInt(s.substring(2), 16);
        }
        if (s.startsWith("0b")) {
            return Integer.parseInt(s.substring(2), 2);
        }
        return Integer.parseInt(s, 10);
    }

    private String toBin8(int val) {
        int masked = val & 0xff;
        return String.format("%8s", Integer.toBinaryString(masked)).replace(' ', '0');
    }

    private void inspectBits() {
        try {
            int a = parseIntFlexible(maskAField.getText());
            int b = parseIntFlexible(maskBField.getText());

            int andVal = a & b;
            int orVal = a | b;
            int xorVal = a ^ b;

            List<String> setBits = new ArrayList<>();
            for (int bit = 0; bit < 31; bit++) {
                if (((a >> bit) & 1) == 1) {
                    setBits.add("bit" + bit + "(1<<" + bit + ")");
                }
            }

            outputArea.setText(String.format(
                "A (%d / 0x%X) : %s%n"
                + "B (%d / 0x%X) : %s%n"
                + "Active Bits A : %s%n"
                + "A & B (AND)   : %d (0x%X) | %s%n"
                + "A | B (OR)    : %d (0x%X) | %s%n"
                + "A ^ B (XOR)   : %d (0x%X) | %s",
                a, a & 0xff, toBin8(a),
                b, b & 0xff, toBin8(b),
                setBits.isEmpty() ? "none" : String.join(", ", setBits),
                andVal, andVal & 0xff, toBin8(andVal),
                orVal, orVal & 0xff, toBin8(orVal),
                xorVal, xorVal & 0xff, toBin8(xorVal)
            ));
        } catch (NumberFormatException ex) {
            outputArea.setText("Error: Decimal, 0xHex, ya 0bBinary integer enter karein!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(bitwise_mask_inspector::new);
    }
}