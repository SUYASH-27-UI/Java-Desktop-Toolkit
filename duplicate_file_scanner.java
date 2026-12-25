import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.List;
import java.util.stream.Stream;

public class duplicate_file_scanner extends JFrame {
    private JTextField dirField;
    private JTextArea reportArea;
    private JButton scanBtn;
    private File selectedDir;

    public duplicate_file_scanner() {
        setTitle("Smart Duplicate File Scanner");
        setSize(620, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🗂️ SMART DUPLICATE FILE SCANNER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3; gbc.weighty = 0;
        add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1;
        JLabel dLbl = new JLabel("Folder:");
        dLbl.setForeground(Color.WHITE);
        add(dLbl, gbc);

        dirField = new JTextField("Select a directory to scan...", 24);
        dirField.setEditable(false);
        dirField.setFont(new Font("Courier New", Font.PLAIN, 10));
        gbc.gridx = 1;
        add(dirField, gbc);

        JButton chooseBtn = new JButton("Choose Folder");
        chooseBtn.setBackground(new Color(33, 150, 243));
        chooseBtn.setForeground(Color.WHITE);
        chooseBtn.setFont(new Font("Arial", Font.BOLD, 9));
        chooseBtn.setFocusPainted(false);
        chooseBtn.addActionListener(e -> chooseDirectory());
        gbc.gridx = 2;
        add(chooseBtn, gbc);

        scanBtn = new JButton("Scan Size Buckets & SHA-256");
        scanBtn.setBackground(new Color(76, 175, 80));
        scanBtn.setForeground(Color.WHITE);
        scanBtn.setFont(new Font("Arial", Font.BOLD, 10));
        scanBtn.setFocusPainted(false);
        scanBtn.addActionListener(e -> startScan());
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        add(scanBtn, gbc);

        reportArea = new JTextArea(12, 44);
        reportArea.setFont(new Font("Courier New", Font.BOLD, 11));
        reportArea.setBackground(new Color(45, 45, 45));
        reportArea.setForeground(new Color(0, 255, 204));
        reportArea.setEditable(false);
        gbc.gridy = 3; gbc.weighty = 1.0;
        add(new JScrollPane(reportArea), gbc);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void chooseDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedDir = chooser.getSelectedFile();
            dirField.setText(selectedDir.getAbsolutePath());
        }
    }

    private void startScan() {
        if (selectedDir == null || !selectedDir.isDirectory()) {
            reportArea.setText("Error: Pehle 'Choose Folder' se koi valid directory select karein.");
            return;
        }
        scanBtn.setEnabled(false);
        reportArea.setText("Scanning files...\n");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return scanDuplicates(selectedDir.toPath());
            }

            @Override
            protected void done() {
                try {
                    reportArea.setText(get());
                } catch (Exception ex) {
                    reportArea.setText("Scan failed: " + ex.getMessage());
                } finally {
                    scanBtn.setEnabled(true);
                }
            }
        }.execute();
    }

    private String scanDuplicates(Path root) {
        Map<Long, List<Path>> sizeBuckets = new HashMap<>();
        int totalFiles = 0;

        try (Stream<Path> walk = Files.walk(root)) {
            List<Path> files = walk.filter(Files::isRegularFile).toList();
            totalFiles = files.size();
            for (Path p : files) {
                long size = Files.size(p);
                if (size > 0) {
                    sizeBuckets.computeIfAbsent(size, k -> new ArrayList<>()).add(p);
                }
            }
        } catch (Exception ex) {
            return "Error walking directory: " + ex.getMessage();
        }

        Map<String, List<Path>> hashGroups = new LinkedHashMap<>();
        int candidateBuckets = 0;

        for (Map.Entry<Long, List<Path>> entry : sizeBuckets.entrySet()) {
            if (entry.getValue().size() < 2) {
                continue;
            }
            candidateBuckets++;
            for (Path file : entry.getValue()) {
                String hash = sha256(file);
                if (hash != null) {
                    hashGroups.computeIfAbsent(hash, k -> new ArrayList<>()).add(file);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format(
            "Scanned Files : %d | Size Buckets (>=2): %d%n",
            totalFiles, candidateBuckets
        ));

        int dupGroups = 0;
        long reclaimableBytes = 0;

        for (Map.Entry<String, List<Path>> entry : hashGroups.entrySet()) {
            List<Path> group = entry.getValue();
            if (group.size() < 2) {
                continue;
            }
            dupGroups++;
            long fileSize = 0;
            try {
                fileSize = Files.size(group.get(0));
            } catch (Exception ignored) {
            }
            reclaimableBytes += fileSize * (group.size() - 1L);

            sb.append(String.format("%n[DUP #%d] SHA-256: %.12s... (%d copies, %d B each)%n",
                dupGroups, entry.getKey(), group.size(), fileSize));
            for (Path p : group) {
                sb.append("  - ").append(p.toAbsolutePath()).append("\n");
            }
        }

        if (dupGroups == 0) {
            sb.append("\nNo exact SHA-256 duplicate files found.");
        } else {
            sb.append(String.format("%nDuplicate Groups: %d | Reclaimable: %.2f KB%n",
                dupGroups, reclaimableBytes / 1024.0));
        }
        return sb.toString();
    }

    private String sha256(Path file) {
        try (InputStream is = Files.newInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) {
                md.update(buf, 0, n);
            }
            byte[] digest = md.digest();
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                hex.append(String.format("%02x", b & 0xff));
            }
            return hex.toString();
        } catch (Exception ex) {
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(duplicate_file_scanner::new);
    }
}