import javax.swing.*;
import java.awt.*;

public class thermal_budget_estimator extends JFrame {
    private final JTextField powerWField;
    private final JTextField rThetaField;
    private final JTextField ambientField;
    private final JTextField tjMaxField;
    private final JTextArea reportArea;

    public thermal_budget_estimator() {
        setTitle("Smart Thermal Budget Estimator");
        setSize(520, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🌡️ SMART THERMAL BUDGET & FAN ESTIMATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        powerWField = addInput(gbc, 1, "Sustained Power (W):", "45");
        rThetaField = addInput(gbc, 2, "Thermal Resistance Rθ (°C/W):", "0.85");
        ambientField = addInput(gbc, 3, "Ambient Temp (°C):", "28");
        tjMaxField = addInput(gbc, 4, "Max Junction Limit Tj (°C):", "95");

        JButton calcBtn = new JButton("Estimate Thermal Budget");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        calcBtn.addActionListener(e -> estimateThermal());
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        add(calcBtn, gbc);

        reportArea = new JTextArea(8, 40);
        reportArea.setFont(new Font("Courier New", Font.BOLD, 11));
        reportArea.setBackground(new Color(45, 45, 45));
        reportArea.setForeground(new Color(0, 255, 204));
        reportArea.setEditable(false);
        gbc.gridy = 6; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        add(new JScrollPane(reportArea), gbc);

        estimateThermal();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JTextField addInput(GridBagConstraints gbc, int row, String label, String defVal) {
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

    private void estimateThermal() {
        try {
            double watts = Double.parseDouble(powerWField.getText().trim());
            double rTheta = Double.parseDouble(rThetaField.getText().trim());
            double ambient = Double.parseDouble(ambientField.getText().trim());
            double tjMax = Double.parseDouble(tjMaxField.getText().trim());

            if (watts < 0 || rTheta <= 0) {
                reportArea.setText("Error: Power >= 0 aur Rθ > 0 hona chahiye.");
                return;
            }

            double deltaT = watts * rTheta;
            double estTemp = ambient + deltaT;
            double headroom = tjMax - estTemp;

            String status;
            int fanPwm;
            if (headroom < 0) {
                status = "THROTTLE RISK (Exceeds Tj_max)";
                fanPwm = 100;
            } else if (headroom < 10) {
                status = "WARM / NEAR LIMIT";
                fanPwm = 85;
            } else if (headroom < 25) {
                status = "BALANCED";
                fanPwm = 60;
            } else {
                status = "COOL HEADROOM";
                fanPwm = 35;
            }

            reportArea.setText(String.format(
                "Delta T (P*Rθ) : +%.2f °C%n"
                + "Est. Temp      : %.2f °C (Ambient %.1f °C)%n"
                + "Tj Headroom    : %.2f °C%n"
                + "Status         : %s%n"
                + "Suggested Fan  : ~%d%% PWM",
                deltaT, estTemp, ambient, headroom, status, fanPwm
            ));
        } catch (NumberFormatException ex) {
            reportArea.setText("Error: Kripya valid numeric thermal values enter karein.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(thermal_budget_estimator::new);
    }
}