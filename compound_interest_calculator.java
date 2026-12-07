import javax.swing.*;
import java.awt.*;

public class compound_interest_calculator extends JFrame {
    private JTextField principalField, monthlyField, rateField, yearsField;
    private JLabel resultLabel;

    public compound_interest_calculator() {
        setTitle("Smart Compound Interest Calculator");
        setSize(450, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("📈 SMART COMPOUND INTEREST CALCULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Initial Principal:"), gbc);
        principalField = new JTextField("10000", 12);
        principalField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(principalField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Monthly Add:"), gbc);
        monthlyField = new JTextField("1000", 12);
        monthlyField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(monthlyField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(createLabel("Annual Rate (%):"), gbc);
        rateField = new JTextField("8.0", 12);
        rateField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(rateField, gbc);

        gbc.gridx = 0; gbc.gridy = 4; add(createLabel("Duration (Years):"), gbc);
        yearsField = new JTextField("5", 12);
        yearsField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(yearsField, gbc);

        JButton calcBtn = new JButton("Project Growth");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> projectGrowth());
        add(calcBtn, gbc);

        resultLabel = new JLabel("<html>Maturity Value: --<br>Invested: -- | Gain: --</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 6;
        add(resultLabel, gbc);

        projectGrowth();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void projectGrowth() {
        try {
            double principal = Double.parseDouble(principalField.getText().trim());
            double monthlyAdd = Double.parseDouble(monthlyField.getText().trim());
            double annualRate = Double.parseDouble(rateField.getText().trim());
            int years = Integer.parseInt(yearsField.getText().trim());

            if (principal < 0 || monthlyAdd < 0 || annualRate < 0 || years <= 0) {
                resultLabel.setText("Error: Amounts/rate >= 0 aur years > 0 hone chahiye!");
                return;
            }

            int totalMonths = years * 12;
            double monthlyRate = (annualRate / 100.0) / 12.0;
            double balance = principal;

            for (int m = 0; m < totalMonths; m++) {
                balance = (balance + monthlyAdd) * (1.0 + monthlyRate);
            }

            double totalInvested = principal + (monthlyAdd * totalMonths);
            double totalGain = balance - totalInvested;

            resultLabel.setText(String.format(
                "<html>Maturity Value: %.2f<br>Invested: %.2f | Gain: %.2f</html>",
                balance, totalInvested, totalGain
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid numeric inputs enter karein!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(compound_interest_calculator::new);
    }
}