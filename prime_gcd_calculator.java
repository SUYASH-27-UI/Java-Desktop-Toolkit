import javax.swing.*;
import java.awt.*;

public class prime_gcd_calculator extends JFrame {
    private JTextField numAField, numBField;
    private JLabel resultLabel;

    public prime_gcd_calculator() {
        setTitle("Smart Prime & GCD/LCM Calculator");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🔢 SMART PRIME & GCD/LCM CALCULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Number A:"), gbc);
        numAField = new JTextField("24", 12);
        numAField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(numAField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Number B:"), gbc);
        numBField = new JTextField("36", 12);
        numBField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(numBField, gbc);

        JButton calcBtn = new JButton("Compute Math Stats");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> computeStats());
        add(calcBtn, gbc);

        resultLabel = new JLabel("<html>GCD: -- | LCM: --<br>Prime Check: --</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 4;
        add(resultLabel, gbc);

        computeStats();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private long gcd(long a, long b) {
        long x = Math.abs(a);
        long y = Math.abs(b);
        while (y != 0) {
            long rem = x % y;
            x = y;
            y = rem;
        }
        return x;
    }

    private long lcm(long a, long b, long g) {
        if (a == 0 || b == 0 || g == 0) {
            return 0L;
        }
        return Math.abs((a / g) * b);
    }

    private boolean isPrime(long n) {
        if (n < 2) {
            return false;
        }
        if (n == 2) {
            return true;
        }
        if (n % 2 == 0) {
            return false;
        }
        for (long d = 3; d * d <= n; d += 2) {
            if (n % d == 0) {
                return false;
            }
        }
        return true;
    }

    private void computeStats() {
        try {
            long a = Long.parseLong(numAField.getText().trim());
            long b = Long.parseLong(numBField.getText().trim());

            long g = gcd(a, b);
            long l = lcm(a, b, g);
            String primeA = isPrime(a) ? "Prime" : "Not Prime";
            String primeB = isPrime(b) ? "Prime" : "Not Prime";

            resultLabel.setText(String.format(
                "<html>GCD(%d, %d) = %d | LCM = %d<br>A (%d): %s | B (%d): %s</html>",
                a, b, g, l, a, primeA, b, primeB
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid integers enter karein!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(prime_gcd_calculator::new);
    }
}