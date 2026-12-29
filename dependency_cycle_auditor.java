import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class dependency_cycle_auditor extends JFrame {
    private final JTextArea edgesArea;
    private final JTextArea reportArea;

    public dependency_cycle_auditor() {
        setTitle("Smart Dependency Graph & Cycle Auditor");
        setSize(580, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;

        JLabel title = new JLabel("🕸️ SMART DEPENDENCY GRAPH & CYCLE AUDITOR", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.weighty = 0;
        add(title, gbc);

        String sample = "api -> auth\n"
            + "auth -> db\n"
            + "billing -> db\n"
            + "db -> auth";

        edgesArea = new JTextArea(sample, 7, 42);
        edgesArea.setFont(new Font("Courier New", Font.PLAIN, 11));
        edgesArea.setBackground(new Color(45, 45, 45));
        edgesArea.setForeground(Color.WHITE);
        edgesArea.setCaretColor(new Color(0, 255, 204));
        gbc.gridy = 1; gbc.weighty = 0.9;
        add(new JScrollPane(edgesArea), gbc);

        JButton auditBtn = new JButton("Audit Graph & Cycles");
        auditBtn.setBackground(new Color(76, 175, 80));
        auditBtn.setForeground(Color.WHITE);
        auditBtn.setFont(new Font("Arial", Font.BOLD, 10));
        auditBtn.setFocusPainted(false);
        auditBtn.addActionListener(e -> auditGraph());
        gbc.gridy = 2; gbc.weighty = 0;
        add(auditBtn, gbc);

        reportArea = new JTextArea(8, 42);
        reportArea.setFont(new Font("Courier New", Font.BOLD, 11));
        reportArea.setBackground(new Color(45, 45, 45));
        reportArea.setForeground(new Color(0, 255, 204));
        reportArea.setEditable(false);
        gbc.gridy = 3; gbc.weighty = 1.1;
        add(new JScrollPane(reportArea), gbc);

        auditGraph();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void auditGraph() {
        Map<String, List<String>> adj = new LinkedHashMap<>();
        Map<String, Integer> inDegree = new LinkedHashMap<>();
        int edgeCount = 0;

        for (String rawLine : edgesArea.getText().split("\\R")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();
            if (from.isEmpty() || to.isEmpty()) {
                continue;
            }
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            adj.computeIfAbsent(to, k -> new ArrayList<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
            edgeCount++;
        }

        if (adj.isEmpty()) {
            reportArea.setText("Error: 'nodeA -> nodeB' format mein kam se kam ek edge enter karein.");
            return;
        }

        // Kahn's topological sort
        ArrayDeque<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<String> topoOrder = new ArrayList<>();
        Map<String, Integer> workingDeg = new HashMap<>(inDegree);
        while (!queue.isEmpty()) {
            String cur = queue.removeFirst();
            topoOrder.add(cur);
            for (String nxt : adj.getOrDefault(cur, List.of())) {
                int nextDeg = workingDeg.get(nxt) - 1;
                workingDeg.put(nxt, nextDeg);
                if (nextDeg == 0) {
                    queue.addLast(nxt);
                }
            }
        }

        boolean hasCycle = topoOrder.size() < adj.size();
        List<String> cycleNodes = new ArrayList<>();
        if (hasCycle) {
            for (String node : adj.keySet()) {
                if (!topoOrder.contains(node)) {
                    cycleNodes.add(node);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Nodes: %d | Edges: %d | Status: %s%n",
            adj.size(), edgeCount, hasCycle ? "CYCLE DETECTED" : "ACYCLIC (DAG)"));
        sb.append("--------------------------------------------------\n");
        if (hasCycle) {
            sb.append("Nodes in / downstream of cycle: ").append(String.join(", ", cycleNodes)).append("\n");
            sb.append("Partial topological prefix: ").append(String.join(" -> ", topoOrder));
        } else {
            sb.append("Build / Topo Order: ").append(String.join(" -> ", topoOrder));
        }
        reportArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(dependency_cycle_auditor::new);
    }
}