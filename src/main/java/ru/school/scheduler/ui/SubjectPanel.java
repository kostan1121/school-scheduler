package ru.school.scheduler.ui;

import ru.school.scheduler.dao.SubjectDao;
import ru.school.scheduler.model.Subject;
import ru.school.scheduler.service.ExcelExportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SubjectPanel extends JPanel implements RefreshablePanel {
    private final SubjectDao subjectDao = new SubjectDao();
    private final ExcelExportService excelExportService = new ExcelExportService();
    private final SubjectTableModel tableModel = new SubjectTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField nameField = new JTextField(18);
    private final JTextField hoursField = new JTextField(8);
    private final JTextField searchField = new JTextField(18);
    private List<Subject> allSubjects = new ArrayList<>();

    public SubjectPanel() {
        super(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("Школьный предмет");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        add(title, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                applyFilter();
            }
        });

        add(createForm(), BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            allSubjects = subjectDao.findAll();
            applyFilter();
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

        addTextField(form, constraints, "Название предмета", nameField, 0);
        addTextField(form, constraints, "Количество часов", hoursField, 2);
        addTextField(form, constraints, "Поиск", searchField, 4);
        wrapper.add(form, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Добавить");
        JButton updateButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");
        JButton clearButton = new JButton("Очистить");
        JButton exportButton = new JButton("Экспорт Excel");
        addButton.addActionListener(event -> createSubject());
        updateButton.addActionListener(event -> updateSubject());
        deleteButton.addActionListener(event -> deleteSubject());
        clearButton.addActionListener(event -> clearForm());
        exportButton.addActionListener(event -> exportVisibleSubjects());
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(exportButton);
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

    private void createSubject() {
        try {
            subjectDao.create(readForm(0));
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void updateSubject() {
        Subject selected = selectedSubject();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите предмет в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            subjectDao.update(readForm(selected.getId()));
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void deleteSubject() {
        Subject selected = selectedSubject();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите предмет в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int result = JOptionPane.showConfirmDialog(
                this,
                "Удалить предмет " + selected.getName() + "?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            subjectDao.delete(selected.getId());
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void exportVisibleSubjects() {
        try {
            File file = UiUtils.chooseXlsxFile(this, "subjects.xlsx");
            if (file == null) {
                return;
            }
            excelExportService.exportSubjects(file.toPath(), tableModel.getRows());
            UiUtils.showInfo(this, "Список предметов выгружен в Excel.");
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private Subject readForm(int id) {
        return new Subject(
                id,
                UiUtils.requireText(nameField.getText(), "Название предмета"),
                UiUtils.requirePositiveInt(hoursField.getText(), "Количество часов")
        );
    }

    private Subject selectedSubject() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return tableModel.getAt(table.convertRowIndexToModel(row));
    }

    private void fillFormFromSelection() {
        Subject selected = selectedSubject();
        if (selected == null) {
            return;
        }
        nameField.setText(selected.getName());
        hoursField.setText(String.valueOf(selected.getRequiredHours()));
    }

    private void clearForm() {
        table.clearSelection();
        nameField.setText("");
        hoursField.setText("");
    }

    private void applyFilter() {
        String filter = searchField.getText().trim().toLowerCase(Locale.ROOT);
        if (filter.isEmpty()) {
            tableModel.setRows(allSubjects);
            return;
        }
        List<Subject> filtered = allSubjects.stream()
                .filter(subject -> subject.getName().toLowerCase(Locale.ROOT).contains(filter))
                .toList();
        tableModel.setRows(filtered);
    }

    private static class SubjectTableModel extends AbstractTableModel {
        private final String[] columns = {"Название предмета", "Количество часов"};
        private List<Subject> rows = new ArrayList<>();

        public void setRows(List<Subject> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        public List<Subject> getRows() {
            return new ArrayList<>(rows);
        }

        public Subject getAt(int row) {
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
            Subject subject = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> subject.getName();
                case 1 -> subject.getRequiredHours();
                default -> "";
            };
        }
    }
}
