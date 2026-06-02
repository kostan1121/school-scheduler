package ru.school.scheduler.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;

public class HomePanel extends JPanel {
    public HomePanel(Consumer<String> navigator) {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel title = new JLabel("Школьное расписание");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));
        add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(12, 12, 12, 12);
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weightx = 1;
        constraints.weighty = 1;

        addHomeButton(grid, constraints, "Номер класса", "classes", navigator, 0, 0);
        addHomeButton(grid, constraints, "Кабинет", "classrooms", navigator, 1, 0);
        addHomeButton(grid, constraints, "Школьный предмет", "subjects", navigator, 0, 1);
        addHomeButton(grid, constraints, "Учитель", "teachers", navigator, 1, 1);
        addHomeButton(grid, constraints, "Форма для создания расписания", "schedule", navigator, 0, 2);

        add(grid, BorderLayout.CENTER);
    }

    private void addHomeButton(JPanel grid, GridBagConstraints constraints, String text, String key,
                               Consumer<String> navigator, int x, int y) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(260, 90));
        button.setFont(button.getFont().deriveFont(Font.BOLD, 17f));
        button.addActionListener(event -> navigator.accept(key));
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.gridwidth = "schedule".equals(key) ? 2 : 1;
        grid.add(button, constraints);
        constraints.gridwidth = 1;
    }
}
