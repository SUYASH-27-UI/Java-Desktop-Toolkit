import javax.swing.*;
import java.awt.*;

public class battery_charge_estimator extends JFrame {
    private JTextField capacityWhField, chargerWField, startPctField, targetPctField, effField;
    private JLabel resultLabel;

    public battery_charge_estimator() {
        setTitle("Smart Battery Charge Estimator");
        setSize(470, 410);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🔋 SMART BATTERY CHARGE ESTIMATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        capacityWhField = addRow(gbc, 1, "Battery Capacity (Wh):", "60");
        chargerWField = addRow(gbc, 2, "Charger Power (W):", "65");
        startPctField = addRow(gbc, 3, "Current Charge (%):", "20");
        targetPctField = addRow(gbc, 4, "Target Charge (%):", "85");
        effField = addRow(gbc, 5, "Efficiency (%):", "88");

        JButton calcBtn = new JButton("Estimate Charge Time");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> estimateCharge());
        add(calcBtn, gbc);

        resultLabel = new JLabel("<html>Delta Energy: -- Wh<br>Est. Time: --</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 7;
        add(resultLabel, gbc);

        estimateCharge();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JTextField addRow(GridBagConstraints gbc, int row, String text, String defaultVal) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        add(lbl, gbc);

        gbc.gridx = 1;
        JTextField field = new JTextField(defaultVal, 12);
        field.setFont(new Font("Courier New", Font.BOLD, 11));
        add(field, gbc);
        return field;
    }

    private void estimateCharge() {
        try {
            double capWh = Double.parseDouble(capacityWhField.getText().trim());
            double chargerW = Double.parseDouble(chargerWField.getText().trim());
            double startPct = Double.parseDouble(startPctField.getText().trim());
            double targetPct = Double.parseDouble(targetPctField.getText().trim());
            double effPct = Double.parseDouble(effField.getText().trim());

            if (capWh <= 0 || chargerW <= 0 || effPct <= 0 || effPct > 100) {
                resultLabel.setText("Error: Capacity, charger W > 0 aur efficiency 1-100 ke beech rakhein.");
                return;
            }
            if (startPct < 0 || targetPct > 100 || targetPct <= startPct) {
                resultLabel.setText("Error: Target % current % se zyada aur 0-100 ke beech hona chahiye.");
                return;
            }

            double deltaWh = capWh * ((targetPct - startPct) / 100.0);
            double effFactor = effPct / 100.0;
            double hours = deltaWh / (chargerW * effFactor);
            int totalMinutes = (int) Math.round(hours * 60.0);
            int hrs = totalMinutes / 60;
            int mins = totalMinutes % 60;
            double wallWh = deltaWh / effFactor;

            resultLabel.setText(String.format(
                "<html>Stored Gain: %.1f Wh | Wall Draw: %.1f Wh<br>Est. Charge Time: %dh %02dm</html>",
                deltaWh, wallWh, hrs, mins
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid numeric inputs enter karein.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(battery_charge_estimator::new);
    }
}