import javax.swing.*;
import java.awt.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class epoch_timestamp_converter extends JFrame {
    private JTextField epochField, dateTimeField;
    private JTextArea resultArea;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public epoch_timestamp_converter() {
        setTitle("Smart Unix Epoch Timestamp Converter");
        setSize(490, 390);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("⏱️ SMART UNIX EPOCH TIMESTAMP CONVERTER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 3;
        add(title, gbc);

        // Row 1: Epoch -> Date
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.weightx = 0;
        add(createLabel("Unix Epoch (s/ms):"), gbc);

        epochField = new JTextField(String.valueOf(Instant.now().getEpochSecond()), 16);
        epochField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(epochField, gbc);

        JButton toDateBtn = new JButton("To Date");
        toDateBtn.setBackground(new Color(76, 175, 80));
        toDateBtn.setForeground(Color.WHITE);
        toDateBtn.setFont(new Font("Arial", Font.BOLD, 9));
        toDateBtn.setFocusPainted(false);
        toDateBtn.addActionListener(e -> epochToDate());
        gbc.gridx = 2; gbc.weightx = 0;
        add(toDateBtn, gbc);

        // Row 2: Date -> Epoch
        gbc.gridx = 0; gbc.gridy = 2;
        add(createLabel("UTC Date-Time:"), gbc);

        dateTimeField = new JTextField(LocalDateTime.now(ZoneOffset.UTC).format(FMT), 16);
        dateTimeField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; gbc.weightx = 1.0;
        add(dateTimeField, gbc);

        JButton toEpochBtn = new JButton("To Epoch");
        toEpochBtn.setBackground(new Color(33, 150, 243));
        toEpochBtn.setForeground(Color.WHITE);
        toEpochBtn.setFont(new Font("Arial", Font.BOLD, 9));
        toEpochBtn.setFocusPainted(false);
        toEpochBtn.addActionListener(e -> dateToEpoch());
        gbc.gridx = 2; gbc.weightx = 0;
        add(toEpochBtn, gbc);

        // Row 3: Now button
        JButton nowBtn = new JButton("Load Current Timestamp");
        nowBtn.setBackground(new Color(255, 152, 0));
        nowBtn.setForeground(Color.WHITE);
        nowBtn.setFont(new Font("Arial", Font.BOLD, 10));
        nowBtn.setFocusPainted(false);
        nowBtn.addActionListener(e -> loadNow());
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 3;
        add(nowBtn, gbc);

        // Row 4: Output area
        resultArea = new JTextArea(5, 34);
        resultArea.setFont(new Font("Courier New", Font.BOLD, 11));
        resultArea.setBackground(new Color(45, 45, 45));
        resultArea.setForeground(new Color(0, 255, 204));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        gbc.gridy = 4; gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;
        add(new JScrollPane(resultArea), gbc);

        epochToDate();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void loadNow() {
        Instant now = Instant.now();
        epochField.setText(String.valueOf(now.getEpochSecond()));
        dateTimeField.setText(LocalDateTime.ofInstant(now, ZoneOffset.UTC).format(FMT));
        epochToDate();
    }

    private void epochToDate() {
        String raw = epochField.getText().trim();
        try {
            long val = Long.parseLong(raw);
            // Auto-detect milliseconds vs seconds
            boolean isMillis = Math.abs(val) >= 1_000_000_000_00L;
            Instant instant = isMillis ? Instant.ofEpochMilli(val) : Instant.ofEpochSecond(val);

            String utcStr = LocalDateTime.ofInstant(instant, ZoneOffset.UTC).format(FMT);
            String localStr = LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).format(FMT);

            resultArea.setText(String.format(
                "Detected Unit : %s%nUTC Time      : %s UTC%nLocal Time    : %s (%s)%nEpoch Seconds : %d",
                isMillis ? "Milliseconds" : "Seconds",
                utcStr,
                localStr,
                ZoneId.systemDefault().getId(),
                instant.getEpochSecond()
            ));
        } catch (NumberFormatException ex) {
            resultArea.setText("Error: Valid integer Unix epoch seconds ya milliseconds enter karein!");
        }
    }

    private void dateToEpoch() {
        String raw = dateTimeField.getText().trim();
        try {
            LocalDateTime ldt = LocalDateTime.parse(raw, FMT);
            Instant instant = ldt.toInstant(ZoneOffset.UTC);
            resultArea.setText(String.format(
                "Input UTC     : %s UTC%nEpoch Seconds : %d%nEpoch Millis  : %d",
                raw, instant.getEpochSecond(), instant.toEpochMilli()
            ));
        } catch (DateTimeParseException ex) {
            resultArea.setText("Error: Format 'yyyy-MM-dd HH:mm:ss' use karein (e.g. 2026-12-14 12:30:00).");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(epoch_timestamp_converter::new);
    }
}