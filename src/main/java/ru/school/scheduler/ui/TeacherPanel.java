package ru.school.scheduler.ui;

import ru.school.scheduler.dao.SubjectDao;
import ru.school.scheduler.dao.TeacherDao;
import ru.school.scheduler.model.Subject;
import ru.school.scheduler.model.Teacher;
import ru.school.scheduler.service.ExcelExportService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TeacherPanel extends JPanel implements RefreshablePanel {
    private final TeacherDao teacherDao = new TeacherDao();
    private final SubjectDao subjectDao = new SubjectDao();
    private final ExcelExportService excelExportService = new ExcelExportService();
    private final TeacherTableModel tableModel = new TeacherTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField fullNameField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JTextField searchField = new JTextField(18);
    private final DefaultListModel<Subject> subjectListModel = new DefaultListModel<>();
    private final JList<Subject> subjectList = new JList<>(subjectListModel);
    private List<Teacher> allTeachers = new ArrayList<>();

    public TeacherPanel() {
        super(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("Учитель");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        add(title, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        table.getColumnModel().getColumn(0).setPreferredWidth(210);
        table.getColumnModel().getColumn(3).setPreferredWidth(320);

        subjectList.setVisibleRowCount(7);
        subjectList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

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
            subjectListModel.clear();
            for (Subject subject : subjectDao.findAll()) {
                subjectListModel.addElement(subject);
            }
            allTeachers = teacherDao.findAll();
            applyFilter();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private JPanel createForm() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setPreferredSize(new Dimension(360, 0));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 0, 6, 0);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.weightx = 1;

        addTextField(form, constraints, "ФИО преподавателя", fullNameField, 0);
        addTextField(form, constraints, "Номер телефона", phoneField, 2);
        addTextField(form, constraints, "Почта учителя", emailField, 4);

        constraints.gridy = 6;
        form.add(new JLabel("Предметы"), constraints);
        constraints.gridy = 7;
        form.add(new JScrollPane(subjectList), constraints);

        addTextField(form, constraints, "Поиск", searchField, 8);
        wrapper.add(form, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Добавить");
        JButton updateButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");
        JButton clearButton = new JButton("Очистить");
        JButton exportButton = new JButton("Экспорт Excel");
        addButton.addActionListener(event -> createTeacher());
        updateButton.addActionListener(event -> updateTeacher());
        deleteButton.addActionListener(event -> deleteTeacher());
        clearButton.addActionListener(event -> clearForm());
        exportButton.addActionListener(event -> exportVisibleTeachers());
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

    private void createTeacher() {
        try {
            teacherDao.create(readForm(0));
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void updateTeacher() {
        Teacher selected = selectedTeacher();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите учителя в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            teacherDao.update(readForm(selected.getId()));
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void deleteTeacher() {
        Teacher selected = selectedTeacher();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите учителя в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int result = JOptionPane.showConfirmDialog(
                this,
                "Удалить учителя " + selected.getFullName() + "?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            teacherDao.delete(selected.getId());
            clearForm();
            refreshData();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void exportVisibleTeachers() {
        try {
            File file = UiUtils.chooseXlsxFile(this, "teachers.xlsx");
            if (file == null) {
                return;
            }
            excelExportService.exportTeachers(file.toPath(), tableModel.getRows());
            UiUtils.showInfo(this, "Список учителей выгружен в Excel.");
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private Teacher readForm(int id) {
        List<Subject> selectedSubjects = subjectList.getSelectedValuesList();
        if (selectedSubjects.isEmpty()) {
            throw new IllegalArgumentException("Выберите хотя бы один предмет для учителя.");
        }
        return new Teacher(
                id,
                UiUtils.requireText(fullNameField.getText(), "ФИО преподавателя"),
                UiUtils.requireText(phoneField.getText(), "Номер телефона"),
                UiUtils.requireText(emailField.getText(), "Почта учителя"),
                selectedSubjects
        );
    }

    private Teacher selectedTeacher() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return tableModel.getAt(table.convertRowIndexToModel(row));
    }

    private void fillFormFromSelection() {
        Teacher selected = selectedTeacher();
        if (selected == null) {
            return;
        }
        fullNameField.setText(selected.getFullName());
        phoneField.setText(selected.getPhone());
        emailField.setText(selected.getEmail());
        selectTeacherSubjects(selected);
    }

    private void selectTeacherSubjects(Teacher teacher) {
        Set<Integer> subjectIds = new HashSet<>();
        for (Subject subject : teacher.getSubjects()) {
            subjectIds.add(subject.getId());
        }
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < subjectListModel.size(); i++) {
            if (subjectIds.contains(subjectListModel.get(i).getId())) {
                indices.add(i);
            }
        }
        int[] selectedIndices = indices.stream().mapToInt(Integer::intValue).toArray();
        subjectList.setSelectedIndices(selectedIndices);
    }

    private void clearForm() {
        table.clearSelection();
        fullNameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        subjectList.clearSelection();
    }

    private void applyFilter() {
        String filter = searchField.getText().trim().toLowerCase(Locale.ROOT);
        if (filter.isEmpty()) {
            tableModel.setRows(allTeachers);
            return;
        }
        List<Teacher> filtered = allTeachers.stream()
                .filter(teacher -> teacher.getFullName().toLowerCase(Locale.ROOT).contains(filter)
                        || teacher.getPhone().toLowerCase(Locale.ROOT).contains(filter)
                        || teacher.getEmail().toLowerCase(Locale.ROOT).contains(filter)
                        || teacher.getSubjectNames().toLowerCase(Locale.ROOT).contains(filter))
                .toList();
        tableModel.setRows(filtered);
    }

    private static class TeacherTableModel extends AbstractTableModel {
        private final String[] columns = {"ФИО", "Телефон", "Почта", "Предметы"};
        private List<Teacher> rows = new ArrayList<>();

        public void setRows(List<Teacher> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        public List<Teacher> getRows() {
            return new ArrayList<>(rows);
        }

        public Teacher getAt(int row) {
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
            Teacher teacher = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> teacher.getFullName();
                case 1 -> teacher.getPhone();
                case 2 -> teacher.getEmail();
                case 3 -> teacher.getSubjectNames();
                default -> "";
            };
        }
    }
}
