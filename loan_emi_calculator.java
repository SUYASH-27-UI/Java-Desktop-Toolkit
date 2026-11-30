import javax.swing.*;
import java.awt.*;

public class loan_emi_calculator extends JFrame {
    private JTextField principalField, rateField, monthsField;
    private JLabel resultLabel;

    public loan_emi_calculator() {
        setTitle("Smart Loan EMI Calculator");
        setSize(440, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🏦 SMART LOAN EMI CALCULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Principal Amount:"), gbc);
        principalField = new JTextField("100000", 12);
        principalField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(principalField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Annual Rate (%):"), gbc);
        rateField = new JTextField("9.5", 12);
        rateField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(rateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(createLabel("Tenure (Months):"), gbc);
        monthsField = new JTextField("24", 12);
        monthsField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(monthsField, gbc);

        JButton calcBtn = new JButton("Calculate EMI");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> calculateEmi());
        add(calcBtn, gbc);

        resultLabel = new JLabel("<html>Monthly EMI: --<br>Interest: -- | Total: --</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 5;
        add(resultLabel, gbc);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void calculateEmi() {
        try {
            double principal = Double.parseDouble(principalField.getText().trim());
            double annualRate = Double.parseDouble(rateField.getText().trim());
            int months = Integer.parseInt(monthsField.getText().trim());

            if (principal <= 0 || annualRate < 0 || months <= 0) {
                resultLabel.setText("Error: Principal/months > 0 aur rate >= 0 honi chahiye!");
                return;
            }

            double monthlyRate = (annualRate / 100.0) / 12.0;
            double emi;
            if (monthlyRate == 0.0) {
                emi = principal / months;
            } else {
                double factor = Math.pow(1.0 + monthlyRate, months);
                emi = (principal * monthlyRate * factor) / (factor - 1.0);
            }

            double totalPayable = emi * months;
            double totalInterest = totalPayable - principal;

            resultLabel.setText(String.format(
                "<html>Monthly EMI: %.2f<br>Interest: %.2f | Total: %.2f</html>",
                emi, totalInterest, totalPayable
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid numeric values enter karein!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(loan_emi_calculator::new);
    }
}