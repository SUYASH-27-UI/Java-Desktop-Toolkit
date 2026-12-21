import javax.swing.*;
import java.awt.*;

public class salary_tax_estimator extends JFrame {
    private JTextField ctcField, retiralPctField, stdDedField, taxRatePctField;
    private JLabel resultLabel;

    public salary_tax_estimator() {
        setTitle("Smart Salary CTC Breakdown Estimator");
        setSize(480, 390);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("💼 SMART SALARY CTC BREAKDOWN ESTIMATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        ctcField = addField(gbc, 1, "Annual CTC:", "900000");
        retiralPctField = addField(gbc, 2, "Retiral / PF Deduction (%):", "6.0");
        stdDedField = addField(gbc, 3, "Standard Deduction:", "75000");
        taxRatePctField = addField(gbc, 4, "Effective Tax Rate (%):", "12.0");

        JButton calcBtn = new JButton("Calculate Take-Home");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> calculateSalary());
        add(calcBtn, gbc);

        resultLabel = new JLabel(
            "<html>Taxable Income: --<br>Est. Tax: -- | Annual Net: --<br>Monthly In-Hand: --</html>",
            JLabel.CENTER
        );
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 6;
        add(resultLabel, gbc);

        calculateSalary();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JTextField addField(GridBagConstraints gbc, int row, String label, String defaultVal) {
        gbc.gridx = 0; gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(Color.WHITE);
        add(lbl, gbc);

        gbc.gridx = 1;
        JTextField tf = new JTextField(defaultVal, 14);
        tf.setFont(new Font("Courier New", Font.BOLD, 11));
        add(tf, gbc);
        return tf;
    }

    private void calculateSalary() {
        try {
            double ctc = Double.parseDouble(ctcField.getText().trim());
            double retiralPct = Double.parseDouble(retiralPctField.getText().trim());
            double stdDed = Double.parseDouble(stdDedField.getText().trim());
            double taxRatePct = Double.parseDouble(taxRatePctField.getText().trim());

            if (ctc <= 0 || retiralPct < 0 || stdDed < 0 || taxRatePct < 0 || retiralPct >= 100 || taxRatePct >= 100) {
                resultLabel.setText("Error: CTC > 0 aur percentages 0-99 ke beech rakhein.");
                return;
            }

            double retiralDed = ctc * (retiralPct / 100.0);
            double taxableIncome = Math.max(0.0, ctc - retiralDed - stdDed);
            double estTax = taxableIncome * (taxRatePct / 100.0);
            double annualNet = ctc - retiralDed - estTax;
            double monthlyNet = annualNet / 12.0;

            resultLabel.setText(String.format(
                "<html>Taxable: %.2f | Est. Tax: %.2f<br>Annual Net: %.2f<br>Monthly In-Hand: %.2f</html>",
                taxableIncome, estTax, annualNet, monthlyNet
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid numeric salary inputs enter karein.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(salary_tax_estimator::new);
    }
}