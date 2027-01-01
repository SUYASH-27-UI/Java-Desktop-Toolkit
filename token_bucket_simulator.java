import javax.swing.*;
import java.awt.*;

public class token_bucket_simulator extends JFrame {
    private final JTextField refillField;
    private final JTextField capacityField;
    private final JTextField arrivalRateField;
    private final JTextField secondsField;
    private final JTextArea reportArea;

    public token_bucket_simulator() {
        setTitle("Smart Token Bucket Rate-Limiter Simulator");
        setSize(540, 430);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🪣 SMART TOKEN BUCKET SIMULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        refillField = addRow(gbc, 1, "Refill Rate (tokens/sec):", "25");
        capacityField = addRow(gbc, 2, "Burst Capacity (max tokens):", "60");
        arrivalRateField = addRow(gbc, 3, "Arrival Rate (req/sec):", "40");
        secondsField = addRow(gbc, 4, "Window (seconds):", "10");

        JButton simBtn = new JButton("Simulate Traffic Window");
        simBtn.setBackground(new Color(76, 175, 80));
        simBtn.setForeground(Color.WHITE);
        simBtn.setFont(new Font("Arial", Font.BOLD, 10));
        simBtn.setFocusPainted(false);
        simBtn.addActionListener(e -> simulateBucket());
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(simBtn, gbc);

        reportArea = new JTextArea(10, 42);
        reportArea.setFont(new Font("Courier New", Font.BOLD, 11));
        reportArea.setBackground(new Color(45, 45, 45));
        reportArea.setForeground(new Color(0, 255, 204));
        reportArea.setEditable(false);
        gbc.gridy = 6; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(reportArea), gbc);

        simulateBucket();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JTextField addRow(GridBagConstraints gbc, int row, String label, String defVal) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(Color.WHITE);
        add(lbl, gbc);

        gbc.gridx = 1;
        JTextField tf = new JTextField(defVal, 12);
        tf.setFont(new Font("Courier New", Font.BOLD, 11));
        add(tf, gbc);
        return tf;
    }

    private void simulateBucket() {
        try {
            double refill = Double.parseDouble(refillField.getText().trim());
            double capacity = Double.parseDouble(capacityField.getText().trim());
            double arrival = Double.parseDouble(arrivalRateField.getText().trim());
            int seconds = Integer.parseInt(secondsField.getText().trim());

            if (refill <= 0 || capacity <= 0 || arrival < 0 || seconds < 1 || seconds > 3600) {
                reportArea.setText("Error: refill > 0, capacity > 0, arrival >= 0, window 1..3600s rakhein.");
                return;
            }

            double tokens = capacity;
            long totalReq = 0;
            long allowed = 0;
            long rejected = 0;

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Bucket: cap=%.0f, refill=%.1f/s | Arrival: %.1f/s%n",
                capacity, refill, arrival));
            sb.append("--------------------------------------------------\n");

            for (int t = 1; t <= seconds; t++) {
                tokens = Math.min(capacity, tokens + refill);
                long reqThisSec = Math.round(arrival);
                totalReq += reqThisSec;

                long granted = Math.min(reqThisSec, (long) Math.floor(tokens));
                tokens -= granted;
                long dropped = reqThisSec - granted;

                allowed += granted;
                rejected += dropped;

                if (t <= 12 || t == seconds) {
                    sb.append(String.format("t=%02ds | req=%3d | 200=%3d | 429=%3d | rem=%.1f%n",
                        t, reqThisSec, granted, dropped, tokens));
                }
            }

            double passRate = totalReq == 0 ? 100.0 : (allowed * 100.0) / totalReq;
            sb.append("--------------------------------------------------\n");
            sb.append(String.format("Total=%d | Allowed(200)=%d | Rejected(429)=%d (%.1f%% pass)",
                totalReq, allowed, rejected, passRate));
            reportArea.setText(sb.toString());
        } catch (NumberFormatException ex) {
            reportArea.setText("Error: Valid numeric values enter karein.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(token_bucket_simulator::new);
    }
}