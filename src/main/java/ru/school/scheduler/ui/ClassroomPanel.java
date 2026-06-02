package ru.school.scheduler.ui;

import ru.school.scheduler.dao.ClassroomDao;
import ru.school.scheduler.model.Classroom;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

public class ClassroomPanel extends JPanel implements RefreshablePanel {
    private final ClassroomDao classroomDao = new ClassroomDao();
    private final ClassroomTableModel tableModel = new ClassroomTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField numberField = new JTextField(14);
    private final JTextField capacityField = new JTextField(8);
    private final JTextArea specificationArea = new JTextArea(5, 18);

    public ClassroomPanel() {
        super(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("Кабинет");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        add(title, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        table.getColumnModel().getColumn(2).setPreferredWidth(360);

        add(createForm(), BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            tableModel.setRows(classroomDao.findAll());
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private JPanel createForm() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setPreferredSize(new Dimension(330, 0));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 0, 6, 0);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.weightx = 1;

        addTextField(form, constraints, "Номер кабинета", numberField, 0);
        addTextField(form, constraints, "Вместительность", capacityField, 2);

        constraints.gridy = 4;
        form.add(new JLabel("Спецификация"), constraints);
        specificationArea.setLineWrap(true);
        specificationArea.setWrapStyleWord(true);
        constraints.gridy = 5;
        form.add(new JScrollPane(specificationArea), constraints);
        wrapper.add(form, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Добавить");
        JButton updateButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");
        JButton clearButton = new JButton("Очистить");
        addButton.addActionListener(event -> createClassroom());
        updateButton.addActionListener(event -> updateClassroom());
        deleteButton.addActionListener(event -> deleteClassroom());
        clearButton.addActionListener(event -> clearForm());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        wrapper.add(buttons, BorderLayout.CENTER);
        return wrapper;
    }

    private void addTextField(JPanel form, GridBagConstraints constraints, String label, JTextField field, int row) {
        constraints.gridy = row;
        form.add(new JLabel(label), constraints);
        constraints.gridy = row + 1;
        UiUtils.setPreferredFieldHeight(field);
        form.add(field, constraints);
    }

    private void createClassroom() {
        try {
            classroomDao.create(readForm(0));
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void updateClassroom() {
        Classroom selected = selectedClassroom();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите кабинет в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            classroomDao.update(readForm(selected.getId()));
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void deleteClassroom() {
        Classroom selected = selectedClassroom();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите кабинет в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int result = JOptionPane.showConfirmDialog(
                this,
                "Удалить кабинет " + selected.getNumber() + "?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            classroomDao.delete(selected.getId());
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private Classroom readForm(int id) {
        return new Classroom(
                id,
                UiUtils.requireText(numberField.getText(), "Номер кабинета"),
                UiUtils.requirePositiveInt(capacityField.getText(), "Вместительность"),
                UiUtils.requireText(specificationArea.getText(), "Спецификация")
        );
    }

    private Classroom selectedClassroom() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return tableModel.getAt(table.convertRowIndexToModel(row));
    }

    private void fillFormFromSelection() {
        Classroom selected = selectedClassroom();
        if (selected == null) {
            return;
        }
        numberField.setText(selected.getNumber());
        capacityField.setText(String.valueOf(selected.getCapacity()));
        specificationArea.setText(selected.getSpecification());
    }

    private void clearForm() {
        table.clearSelection();
        numberField.setText("");
        capacityField.setText("");
        specificationArea.setText("");
    }

    private static class ClassroomTableModel extends AbstractTableModel {
        private final String[] columns = {"Номер кабинета", "Вместительность", "Спецификация"};
        private List<Classroom> rows = new ArrayList<>();

        public void setRows(List<Classroom> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        public Classroom getAt(int row) {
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
            Classroom classroom = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> classroom.getNumber();
                case 1 -> classroom.getCapacity();
                case 2 -> classroom.getSpecification();
                default -> "";
            };
        }
    }
}
