import javax.swing.*;
import java.awt.*;

public class ipv4_subnet_calculator extends JFrame {
    private JTextField cidrField;
    private JLabel resultLabel;

    public ipv4_subnet_calculator() {
        setTitle("Smart IPv4 Subnet Calculator");
        setSize(460, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🌐 SMART IPV4 SUBNET CALCULATOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; add(createLabel("IPv4 / CIDR:"), gbc);
        cidrField = new JTextField("192.168.1.10/24", 18);
        cidrField.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridx = 1; add(cidrField, gbc);

        JButton calcBtn = new JButton("Calculate Subnet");
        calcBtn.setBackground(new Color(76, 175, 80));
        calcBtn.setForeground(Color.WHITE);
        calcBtn.setFont(new Font("Arial", Font.BOLD, 10));
        calcBtn.setFocusPainted(false);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        calcBtn.addActionListener(e -> calculateSubnet());
        add(calcBtn, gbc);

        resultLabel = new JLabel("<html>Network: --<br>Broadcast: -- | Mask: --<br>Usable Hosts: --</html>", JLabel.LEFT);
        resultLabel.setForeground(new Color(0, 255, 204));
        resultLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 3;
        add(resultLabel, gbc);

        calculateSubnet();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        return lbl;
    }

    private void calculateSubnet() {
        String input = cidrField.getText().trim();
        try {
            String[] parts = input.split("/");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Use IPv4/CIDR format (e.g. 192.168.1.10/24).");
            }

            long ip = parseIpv4(parts[0].trim());
            int prefix = Integer.parseInt(parts[1].trim());
            if (prefix < 0 || prefix > 32) {
                throw new IllegalArgumentException("CIDR prefix 0 se 32 ke beech hona chahiye.");
            }

            long mask = (prefix == 0) ? 0L : ((-1L << (32 - prefix)) & 0xFFFFFFFFL);
            long network = ip & mask;
            long broadcast = network | (~mask & 0xFFFFFFFFL);
            long totalAddrs = 1L << (32 - prefix);

            long usableHosts;
            if (prefix == 32) {
                usableHosts = 1L;
            } else if (prefix == 31) {
                usableHosts = 2L;
            } else {
                usableHosts = Math.max(0L, totalAddrs - 2L);
            }

            resultLabel.setText(String.format(
                "<html>Network  : %s/%d<br>Broadcast: %s<br>Netmask  : %s<br>Hosts    : %d usable (%d total)</html>",
                formatIpv4(network), prefix, formatIpv4(broadcast), formatIpv4(mask), usableHosts, totalAddrs
            ));
        } catch (Exception ex) {
            resultLabel.setText("<html>Error: " + ex.getMessage() + "</html>");
        }
    }

    private long parseIpv4(String ipStr) {
        String[] octets = ipStr.split("\\.");
        if (octets.length != 4) {
            throw new IllegalArgumentException("IPv4 address mein 4 octets hone chahiye.");
        }
        long result = 0L;
        for (String octet : octets) {
            int val = Integer.parseInt(octet);
            if (val < 0 || val > 255) {
                throw new IllegalArgumentException("Each IPv4 octet 0 se 255 ke beech hona chahiye.");
            }
            result = (result << 8) | val;
        }
        return result;
    }

    private String formatIpv4(long ip) {
        return String.format(
            "%d.%d.%d.%d",
            (ip >> 24) & 0xFF,
            (ip >> 16) & 0xFF,
            (ip >> 8) & 0xFF,
            ip & 0xFF
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ipv4_subnet_calculator::new);
    }
}