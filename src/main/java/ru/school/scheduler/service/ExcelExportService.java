package ru.school.scheduler.service;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import ru.school.scheduler.model.ScheduleEntry;
import ru.school.scheduler.model.Subject;
import ru.school.scheduler.model.Teacher;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class ExcelExportService {
    public void exportSchedule(Path path, String className, LocalDate date, List<ScheduleEntry> entries) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Расписание");
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Расписание для класса " + className + " на " + date);
            titleCell.setCellStyle(titleStyle);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 3));

            Row header = sheet.createRow(2);
            String[] headers = {"Номер урока", "Предмет", "Учитель", "Кабинет"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIndex = 3;
            for (ScheduleEntry entry : entries) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(entry.getLessonNumber());
                row.createCell(1).setCellValue(entry.getSubjectName());
                row.createCell(2).setCellValue(entry.getTeacherName());
                row.createCell(3).setCellValue(entry.getClassroomNumber());
            }

            autoSize(sheet, headers.length);
            write(workbook, path);
        }
    }

    public void exportTeachers(Path path, List<Teacher> teachers) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Учителя");
            CellStyle headerStyle = headerStyle(workbook);
            Row header = sheet.createRow(0);
            String[] headers = {"ФИО", "Телефон", "Почта", "Предметы"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            int rowIndex = 1;
            for (Teacher teacher : teachers) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(teacher.getFullName());
                row.createCell(1).setCellValue(teacher.getPhone());
                row.createCell(2).setCellValue(teacher.getEmail());
                row.createCell(3).setCellValue(teacher.getSubjectNames());
            }
            autoSize(sheet, headers.length);
            write(workbook, path);
        }
    }

    public void exportSubjects(Path path, List<Subject> subjects) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Предметы");
            CellStyle headerStyle = headerStyle(workbook);
            Row header = sheet.createRow(0);
            String[] headers = {"Предмет", "Количество часов"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            int rowIndex = 1;
            for (Subject subject : subjects) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(subject.getName());
                row.createCell(1).setCellValue(subject.getRequiredHours());
            }
            autoSize(sheet, headers.length);
            write(workbook, path);
        }
    }

    private void write(Workbook workbook, Path path) throws IOException {
        try (OutputStream outputStream = Files.newOutputStream(path)) {
            workbook.write(outputStream);
        }
    }

    private void autoSize(Sheet sheet, int columns) {
        for (int i = 0; i < columns; i++) {
            sheet.autoSizeColumn(i);
            int width = Math.max(sheet.getColumnWidth(i), 3500);
            sheet.setColumnWidth(i, Math.min(width + 900, 14000));
        }
    }

    private CellStyle titleStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        return style;
    }

    private CellStyle headerStyle(Workbook workbook) {
        Font font = workbook.createFont();
        font.setBold(true);
        CellStyle style = workbook.createCellStyle();
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
