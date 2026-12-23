import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class csv_column_profiler extends JFrame {
    private JTextField fileField, colIndexField;
    private JTextArea sampleArea, reportArea;
    private File selectedFile;

    public csv_column_profiler() {
        setTitle("Smart CSV Column Profiler");
        setSize(580, 470);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("📊 SMART CSV COLUMN PROFILER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3; gbc.weighty = 0;
        add(title, gbc);

        gbc.gridwidth = 1; gbc.gridy = 1; gbc.weighty = 0;
        JLabel fLbl = new JLabel("CSV File:");
        fLbl.setForeground(Color.WHITE);
        add(fLbl, gbc);

        fileField = new JTextField("(Using inline sample below)", 22);
        fileField.setEditable(false);
        fileField.setFont(new Font("Courier New", Font.PLAIN, 10));
        gbc.gridx = 1;
        add(fileField, gbc);

        JButton browseBtn = new JButton("Browse");
        browseBtn.setBackground(new Color(33, 150, 243));
        browseBtn.setForeground(Color.WHITE);
        browseBtn.setFont(new Font("Arial", Font.BOLD, 9));
        browseBtn.setFocusPainted(false);
        browseBtn.addActionListener(e -> chooseFile());
        gbc.gridx = 2;
        add(browseBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        JLabel cLbl = new JLabel("Column Index (0-based):");
        cLbl.setForeground(Color.WHITE);
        add(cLbl, gbc);

        colIndexField = new JTextField("1", 6);
        colIndexField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; gbc.gridwidth = 2;
        add(colIndexField, gbc);

        sampleArea = new JTextArea(
            "id,latency_ms\n1,120\n2,135\n3,\n4,128\n5,142\n6,980\n7,131\n8,125",
            5,
            40
        );
        sampleArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        sampleArea.setBackground(new Color(45, 45, 45));
        sampleArea.setForeground(Color.WHITE);
        sampleArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3; gbc.weighty = 0.8;
        add(new JScrollPane(sampleArea), gbc);

        JButton runBtn = new JButton("Profile Column");
        runBtn.setBackground(new Color(76, 175, 80));
        runBtn.setForeground(Color.WHITE);
        runBtn.setFont(new Font("Arial", Font.BOLD, 10));
        runBtn.setFocusPainted(false);
        runBtn.addActionListener(e -> profileColumn());
        gbc.gridy = 4; gbc.weighty = 0;
        add(runBtn, gbc);

        reportArea = new JTextArea(7, 40);
        reportArea.setFont(new Font("Courier New", Font.BOLD, 11));
        reportArea.setBackground(new Color(45, 45, 45));
        reportArea.setForeground(new Color(0, 255, 204));
        reportArea.setEditable(false);
        gbc.gridy = 5; gbc.weighty = 1.2;
        add(new JScrollPane(reportArea), gbc);

        profileColumn();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            fileField.setText(selectedFile.getAbsolutePath());
            try {
                String content = Files.readString(selectedFile.toPath());
                sampleArea.setText(content);
                profileColumn();
            } catch (Exception ex) {
                reportArea.setText("Error reading CSV: " + ex.getMessage());
            }
        }
    }

    private double percentile(List<Double> sorted, double q) {
        double pos = q * (sorted.size() - 1);
        int lo = (int) Math.floor(pos);
        int hi = (int) Math.ceil(pos);
        if (lo == hi) {
            return sorted.get(lo);
        }
        return sorted.get(lo) + (pos - lo) * (sorted.get(hi) - sorted.get(lo));
    }

    private void profileColumn() {
        int colIdx;
        try {
            colIdx = Integer.parseInt(colIndexField.getText().trim());
            if (colIdx < 0) {
                reportArea.setText("Error: Column index 0 ya usse bada hona chahiye.");
                return;
            }
        } catch (NumberFormatException ex) {
            reportArea.setText("Error: Valid integer column index enter karein.");
            return;
        }

        String[] lines = sampleArea.getText().split("\\R");
        if (lines.length <= 1) {
            reportArea.setText("Error: Header aur kam se kam ek data row zaroori hai.");
            return;
        }

        String[] headers = lines[0].split(",", -1);
        String colName = colIdx < headers.length ? headers[colIdx].trim() : "col_" + colIdx;

        int emptyCount = 0;
        int nonNumeric = 0;
        List<Double> values = new ArrayList<>();

        for (int i = 1; i < lines.length; i++) {
            String row = lines[i].trim();
            if (row.isEmpty()) {
                continue;
            }
            String[] cells = row.split(",", -1);
            if (colIdx >= cells.length || cells[colIdx].trim().isEmpty()) {
                emptyCount++;
                continue;
            }
            try {
                values.add(Double.parseDouble(cells[colIdx].trim()));
            } catch (NumberFormatException ex) {
                nonNumeric++;
            }
        }

        if (values.isEmpty()) {
            reportArea.setText(String.format(
                "Column: %s | Numeric rows: 0 | Empty: %d | Non-numeric: %d",
                colName, emptyCount, nonNumeric
            ));
            return;
        }

        Collections.sort(values);
        double sum = 0.0;
        for (double v : values) {
            sum += v;
        }
        double mean = sum / values.size();
        double min = values.get(0);
        double max = values.get(values.size() - 1);
        double median = percentile(values, 0.5);
        double q1 = percentile(values, 0.25);
        double q3 = percentile(values, 0.75);
        double iqr = q3 - q1;
        double lower = q1 - 1.5 * iqr;
        double upper = q3 + 1.5 * iqr;

        List<Double> outliers = new ArrayList<>();
        for (double v : values) {
            if (v < lower || v > upper) {
                outliers.add(v);
            }
        }

        reportArea.setText(String.format(
            "Column       : %s (index %d)%n"
            + "Numeric Rows : %d | Empty: %d | Non-numeric: %d%n"
            + "Min / Max    : %.2f / %.2f%n"
            + "Mean / Median: %.2f / %.2f%n"
            + "IQR Outliers : %d %s",
            colName, colIdx,
            values.size(), emptyCount, nonNumeric,
            min, max,
            mean, median,
            outliers.size(), outliers.isEmpty() ? "" : outliers.toString()
        ));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(csv_column_profiler::new);
    }
}