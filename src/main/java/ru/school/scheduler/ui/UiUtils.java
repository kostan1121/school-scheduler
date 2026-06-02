package ru.school.scheduler.ui;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.awt.Dimension;
import java.io.File;
import java.sql.SQLIntegrityConstraintViolationException;

public final class UiUtils {
    private UiUtils() {
    }

    public static void setPreferredFieldHeight(JComponent component) {
        Dimension preferred = component.getPreferredSize();
        component.setPreferredSize(new Dimension(preferred.width, 32));
    }

    public static String requireText(String value, String fieldName) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Заполните поле: " + fieldName + ".");
        }
        return trimmed;
    }

    public static int requirePositiveInt(String value, String fieldName) {
        String trimmed = requireText(value, fieldName);
        try {
            int parsed = Integer.parseInt(trimmed);
            if (parsed <= 0) {
                throw new NumberFormatException();
            }
            return parsed;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Поле \"" + fieldName + "\" должно быть положительным числом.");
        }
    }

    public static void showError(Component parent, Exception exception) {
        JOptionPane.showMessageDialog(
                parent,
                readableError(exception),
                "Ошибка",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Готово", JOptionPane.INFORMATION_MESSAGE);
    }

    public static File chooseXlsxFile(Component parent, String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Сохранить Excel-файл");
        chooser.setFileFilter(new FileNameExtensionFilter("Excel (*.xlsx)", "xlsx"));
        chooser.setSelectedFile(new File(defaultName));
        int result = chooser.showSaveDialog(parent);
        if (result != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".xlsx")) {
            file = new File(file.getParentFile(), file.getName() + ".xlsx");
        }
        return file;
    }

    private static String readableError(Exception exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof SQLIntegrityConstraintViolationException) {
                String message = current.getMessage();
                if (message != null && message.toLowerCase().contains("duplicate")) {
                    return "Такая запись уже существует. Проверьте уникальные поля.";
                }
                if (message != null && message.toLowerCase().contains("foreign key")) {
                    return "Эту запись нельзя удалить или изменить, потому что она используется в связанных данных.";
                }
            }
            current = current.getCause();
        }
        return exception.getMessage() == null ? exception.toString() : exception.getMessage();
    }
}
