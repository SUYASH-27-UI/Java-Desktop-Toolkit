import javax.swing.*;
import java.awt.*;

public class aspect_ratio_scaler extends JFrame {
    private JTextField origWField, origHField, targetValField;
    private JComboBox<String> scaleAxisBox;
    private JLabel resultLabel;

    public aspect_ratio_scaler() {
        setTitle("Smart Aspect Ratio & Scaler");
        setSize(460, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("📐 SMART ASPECT RATIO & SCALER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("Original Width (px):"), gbc);
        origWField = new JTextField("1920", 12);
        origWField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(origWField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; add(createLabel("Original Height (px):"), gbc);
        origHField = new JTextField("1080", 12);
        origHField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(origHField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; add(createLabel("Scale By:"), gbc);
        scaleAxisBox = new JComboBox<>(new String[]{"Target Width (px)", "Target Height (px)"});
        gbc.gridx = 1; add(scaleAxisBox, gbc);

        gbc.gridx = 0; gbc.gridy = 4; add(createLabel("Target Size (px):"), gbc);
        targetValField = new JTextField("1280", 12);
        targetValField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(targetValField, gbc);

        JButton calcBtn = new JButton("Calculate Dimensions");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> calculateDimensions());
        add(calcBtn, gbc);

        resultLabel = new JLabel("<html>Ratio: --<br>Scaled Size: --</html>", JLabel.CENTER);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 6;
        add(resultLabel, gbc);

        calculateDimensions();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private int gcd(int a, int b) {
        int x = Math.abs(a);
        int y = Math.abs(b);
        while (y != 0) {
            int rem = x % y;
            x = y;
            y = rem;
        }
        return Math.max(1, x);
    }

    private void calculateDimensions() {
        try {
            int origW = Integer.parseInt(origWField.getText().trim());
            int origH = Integer.parseInt(origHField.getText().trim());
            int targetVal = Integer.parseInt(targetValField.getText().trim());

            if (origW <= 0 || origH <= 0 || targetVal <= 0) {
                resultLabel.setText("Error: Width, height, aur target positive integers hone chahiye!");
                return;
            }

            int divisor = gcd(origW, origH);
            int ratioW = origW / divisor;
            int ratioH = origH / divisor;

            String axis = (String) scaleAxisBox.getSelectedItem();
            int scaledW;
            int scaledH;

            if (axis != null && axis.startsWith("Target Width")) {
                scaledW = targetVal;
                scaledH = (int) Math.round((double) scaledW * origH / origW);
            } else {
                scaledH = targetVal;
                scaledW = (int) Math.round((double) scaledH * origW / origH);
            }

            resultLabel.setText(String.format(
                "<html>Aspect Ratio: %d:%d<br>Scaled Resolution: %d x %d px</html>",
                ratioW, ratioH, scaledW, scaledH
            ));
        } catch (NumberFormatException ex) {
            resultLabel.setText("Error: Kripya valid integer pixel values enter karein!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(aspect_ratio_scaler::new);
    }
}