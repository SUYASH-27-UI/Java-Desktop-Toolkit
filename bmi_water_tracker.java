import javax.swing.*;
import java.awt.*;

public class bmi_water_tracker extends JFrame {
    private JTextField heightCmField, weightKgField;
    private JLabel resultLabel;

    public bmi_water_tracker() {
        setTitle("Smart BMI & Hydration Calculator");
        setSize(450, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("⚖️ SMART BMI & HYDRATION CALCULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Height (cm):"), gbc);
        heightCmField = new JTextField("172", 12);
        heightCmField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(heightCmField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Weight (kg):"), gbc);
        weightKgField = new JTextField("68", 12);
        weightKgField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(weightKgField, gbc);

        JButton calcBtn = new JButton("Calculate Health Metrics");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> calculateMetrics());
        add(calcBtn, gbc);

        resultLabel = new JLabel("<html>BMI: -- | Category: --<br>Est. Daily Water: -- L</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 4;
        add(resultLabel, gbc);

        calculateMetrics();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private String classifyBmi(double bmi) {
        if (bmi < 18.5) {
            return "Underweight";
        }
        if (bmi < 25.0) {
            return "Normal";
        }
        if (bmi < 30.0) {
            return "Overweight";
        }
        return "Obese";
    }

    private void calculateMetrics() {
        try {
            double heightCm = Double.parseDouble(heightCmField.getText().trim());
            double weightKg = Double.parseDouble(weightKgField.getText().trim());

            if (heightCm <= 0 || weightKg <= 0) {
                resultLabel.setText("Error: Height aur weight positive numbers hone chahiye!");
                return;
            }

            double heightMeters = heightCm / 100.0;
            double bmi = weightKg / (heightMeters * heightMeters);
            String category = classifyBmi(bmi);

            // General baseline estimate: ~0.033 liters per kg body weight
            double waterLiters = weightKg * 0.033;

            resultLabel.setText(String.format(
                "<html>BMI: %.1f (%s)<br>Est. Daily Water Target: %.2f L</html>",
                bmi, category, waterLiters
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid numeric height aur weight enter karein!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(bmi_water_tracker::new);
    }
}