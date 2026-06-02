package ru.school.scheduler.ui;

import ru.school.scheduler.dao.ClassroomDao;
import ru.school.scheduler.dao.ScheduleDao;
import ru.school.scheduler.dao.SchoolClassDao;
import ru.school.scheduler.dao.SubjectDao;
import ru.school.scheduler.dao.TeacherDao;
import ru.school.scheduler.model.Classroom;
import ru.school.scheduler.model.HourStatus;
import ru.school.scheduler.model.ScheduleEntry;
import ru.school.scheduler.model.SchoolClass;
import ru.school.scheduler.model.Subject;
import ru.school.scheduler.model.Teacher;
import ru.school.scheduler.service.ExcelExportService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class SchedulePanel extends JPanel implements RefreshablePanel {
    private final SchoolClassDao classDao = new SchoolClassDao();
    private final ClassroomDao classroomDao = new ClassroomDao();
    private final SubjectDao subjectDao = new SubjectDao();
    private final TeacherDao teacherDao = new TeacherDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();
    private final ExcelExportService excelExportService = new ExcelExportService();

    private final JComboBox<SchoolClass> classCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 12);
    private final JSpinner lessonSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
    private final JComboBox<Subject> subjectCombo = new JComboBox<>();
    private final JComboBox<Teacher> teacherCombo = new JComboBox<>();
    private final JComboBox<Classroom> classroomCombo = new JComboBox<>();

    private final JLabel scheduleTitle = new JLabel("Расписание");
    private final ScheduleTableModel scheduleTableModel = new ScheduleTableModel();
    private final JTable scheduleTable = new JTable(scheduleTableModel);
    private final HourStatusTableModel hourStatusTableModel = new HourStatusTableModel();
    private final JTable hourStatusTable = new JTable(hourStatusTableModel);
    private boolean refreshing;

    public SchedulePanel() {
        super(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel title = new JLabel("Форма для создания расписания");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        add(title, BorderLayout.NORTH);

        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.setAutoCreateRowSorter(true);
        scheduleTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        classCombo.addActionListener(event -> {
            if (!refreshing) {
                loadSchedule();
            }
        });
        subjectCombo.addActionListener(event -> {
            if (!refreshing) {
                reloadTeachersForSubject(null);
            }
        });
        dateField.addActionListener(event -> loadSchedule());

        JPanel body = new JPanel(new BorderLayout(14, 14));
        JScrollPane formScroll = new JScrollPane(createForm());
        formScroll.setPreferredSize(new Dimension(380, 0));
        body.add(formScroll, BorderLayout.WEST);
        body.add(createScheduleArea(), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refreshData() {
        try {
            refreshing = true;
            int classId = selectedId(classCombo);
            int subjectId = selectedId(subjectCombo);
            int classroomId = selectedId(classroomCombo);

            setComboItems(classCombo, classDao.findAll(), classId);
            setComboItems(subjectCombo, subjectDao.findAll(), subjectId);
            setComboItems(classroomCombo, classroomDao.findAll(), classroomId);
            refreshing = false;
            reloadTeachersForSubject(selectedId(teacherCombo));
            loadSchedule();
        } catch (Exception exception) {
            refreshing = false;
            UiUtils.showError(this, exception);
        }
    }

    private JPanel createForm() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 12));
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(6, 0, 6, 0);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.gridx = 0;
        constraints.weightx = 1;

        addCombo(form, constraints, "Класс", classCombo, 0);
        addText(form, constraints, "Дата (ГГГГ-ММ-ДД)", dateField, 2);
        addSpinner(form, constraints, "Номер урока", lessonSpinner, 4);
        addCombo(form, constraints, "Предмет", subjectCombo, 6);
        addCombo(form, constraints, "Учитель", teacherCombo, 8);
        addCombo(form, constraints, "Кабинет", classroomCombo, 10);

        wrapper.add(form, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton loadButton = new JButton("Загрузить день");
        JButton addButton = new JButton("Добавить");
        JButton updateButton = new JButton("Изменить");
        JButton deleteButton = new JButton("Удалить");
        JButton clearButton = new JButton("Очистить");
        JButton exportButton = new JButton("Экспорт Excel");
        loadButton.addActionListener(event -> loadSchedule());
        addButton.addActionListener(event -> createEntry());
        updateButton.addActionListener(event -> updateEntry());
        deleteButton.addActionListener(event -> deleteEntry());
        clearButton.addActionListener(event -> clearForm());
        exportButton.addActionListener(event -> exportSchedule());
        buttons.add(loadButton);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);
        buttons.add(exportButton);
        wrapper.add(buttons, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createScheduleArea() {
        JPanel area = new JPanel(new BorderLayout(0, 12));
        scheduleTitle.setFont(scheduleTitle.getFont().deriveFont(Font.BOLD, 18f));
        area.add(scheduleTitle, BorderLayout.NORTH);

        JPanel tables = new JPanel(new BorderLayout(0, 12));
        tables.add(new JScrollPane(scheduleTable), BorderLayout.CENTER);

        JPanel hoursPanel = new JPanel(new BorderLayout(0, 6));
        JLabel hoursTitle = new JLabel("Контроль часов по предметам");
        hoursTitle.setFont(hoursTitle.getFont().deriveFont(Font.BOLD, 15f));
        hoursPanel.add(hoursTitle, BorderLayout.NORTH);
        JScrollPane hoursScroll = new JScrollPane(hourStatusTable);
        hoursScroll.setPreferredSize(new Dimension(0, 190));
        hoursPanel.add(hoursScroll, BorderLayout.CENTER);
        tables.add(hoursPanel, BorderLayout.SOUTH);

        area.add(tables, BorderLayout.CENTER);
        return area;
    }

    private void addCombo(JPanel form, GridBagConstraints constraints, String label, JComboBox<?> comboBox, int row) {
        constraints.gridy = row;
        form.add(new JLabel(label), constraints);
        constraints.gridy = row + 1;
        UiUtils.setPreferredFieldHeight(comboBox);
        form.add(comboBox, constraints);
    }

    private void addText(JPanel form, GridBagConstraints constraints, String label, JTextField field, int row) {
        constraints.gridy = row;
        form.add(new JLabel(label), constraints);
        constraints.gridy = row + 1;
        UiUtils.setPreferredFieldHeight(field);
        form.add(field, constraints);
    }

    private void addSpinner(JPanel form, GridBagConstraints constraints, String label, JSpinner spinner, int row) {
        constraints.gridy = row;
        form.add(new JLabel(label), constraints);
        constraints.gridy = row + 1;
        UiUtils.setPreferredFieldHeight(spinner);
        form.add(spinner, constraints);
    }

    private void createEntry() {
        try {
            ScheduleEntry entry = readForm(0);
            validateEntry(entry, null);
            scheduleDao.create(entry);
            clearForm();
            loadSchedule();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void updateEntry() {
        ScheduleEntry selected = selectedEntry();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите урок в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ScheduleEntry entry = readForm(selected.getId());
            validateEntry(entry, selected.getId());
            scheduleDao.update(entry);
            loadSchedule();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void deleteEntry() {
        ScheduleEntry selected = selectedEntry();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите урок в таблице.", "Нет выбора", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int result = JOptionPane.showConfirmDialog(
                this,
                "Удалить урок №" + selected.getLessonNumber() + "?",
                "Подтверждение",
                JOptionPane.YES_NO_OPTION
        );
        if (result != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            scheduleDao.delete(selected.getId());
            clearForm();
            loadSchedule();
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void exportSchedule() {
        try {
            SchoolClass schoolClass = selectedRequired(classCombo, "Класс");
            LocalDate date = parseDate();
            File file = UiUtils.chooseXlsxFile(this, "schedule_" + schoolClass.getName() + "_" + date + ".xlsx");
            if (file == null) {
                return;
            }
            excelExportService.exportSchedule(file.toPath(), schoolClass.getName(), date, scheduleTableModel.getRows());
            UiUtils.showInfo(this, "Расписание выгружено в Excel.");
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private ScheduleEntry readForm(int id) {
        SchoolClass schoolClass = selectedRequired(classCombo, "Класс");
        Subject subject = selectedRequired(subjectCombo, "Предмет");
        Teacher teacher = selectedRequired(teacherCombo, "Учитель");
        Classroom classroom = selectedRequired(classroomCombo, "Кабинет");

        ScheduleEntry entry = new ScheduleEntry();
        entry.setId(id);
        entry.setClassId(schoolClass.getId());
        entry.setClassName(schoolClass.getName());
        entry.setLessonDate(parseDate());
        entry.setLessonNumber((Integer) lessonSpinner.getValue());
        entry.setSubjectId(subject.getId());
        entry.setSubjectName(subject.getName());
        entry.setTeacherId(teacher.getId());
        entry.setTeacherName(teacher.getFullName());
        entry.setClassroomId(classroom.getId());
        entry.setClassroomNumber(classroom.getNumber());
        return entry;
    }

    private void validateEntry(ScheduleEntry entry, Integer excludeId) throws Exception {
        SchoolClass schoolClass = selectedRequired(classCombo, "Класс");
        Subject subject = selectedRequired(subjectCombo, "Предмет");
        Teacher teacher = selectedRequired(teacherCombo, "Учитель");
        Classroom classroom = selectedRequired(classroomCombo, "Кабинет");

        if (!teacherDao.teacherCanTeach(teacher.getId(), subject.getId())) {
            throw new IllegalArgumentException("Выбранный учитель не привязан к этому предмету.");
        }
        if (classroom.getCapacity() < schoolClass.getStudentCount()) {
            throw new IllegalArgumentException(
                    "Кабинет " + classroom.getNumber() + " вмещает " + classroom.getCapacity()
                            + " человек, а в классе " + schoolClass.getStudentCount() + "."
            );
        }
        if (scheduleDao.isClassSlotBusy(entry.getClassId(), entry.getLessonDate(), entry.getLessonNumber(), excludeId)) {
            throw new IllegalArgumentException("У выбранного класса уже есть урок с таким номером на эту дату.");
        }
        if (scheduleDao.isTeacherBusy(entry.getTeacherId(), entry.getLessonDate(), entry.getLessonNumber(), excludeId)) {
            throw new IllegalArgumentException("Этот учитель уже занят на выбранную дату и номер урока.");
        }
        if (scheduleDao.isClassroomBusy(entry.getClassroomId(), entry.getLessonDate(), entry.getLessonNumber(), excludeId)) {
            throw new IllegalArgumentException("Этот кабинет уже занят на выбранную дату и номер урока.");
        }

        int plannedHours = scheduleDao.countSubjectHours(entry.getClassId(), entry.getSubjectId(), excludeId);
        if (plannedHours + 1 > subject.getRequiredHours()) {
            throw new IllegalArgumentException(
                    "Нельзя добавить урок: по предмету \"" + subject.getName()
                            + "\" для класса " + schoolClass.getName()
                            + " уже запланировано " + plannedHours
                            + " из " + subject.getRequiredHours() + " часов."
            );
        }
    }

    private void loadSchedule() {
        try {
            SchoolClass schoolClass = (SchoolClass) classCombo.getSelectedItem();
            if (schoolClass == null) {
                scheduleTitle.setText("Расписание");
                scheduleTableModel.setRows(List.of());
                hourStatusTableModel.setRows(List.of());
                return;
            }
            LocalDate date = parseDate();
            scheduleTitle.setText("Расписание для класса " + schoolClass.getName() + " на " + date);
            scheduleTableModel.setRows(scheduleDao.findForDay(schoolClass.getId(), date));
            hourStatusTableModel.setRows(scheduleDao.findHourStatus(schoolClass.getId()));
        } catch (DateTimeParseException exception) {
            UiUtils.showError(this, new IllegalArgumentException("Введите дату в формате ГГГГ-ММ-ДД."));
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        }
    }

    private void reloadTeachersForSubject(Integer preferredTeacherId) {
        try {
            refreshing = true;
            teacherCombo.removeAllItems();
            Subject subject = (Subject) subjectCombo.getSelectedItem();
            if (subject != null) {
                for (Teacher teacher : teacherDao.findBySubject(subject.getId())) {
                    teacherCombo.addItem(teacher);
                }
                selectComboItemById(teacherCombo, preferredTeacherId == null ? 0 : preferredTeacherId);
            }
        } catch (Exception exception) {
            UiUtils.showError(this, exception);
        } finally {
            refreshing = false;
        }
    }

    private void fillFormFromSelection() {
        ScheduleEntry selected = selectedEntry();
        if (selected == null) {
            return;
        }
        refreshing = true;
        selectComboItemById(classCombo, selected.getClassId());
        dateField.setText(selected.getLessonDate().toString());
        lessonSpinner.setValue(selected.getLessonNumber());
        selectComboItemById(subjectCombo, selected.getSubjectId());
        selectComboItemById(classroomCombo, selected.getClassroomId());
        refreshing = false;
        reloadTeachersForSubject(selected.getTeacherId());
    }

    private void clearForm() {
        scheduleTable.clearSelection();
        lessonSpinner.setValue(1);
        if (classCombo.getItemCount() > 0) {
            classCombo.setSelectedIndex(0);
        }
        if (subjectCombo.getItemCount() > 0) {
            subjectCombo.setSelectedIndex(0);
        }
        if (classroomCombo.getItemCount() > 0) {
            classroomCombo.setSelectedIndex(0);
        }
        reloadTeachersForSubject(null);
    }

    private ScheduleEntry selectedEntry() {
        int row = scheduleTable.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return scheduleTableModel.getAt(scheduleTable.convertRowIndexToModel(row));
    }

    private LocalDate parseDate() {
        return LocalDate.parse(UiUtils.requireText(dateField.getText(), "Дата"));
    }

    private <T> T selectedRequired(JComboBox<T> comboBox, String fieldName) {
        int selectedIndex = comboBox.getSelectedIndex();
        if (selectedIndex < 0) {
            throw new IllegalArgumentException("Выберите значение: " + fieldName + ".");
        }
        return comboBox.getItemAt(selectedIndex);
    }

    private <T> void setComboItems(JComboBox<T> comboBox, List<T> items, int preferredId) {
        comboBox.removeAllItems();
        for (T item : items) {
            comboBox.addItem(item);
        }
        selectComboItemById(comboBox, preferredId);
    }

    private void selectComboItemById(JComboBox<?> comboBox, int id) {
        if (id <= 0) {
            if (comboBox.getItemCount() > 0) {
                comboBox.setSelectedIndex(0);
            }
            return;
        }
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            Object item = comboBox.getItemAt(i);
            if (itemId(item) == id) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
        if (comboBox.getItemCount() > 0) {
            comboBox.setSelectedIndex(0);
        }
    }

    private int selectedId(JComboBox<?> comboBox) {
        return itemId(comboBox.getSelectedItem());
    }

    private int itemId(Object item) {
        if (item instanceof SchoolClass schoolClass) {
            return schoolClass.getId();
        }
        if (item instanceof Subject subject) {
            return subject.getId();
        }
        if (item instanceof Teacher teacher) {
            return teacher.getId();
        }
        if (item instanceof Classroom classroom) {
            return classroom.getId();
        }
        return 0;
    }

    private static class ScheduleTableModel extends AbstractTableModel {
        private final String[] columns = {"Номер урока", "Название предмета", "Имя учителя", "Номер кабинета"};
        private List<ScheduleEntry> rows = new ArrayList<>();

        public void setRows(List<ScheduleEntry> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
        }

        public List<ScheduleEntry> getRows() {
            return new ArrayList<>(rows);
        }

        public ScheduleEntry getAt(int row) {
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
            ScheduleEntry entry = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> entry.getLessonNumber();
                case 1 -> entry.getSubjectName();
                case 2 -> entry.getTeacherName();
                case 3 -> entry.getClassroomNumber();
                default -> "";
            };
        }
    }

    private static class HourStatusTableModel extends AbstractTableModel {
        private final String[] columns = {"Предмет", "Запланировано", "Нужно", "Статус"};
        private List<HourStatus> rows = new ArrayList<>();

        public void setRows(List<HourStatus> rows) {
            this.rows = new ArrayList<>(rows);
            fireTableDataChanged();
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
            HourStatus status = rows.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> status.getSubjectName();
                case 1 -> status.getPlannedHours();
                case 2 -> status.getRequiredHours();
                case 3 -> status.getStatusText();
                default -> "";
            };
        }
    }
}
