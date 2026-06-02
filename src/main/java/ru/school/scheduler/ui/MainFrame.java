package ru.school.scheduler.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JPanel> screens = new LinkedHashMap<>();

    public MainFrame() {
        super("Школьное расписание");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        setSize(1280, 760);
        setLocationRelativeTo(null);
        setResizable(true);

        add(createSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        addScreen("home", new HomePanel(this::showScreen));
        addScreen("classes", new ClassPanel());
        addScreen("classrooms", new ClassroomPanel());
        addScreen("subjects", new SubjectPanel());
        addScreen("teachers", new TeacherPanel());
        addScreen("schedule", new SchedulePanel());

        showScreen("schedule");
    }

    public void showScreen(String key) {
        JPanel panel = screens.get(key);
        if (panel instanceof RefreshablePanel refreshablePanel) {
            refreshablePanel.refreshData();
        }
        cardLayout.show(contentPanel, key);
    }

    private void addScreen(String key, JPanel panel) {
        screens.put(key, panel);
        contentPanel.add(panel, key);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new GridBagLayout());
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(new Color(37, 45, 57));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(0, 0, 10, 0);

        addNavButton(sidebar, constraints, "Главная", "home", 0);
        addNavButton(sidebar, constraints, "Номер класса", "classes", 1);
        addNavButton(sidebar, constraints, "Кабинет", "classrooms", 2);
        addNavButton(sidebar, constraints, "Школьный предмет", "subjects", 3);
        addNavButton(sidebar, constraints, "Учитель", "teachers", 4);
        addNavButton(sidebar, constraints, "Создание расписания", "schedule", 5);

        constraints.gridy = 6;
        constraints.weighty = 1;
        sidebar.add(new JPanel(), constraints);
        return sidebar;
    }

    private void addNavButton(JPanel sidebar, GridBagConstraints constraints, String text, String key, int row) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setPreferredSize(new Dimension(205, 42));
        button.addActionListener(event -> showScreen(key));
        constraints.gridy = row;
        constraints.weighty = 0;
        sidebar.add(button, constraints);
    }
}
