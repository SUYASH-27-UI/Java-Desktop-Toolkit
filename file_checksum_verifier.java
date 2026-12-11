import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;

public class file_checksum_verifier extends JFrame {
    private JTextField filePathField, expectedHashField;
    private JComboBox<String> algoBox;
    private JTextArea resultArea;
    private File selectedFile;

    public file_checksum_verifier() {
        setTitle("Smart File Checksum & Verifier");
        setSize(500, 390);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🛡️ SMART FILE CHECKSUM & VERIFIER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.weightx = 0;
        add(createLabel("Target File:"), gbc);

        filePathField = new JTextField("No file selected...", 18);
        filePathField.setEditable(false);
        filePathField.setFont(new Font("Courier New", Font.PLAIN, 10));
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(filePathField, gbc);

        JButton browseBtn = new JButton("Browse");
        browseBtn.setBackground(new Color(33, 150, 243));
        browseBtn.setForeground(Color.WHITE);
        browseBtn.setFont(new Font("Arial", Font.BOLD, 9));
        browseBtn.setFocusPainted(false);
        browseBtn.addActionListener(e -> chooseFile());
        gbc.gridx = 2; gbc.weightx = 0;
        add(browseBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        add(createLabel("Algorithm:"), gbc);

        algoBox = new JComboBox<>(new String[]{"SHA-256", "SHA-512", "SHA-1", "MD5"});
        gbc.gridx = 1; gbc.gridwidth = 2;
        add(algoBox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        add(createLabel("Expected Hash:"), gbc);

        expectedHashField = new JTextField("", 20);
        expectedHashField.setFont(new Font("Courier New", Font.PLAIN, 10));
        gbc.gridx = 1; gbc.gridwidth = 2;
        add(expectedHashField, gbc);

        JButton hashBtn = new JButton("Compute & Verify Checksum");
        hashBtn.setBackground(new Color(76, 175, 80));
        hashBtn.setForeground(Color.WHITE);
        hashBtn.setFont(new Font("Arial", Font.BOLD, 10));
        hashBtn.setFocusPainted(false);
        hashBtn.addActionListener(e -> computeChecksum());
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 3;
        add(hashBtn, gbc);

        resultArea = new JTextArea(5, 34);
        resultArea.setFont(new Font("Courier New", Font.BOLD, 11));
        resultArea.setBackground(new Color(45, 45, 45));
        resultArea.setForeground(new Color(0, 255, 204));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        gbc.gridy = 5; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        add(new JScrollPane(resultArea), gbc);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            filePathField.setText(selectedFile.getAbsolutePath());
        }
    }

    private void computeChecksum() {
        if (selectedFile == null || !selectedFile.isFile()) {
            resultArea.setText("Error: Pehle 'Browse' se koi valid file select karein!");
            return;
        }

        String algo = (String) algoBox.getSelectedItem();
        try (FileInputStream fis = new FileInputStream(selectedFile)) {
            MessageDigest digest = MessageDigest.getInstance(algo);
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }

            byte[] hashBytes = digest.digest();
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b & 0xff));
            }

            String computed = hex.toString();
            String expected = expectedHashField.getText().trim().toLowerCase();
            String status;
            if (expected.isEmpty()) {
                status = "Status: Hash computed (no expected hash provided).";
            } else if (computed.equals(expected)) {
                status = "Status: MATCHED (File integrity verified!)";
            } else {
                status = "Status: MISMATCH (Hash does not match expected value!)";
            }

            resultArea.setText(String.format(
                "File : %s (%d bytes)%nAlgo : %s%nHash : %s%n%s",
                selectedFile.getName(), selectedFile.length(), algo, computed, status
            ));
        } catch (Exception ex) {
            resultArea.setText("Error reading file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(file_checksum_verifier::new);
    }
}