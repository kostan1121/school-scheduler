package ru.school.scheduler;

import ru.school.scheduler.db.Database;
import ru.school.scheduler.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Database.initializeSchema();
                MainFrame mainFrame = new MainFrame();
                mainFrame.setVisible(true);
            } catch (Exception exception) {
                JOptionPane.showMessageDialog(
                        null,
                        "Не удалось запустить приложение.\n\n"
                                + "Проверьте, что MySQL запущен, а логин и пароль указаны в db.properties.\n\n"
                                + exception.getMessage(),
                        "Ошибка запуска",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
