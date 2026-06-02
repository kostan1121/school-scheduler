package ru.school.scheduler.ui;

import ru.school.scheduler.dao.SchoolClassDao;
import ru.school.scheduler.model.SchoolClass;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

public class ClassPanel extends JPanel implements RefreshablePanel {
    private final SchoolClassDao classDao = new SchoolClassDao();
    private final ClassTableModel tableModel = new ClassTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField nameField = new JTextField(18);
    private final JTextField countField = new JTextField(8);

    public ClassPanel() {
        super(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("Номер класса");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        add(title, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        add(createForm(), BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            tableModel.setRows(classDao.findAll());
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private JPanel createForm() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setPreferredSize(new java.awt.Dimension(315, 0));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 0, 6, 0);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.weightx = 1;

        addField(form, constraints, "Название класса", nameField, 0);
        addField(form, constraints, "Количество людей", countField, 2);
        wrapper.add(form, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Добавить");
        JButton updateButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");
        JButton clearButton = new JButton("Очистить");
        addButton.addActionListener(event -> createClass());
        updateButton.addActionListener(event -> updateClass());
        deleteButton.addActionListener(event -> deleteClass());
        clearButton.addActionListener(event -> clearForm());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        wrapper.add(buttons, BorderLayout.CENTER);
        return wrapper;
    }

    private void addField(JPanel form, GridBagConstraints constraints, String label, JTextField field, int row) {
        constraints.gridy = row;
        form.add(new JLabel(label), constraints);
        constraints.gridy = row + 1;
        UiUtils.setPreferredFieldHeight(field);
        form.add(field, constraints);
    }

    private void createClass() {
        try {
            SchoolClass schoolClass = readForm(0);
            classDao.create(schoolClass);
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void updateClass() {
        SchoolClass selected = selectedClass();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите класс в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            SchoolClass schoolClass = readForm(selected.getId());
            classDao.update(schoolClass);
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void deleteClass() {
        SchoolClass selected = selectedClass();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите класс в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int result = JOptionPane.showConfirmDialog(
                this,
                "Удалить класс " + selected.getName() + "?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            classDao.delete(selected.getId());
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private SchoolClass readForm(int id) {
        return new SchoolClass(
                id,
                UiUtils.requireText(nameField.getText(), "Название класса"),
                UiUtils.requirePositiveInt(countField.getText(), "Количество людей")
        );
    }

    private SchoolClass selectedClass() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return tableModel.getAt(table.convertRowIndexToModel(row));
    }

    private void fillFormFromSelection() {
        SchoolClass selected = selectedClass();
        if (selected == null) {
            return;
        }
        nameField.setText(selected.getName());
        countField.setText(String.valueOf(selected.getStudentCount()));
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        countField.setText("");
    }

    private static class ClassTableModel extends AbstractTableModel {
        private final String[] columns = {"Название класса", "Количество людей"};
        private List<SchoolClass> rows = new ArrayList<>();

        public void setRows(List<SchoolClass> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        public SchoolClass getAt(int row) {
            return rows.get(row);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            SchoolClass schoolClass = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> schoolClass.getName();
                case 1 -> schoolClass.getStudentCount();
                default -> "";
            };
        }
    }
}
