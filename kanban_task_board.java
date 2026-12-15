import javax.swing.*;
import java.awt.*;

public class kanban_task_board extends JFrame {
    private DefaultListModel<String> todoModel, progressModel, doneModel;
    private JList<String> todoList, progressList, doneList;
    private JTextField taskInput;

    public kanban_task_board() {
        setTitle("Smart Kanban Mini Task Board");
        setSize(620, 410);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(30, 30, 30));
        setLayout(new BorderLayout(10, 10));

        // 1. Top Header & Input Bar
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(new Color(30, 30, 30));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 4, 14));

        JLabel title = new JLabel("📌 SMART KANBAN MINI TASK BOARD", JLabel.CENTER);
        title.setForeground(new Color(0, 255, 204));
        title.setFont(new Font("Arial", Font.BOLD, 12));
        topPanel.add(title, BorderLayout.NORTH);

        JPanel addRow = new JPanel(new BorderLayout(8, 0));
        addRow.setBackground(new Color(30, 30, 30));
        taskInput = new JTextField();
        taskInput.setFont(new Font("Courier New", Font.PLAIN, 11));
        taskInput.addActionListener(e -> addTask());

        JButton addBtn = createActionButton("+ Add Task", new Color(76, 175, 80));
        addBtn.addActionListener(e -> addTask());

        addRow.add(taskInput, BorderLayout.CENTER);
        addRow.add(addBtn, BorderLayout.EAST);
        topPanel.add(addRow, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 2. Three Kanban Columns
        todoModel = new DefaultListModel<>();
        progressModel = new DefaultListModel<>();
        doneModel = new DefaultListModel<>();

        todoModel.addElement("Write unit tests");
        todoModel.addElement("Update README table");
        progressModel.addElement("Build Kanban Swing UI");
        doneModel.addElement("Setup dark theme colors");

        todoList = createStyledList(todoModel);
        progressList = createStyledList(progressModel);
        doneList = createStyledList(doneModel);

        JPanel boardPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        boardPanel.setBackground(new Color(30, 30, 30));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));

        boardPanel.add(wrapColumn("TO DO", todoList));
        boardPanel.add(wrapColumn("IN PROGRESS", progressList));
        boardPanel.add(wrapColumn("DONE", doneList));
        add(boardPanel, BorderLayout.CENTER);

        // 3. Bottom Transition Controls
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        controlsPanel.setBackground(new Color(30, 30, 30));

        JButton toProgBtn = createActionButton("To Do -> In Progress", new Color(33, 150, 243));
        toProgBtn.addActionListener(e -> moveSelected(todoList, todoModel, progressModel));

        JButton toDoneBtn = createActionButton("In Progress -> Done", new Color(0, 150, 136));
        toDoneBtn.addActionListener(e -> moveSelected(progressList, progressModel, doneModel));

        JButton backTodoBtn = createActionButton("<- Back to To Do", new Color(255, 152, 0));
        backTodoBtn.addActionListener(e -> moveSelected(progressList, progressModel, todoModel));

        JButton delBtn = createActionButton("Delete Selected", new Color(244, 67, 54));
        delBtn.addActionListener(e -> deleteSelected());

        controlsPanel.add(toProgBtn);
        controlsPanel.add(toDoneBtn);
        controlsPanel.add(backTodoBtn);
        controlsPanel.add(delBtn);
        add(controlsPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton createActionButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 9));
        btn.setFocusPainted(false);
        return btn;
    }

    private JList<String> createStyledList(DefaultListModel<String> model) {
        JList<String> list = new JList<>(model);
        list.setBackground(new Color(45, 45, 45));
        list.setForeground(Color.WHITE);
        list.setSelectionBackground(new Color(0, 255, 204));
        list.setSelectionForeground(Color.BLACK);
        list.setFont(new Font("Courier New", Font.PLAIN, 11));
        return list;
    }

    private JPanel wrapColumn(String heading, JList<String> list) {
        JPanel col = new JPanel(new BorderLayout(4, 4));
        col.setBackground(new Color(30, 30, 30));
        JLabel lbl = new JLabel(heading, JLabel.CENTER);
        lbl.setForeground(new Color(0, 255, 204));
        lbl.setFont(new Font("Arial", Font.BOLD, 10));
        col.add(lbl, BorderLayout.NORTH);
        col.add(new JScrollPane(list), BorderLayout.CENTER);
        return col;
    }

    private void addTask() {
        String text = taskInput.getText().trim();
        if (!text.isEmpty()) {
            todoModel.addElement(text);
            taskInput.setText("");
        }
    }

    private void moveSelected(
        JList<String> srcList,
        DefaultListModel<String> srcModel,
        DefaultListModel<String> dstModel
    ) {
        int idx = srcList.getSelectedIndex();
        if (idx >= 0) {
            String item = srcModel.remove(idx);
            dstModel.addElement(item);
        }
    }

    private void deleteSelected() {
        if (todoList.getSelectedIndex() >= 0) {
            todoModel.remove(todoList.getSelectedIndex());
        } else if (progressList.getSelectedIndex() >= 0) {
            progressModel.remove(progressList.getSelectedIndex());
        } else if (doneList.getSelectedIndex() >= 0) {
            doneModel.remove(doneList.getSelectedIndex());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(kanban_task_board::new);
    }
}