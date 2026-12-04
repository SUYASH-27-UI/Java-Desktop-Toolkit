import javax.swing.*;
import java.awt.*;
import java.security.SecureRandom;
import java.util.UUID;

public class uuid_token_generator extends JFrame {
    private JComboBox<String> modeBox;
    private JTextField bytesField, countField;
    private JTextArea outputArea;
    private final SecureRandom secureRandom = new SecureRandom();

    public uuid_token_generator() {
        setTitle("Smart UUID & Token Generator");
        setSize(460, 390);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🆔 SMART UUID & TOKEN GENERATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Mode:"), gbc);
        modeBox = new JComboBox<>(new String[]{"UUIDv4", "Hex Token"});
        gbc.gridx = 1; add(modeBox, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Byte Length (4-64):"), gbc);
        bytesField = new JTextField("16", 10);
        bytesField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(bytesField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(createLabel("Count (1-20):"), gbc);
        countField = new JTextField("5", 10);
        countField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(countField, gbc);

        JButton genBtn = new JButton("Generate Values");
        genBtn.setBackground(new Color(76, 175, 80));
        genBtn.setForeground(Color.WHITE);
        genBtn.setFont(new Font("Arial", Font.BOLD, 10));
        genBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        genBtn.addActionListener(e -> generateValues());
        add(genBtn, gbc);

        outputArea = new JTextArea(6, 30);
        outputArea.setFont(new Font("Courier New", Font.BOLD, 11));
        outputArea.setBackground(new Color(45, 45, 45));
        outputArea.setForeground(new Color(0, 255, 204));
        outputArea.setEditable(false);
        gbc.gridy = 5; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(outputArea), gbc);

        generateValues();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private String randomHex(int byteLength) {
        byte[] buf = new byte[byteLength];
        secureRandom.nextBytes(buf);
        StringBuilder sb = new StringBuilder(byteLength * 2);
        for (byte b : buf) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    private void generateValues() {
        try {
            int nBytes = Integer.parseInt(bytesField.getText().trim());
            int count = Integer.parseInt(countField.getText().trim());

            if (nBytes < 4 || nBytes > 64) {
                outputArea.setText("Error: Byte length 4 se 64 ke beech honi chahiye.");
                return;
            }
            if (count < 1 || count > 20) {
                outputArea.setText("Error: Count 1 se 20 ke beech hona chahiye.");
                return;
            }

            String mode = (String) modeBox.getSelectedItem();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < count; i++) {
                if ("UUIDv4".equals(mode)) {
                    sb.append(UUID.randomUUID().toString());
                } else {
                    sb.append(randomHex(nBytes));
                }
                if (i + 1 < count) {
                    sb.append('\n');
                }
            }
            outputArea.setText(sb.toString());
        } catch (NumberFormatException ex) {
            outputArea.setText("Error: Valid integer byte length aur count enter karein.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(uuid_token_generator::new);
    }
}