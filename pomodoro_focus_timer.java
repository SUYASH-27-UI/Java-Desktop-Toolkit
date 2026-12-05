import javax.swing.*;
import java.awt.*;

public class pomodoro_focus_timer extends JFrame {
    private JComboBox<String> modeBox;
    private JLabel clockLabel, sessionLabel;
    private JButton startBtn;
    private Timer timer;
    private int remainingSeconds = 25 * 60;
    private int completedSessions = 0;
    private boolean running = false;

    public pomodoro_focus_timer() {
        setTitle("Smart Pomodoro Focus Timer");
        setSize(430, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("🍅 SMART POMODORO FOCUS TIMER", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 11));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(title, gbc);

        JLabel modeLbl = new JLabel("Session Mode:");
        modeLbl.setForeground(Color.WHITE);
        gbc.gridwidth = 1; gbc.gridy = 1;
        add(modeLbl, gbc);

        modeBox = new JComboBox<>(new String[]{
            "Focus (25 min)",
            "Short Break (5 min)",
            "Long Break (15 min)"
        });
        modeBox.addActionListener(e -> applySelectedMode());
        gbc.gridx = 1;
        add(modeBox, gbc);

        clockLabel = new JLabel(formatSeconds(remainingSeconds), JLabel.CENTER);
        clockLabel.setForeground(Color.WHITE);
        clockLabel.setFont(new Font("Courier New", Font.BOLD, 34));
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        add(clockLabel, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(new Color(30, 30, 30));

        startBtn = new JButton("Start");
        startBtn.setBackground(new Color(76, 175, 80));
        startBtn.setForeground(Color.WHITE);
        startBtn.setFont(new Font("Arial", Font.BOLD, 10));
        startBtn.setFocusPainted(false);
        startBtn.addActionListener(e -> toggleTimer());

        JButton resetBtn = new JButton("Reset");
        resetBtn.setBackground(new Color(244, 67, 54));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setFont(new Font("Arial", Font.BOLD, 10));
        resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(e -> resetTimer());

        btnPanel.add(startBtn);
        btnPanel.add(resetBtn);
        gbc.gridy = 3;
        add(btnPanel, gbc);

        sessionLabel = new JLabel("Completed Focus Sessions: 0", JLabel.CENTER);
        sessionLabel.setForeground(new Color(0, 255, 204));
        sessionLabel.setFont(new Font("Courier New", Font.BOLD, 11));
        gbc.gridy = 4;
        add(sessionLabel, gbc);

        timer = new Timer(1000, e -> stepCountdown());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private int modeDurationSeconds() {
        String selected = (String) modeBox.getSelectedItem();
        if (selected != null && selected.startsWith("Short Break")) {
            return 5 * 60;
        }
        if (selected != null && selected.startsWith("Long Break")) {
            return 15 * 60;
        }
        return 25 * 60;
    }

    private void applySelectedMode() {
        stopTimerState();
        remainingSeconds = modeDurationSeconds();
        clockLabel.setText(formatSeconds(remainingSeconds));
    }

    private void toggleTimer() {
        if (!running) {
            timer.start();
            running = true;
            startBtn.setText("Pause");
            startBtn.setBackground(new Color(255, 152, 0));
        } else {
            stopTimerState();
        }
    }

    private void resetTimer() {
        stopTimerState();
        remainingSeconds = modeDurationSeconds();
        clockLabel.setText(formatSeconds(remainingSeconds));
    }

    private void stopTimerState() {
        timer.stop();
        running = false;
        startBtn.setText("Start");
        startBtn.setBackground(new Color(76, 175, 80));
    }

    private void stepCountdown() {
        if (remainingSeconds > 0) {
            remainingSeconds--;
            clockLabel.setText(formatSeconds(remainingSeconds));
        } else {
            stopTimerState();
            String selected = (String) modeBox.getSelectedItem();
            if (selected != null && selected.startsWith("Focus")) {
                completedSessions++;
                sessionLabel.setText("Completed Focus Sessions: " + completedSessions);
            }
            remainingSeconds = modeDurationSeconds();
            clockLabel.setText(formatSeconds(remainingSeconds));
        }
    }

    private String formatSeconds(int totalSecs) {
        int mins = totalSecs / 60;
        int secs = totalSecs % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(pomodoro_focus_timer::new);
    }
}