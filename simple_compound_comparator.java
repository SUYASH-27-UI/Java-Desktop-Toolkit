import javax.swing.*;
import java.awt.*;

public class simple_compound_comparator extends JFrame {
    private JTextField principalField, rateField, yearsField;
    private JLabel resultLabel;

    public simple_compound_comparator() {
        setTitle("Simple vs. Compound Interest Comparator");
        setSize(460, 360);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("📊 SIMPLE VS. COMPOUND INTEREST COMPARATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Principal Amount:"), gbc);
        principalField = new JTextField("50000", 12);
        principalField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(principalField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Annual Rate (%):"), gbc);
        rateField = new JTextField("10.0", 12);
        rateField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(rateField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(createLabel("Time Period (Years):"), gbc);
        yearsField = new JTextField("3", 12);
        yearsField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(yearsField, gbc);

        JButton compareBtn = new JButton("Compare SI vs. CI");
        compareBtn.setBackground(new Color(76, 175, 80));
        compareBtn.setForeground(Color.WHITE);
        compareBtn.setFont(new Font("Arial", Font.BOLD, 10));
        compareBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        compareBtn.addActionListener(e -> compareInterests());
        add(compareBtn, gbc);

        resultLabel = new JLabel("<html>SI Total: -- | CI Total: --<br>Extra Gain (CI - SI): --</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 5;
        add(resultLabel, gbc);

        compareInterests();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void compareInterests() {
        try {
            double principal = Double.parseDouble(principalField.getText().trim());
            double rate = Double.parseDouble(rateField.getText().trim());
            double years = Double.parseDouble(yearsField.getText().trim());

            if (principal <= 0 || rate < 0 || years <= 0) {
                resultLabel.setText("Error: Principal aur years > 0 aur rate >= 0 hone chahiye!");
                return;
            }

            double simpleInterest = (principal * rate * years) / 100.0;
            double simpleTotal = principal + simpleInterest;

            double compoundTotal = principal * Math.pow(1.0 + (rate / 100.0), years);
            double compoundInterest = compoundTotal - principal;
            double extraGain = compoundInterest - simpleInterest;

            resultLabel.setText(String.format(
                "<html>SI Interest: %.2f (Total: %.2f)<br>CI Interest: %.2f (Total: %.2f)<br>Compounding Extra Gain: +%.2f</html>",
                simpleInterest, simpleTotal, compoundInterest, compoundTotal, extraGain
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid numeric values enter karein!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(simple_compound_comparator::new);
    }
}