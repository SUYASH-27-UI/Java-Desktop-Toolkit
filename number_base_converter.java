import javax.swing.*;
import java.awt.*;

public class number_base_converter extends JFrame {
    private JTextField inputField;
    private JComboBox<String> baseBox;
    private JLabel resultLabel;

    public number_base_converter() {
        setTitle("Smart Number Base Converter");
        setSize(460, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🔢 SMART NUMBER BASE CONVERTER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Input Value:"), gbc);
        inputField = new JTextField("255", 14);
        inputField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(inputField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Source Base:"), gbc);
        baseBox = new JComboBox<>(new String[]{
            "Decimal (10)",
            "Binary (2)",
            "Octal (8)",
            "Hexadecimal (16)"
        });
        gbc.gridx = 1; add(baseBox, gbc);

        JButton convertBtn = new JButton("Convert Bases");
        convertBtn.setBackground(new Color(76, 175, 80));
        convertBtn.setForeground(Color.WHITE);
        convertBtn.setFont(new Font("Arial", Font.BOLD, 10));
        convertBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        convertBtn.addActionListener(e -> convertBases());
        add(convertBtn, gbc);

        resultLabel = new JLabel("<html>DEC: -- | BIN: --<br>OCT: -- | HEX: --</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 4;
        add(resultLabel, gbc);

        convertBases();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private int selectedRadix() {
        String item = (String) baseBox.getSelectedItem();
        if (item != null && item.startsWith("Binary")) {
            return 2;
        }
        if (item != null && item.startsWith("Octal")) {
            return 8;
        }
        if (item != null && item.startsWith("Hexadecimal")) {
            return 16;
        }
        return 10;
    }

    private void convertBases() {
        String raw = inputField.getText().trim();
        if (raw.isEmpty()) {
            resultLabel.setText("Error: Kripya valid value enter karein!");
            return;
        }

        int radix = selectedRadix();
        try {
            long value = Long.parseLong(raw, radix);
            String decStr = Long.toString(value, 10);
            String binStr = Long.toString(value, 2);
            String octStr = Long.toString(value, 8);
            String hexStr = Long.toString(value, 16).toUpperCase();

            resultLabel.setText(String.format(
                "<html>DEC: %s | HEX: %s<br>BIN: %s<br>OCT: %s</html>",
                decStr, hexStr, binStr, octStr
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Base " + radix + " ke hisaab se invalid number!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(number_base_converter::new);
    }
}