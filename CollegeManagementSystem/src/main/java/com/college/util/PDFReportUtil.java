package com.college.util;

import com.college.model.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generates PDF reports using iText 5.
 * All PDFs are saved to the reports/ directory.
 */
public class PDFReportUtil {

    private static final Logger log = LoggerFactory.getLogger(PDFReportUtil.class);
    private static final String REPORTS_DIR = "reports";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // ── Fonts ────────────────────────────────────────────────────
    private static final Font TITLE_FONT = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD,
            new BaseColor(0x1A, 0x73, 0xE8));
    private static final Font HEADER_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
    private static final Font NORMAL_FONT = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY);
    private static final Font BOLD_FONT = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.BLACK);
    private static final Font FOOTER_FONT = new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, BaseColor.GRAY);
    private static final Font SMALL_FONT = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.DARK_GRAY);

    private static final BaseColor TABLE_HEADER_BG = new BaseColor(0x1A, 0x73, 0xE8);
    private static final BaseColor ROW_ALT_BG = new BaseColor(0xF0, 0xF4, 0xFF);

    private PDFReportUtil() {
    }

    // ── Ensure reports directory exists ───────────────────────────
    private static File ensureDir() {
        File dir = new File(REPORTS_DIR);
        if (!dir.exists())
            dir.mkdirs();
        return dir;
    }

    // ── Page header ───────────────────────────────────────────────
    private static void addHeader(Document doc, String reportTitle) throws DocumentException {
        Paragraph collegeName = new Paragraph("ENTERPRISE COLLEGE MANAGEMENT SYSTEM", TITLE_FONT);
        collegeName.setAlignment(Element.ALIGN_CENTER);
        doc.add(collegeName);

        Paragraph subtitle = new Paragraph(reportTitle, BOLD_FONT);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        doc.add(subtitle);

        Paragraph date = new Paragraph("Generated on: " + LocalDate.now().format(DATE_FMT), SMALL_FONT);
        date.setAlignment(Element.ALIGN_CENTER);
        doc.add(date);

        doc.add(new Paragraph("\n"));
        doc.add(LineSeparator());
        doc.add(new Paragraph("\n"));
    }

    private static Element LineSeparator() {
        com.itextpdf.text.pdf.draw.LineSeparator line = new com.itextpdf.text.pdf.draw.LineSeparator();
        line.setLineColor(TABLE_HEADER_BG);
        return new Chunk(line);
    }

    // ── Page footer (event) ───────────────────────────────────────
    static class PageFooter extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            Phrase footer = new Phrase("College Management System | Confidential | Page " +
                    writer.getPageNumber(), FOOTER_FONT);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER, footer,
                    (document.right() - document.left()) / 2 + document.leftMargin(),
                    document.bottom() - 10, 0);
        }
    }

    // ── Helper: create styled table header cell ────────────────────
    private static PdfPCell headerCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, HEADER_FONT));
        cell.setBackgroundColor(TABLE_HEADER_BG);
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    // ── Helper: create normal cell ────────────────────────────────
    private static PdfPCell normalCell(String text, boolean alt) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", NORMAL_FONT));
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        if (alt)
            cell.setBackgroundColor(ROW_ALT_BG);
        return cell;
    }

    // ─────────────────────────────────────────────────────────────
    // 1. STUDENT REPORT
    // ─────────────────────────────────────────────────────────────
    public static String generateStudentReport(Student student,
            List<Marks> marksList,
            List<Attendance> attendanceList,
            List<Fee> feeList) {
        String fileName = REPORTS_DIR + "/Student_" + student.getStudentId() + "_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".pdf";
        ensureDir();
        try {
            Document doc = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(fileName));
            writer.setPageEvent(new PageFooter());
            doc.open();

            addHeader(doc, "Student Report");

            // ── Student Info ────────────────────────────────────
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            addInfoRow(infoTable, "Student ID", String.valueOf(student.getStudentId()));
            addInfoRow(infoTable, "Name", student.getName());
            addInfoRow(infoTable, "Email", student.getEmail());
            addInfoRow(infoTable, "Phone", student.getPhone());
            addInfoRow(infoTable, "Department", student.getDeptName() != null ? student.getDeptName() : "");
            addInfoRow(infoTable, "Date of Birth", student.getDob() != null ? student.getDob().format(DATE_FMT) : "");
            addInfoRow(infoTable, "Gender", student.getGender() != null ? student.getGender() : "");
            addInfoRow(infoTable, "Enrollment Date",
                    student.getEnrollmentDate() != null ? student.getEnrollmentDate().format(DATE_FMT) : "");
            doc.add(infoTable);
            doc.add(new Paragraph("\n"));

            // ── Marks ───────────────────────────────────────────
            if (marksList != null && !marksList.isEmpty()) {
                doc.add(sectionTitle("Academic Marks"));
                PdfPTable marksTable = new PdfPTable(new float[] { 3, 1, 2, 2, 2, 1 });
                marksTable.setWidthPercentage(100);
                marksTable.addCell(headerCell("Subject"));
                marksTable.addCell(headerCell("Sem"));
                marksTable.addCell(headerCell("Internal"));
                marksTable.addCell(headerCell("External"));
                marksTable.addCell(headerCell("Total"));
                marksTable.addCell(headerCell("Grade"));
                for (int i = 0; i < marksList.size(); i++) {
                    Marks m = marksList.get(i);
                    boolean alt = i % 2 == 1;
                    marksTable.addCell(normalCell(m.getSubject(), alt));
                    marksTable.addCell(normalCell(String.valueOf(m.getSemester()), alt));
                    marksTable.addCell(normalCell(String.valueOf(m.getInternal()), alt));
                    marksTable.addCell(normalCell(String.valueOf(m.getExternal()), alt));
                    marksTable.addCell(normalCell(String.valueOf(m.getTotal()), alt));
                    marksTable.addCell(normalCell(m.getGrade(), alt));
                }
                doc.add(marksTable);
                doc.add(new Paragraph("\n"));
            }

            // ── Attendance Summary ──────────────────────────────
            if (attendanceList != null && !attendanceList.isEmpty()) {
                long present = attendanceList.stream().filter(a -> a.getStatus() == 'P').count();
                long total = attendanceList.size();
                double pct = total > 0 ? (present * 100.0 / total) : 0;
                doc.add(sectionTitle("Attendance Summary"));
                PdfPTable attTable = new PdfPTable(3);
                attTable.setWidthPercentage(60);
                attTable.setHorizontalAlignment(Element.ALIGN_LEFT);
                attTable.addCell(headerCell("Total Days"));
                attTable.addCell(headerCell("Present"));
                attTable.addCell(headerCell("Percentage"));
                attTable.addCell(normalCell(String.valueOf(total), false));
                attTable.addCell(normalCell(String.valueOf(present), false));
                attTable.addCell(normalCell(String.format("%.1f%%", pct), false));
                doc.add(attTable);
                doc.add(new Paragraph("\n"));
            }

            // ── Fee Summary ─────────────────────────────────────
            if (feeList != null && !feeList.isEmpty()) {
                doc.add(sectionTitle("Fee Summary"));
                PdfPTable feeTable = new PdfPTable(new float[] { 2, 2, 2, 2, 2 });
                feeTable.setWidthPercentage(100);
                feeTable.addCell(headerCell("Academic Year"));
                feeTable.addCell(headerCell("Total (₹)"));
                feeTable.addCell(headerCell("Paid (₹)"));
                feeTable.addCell(headerCell("Pending (₹)"));
                feeTable.addCell(headerCell("Receipt No."));
                for (int i = 0; i < feeList.size(); i++) {
                    Fee f = feeList.get(i);
                    boolean alt = i % 2 == 1;
                    feeTable.addCell(normalCell(f.getAcademicYear(), alt));
                    feeTable.addCell(normalCell(String.format("%.2f", f.getTotalAmount()), alt));
                    feeTable.addCell(normalCell(String.format("%.2f", f.getPaidAmount()), alt));
                    feeTable.addCell(normalCell(String.format("%.2f", f.getPendingAmount()), alt));
                    feeTable.addCell(normalCell(f.getReceiptNo(), alt));
                }
                doc.add(feeTable);
            }

            doc.close();
            log.info("Student report generated: {}", fileName);
            return fileName;

        } catch (Exception e) {
            log.error("Failed to generate student report: {}", e.getMessage(), e);
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 2. ATTENDANCE REPORT
    // ─────────────────────────────────────────────────────────────
    public static String generateAttendanceReport(List<Attendance> list, String filterInfo) {
        String fileName = REPORTS_DIR + "/Attendance_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf";
        ensureDir();
        try {
            Document doc = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(fileName));
            writer.setPageEvent(new PageFooter());
            doc.open();
            addHeader(doc, "Attendance Report" + (filterInfo != null ? " — " + filterInfo : ""));

            PdfPTable table = new PdfPTable(new float[] { 1, 3, 2, 2 });
            table.setWidthPercentage(100);
            table.addCell(headerCell("#"));
            table.addCell(headerCell("Student Name"));
            table.addCell(headerCell("Date"));
            table.addCell(headerCell("Status"));
            for (int i = 0; i < list.size(); i++) {
                Attendance a = list.get(i);
                boolean alt = i % 2 == 1;
                table.addCell(normalCell(String.valueOf(i + 1), alt));
                table.addCell(normalCell(a.getStudentName(), alt));
                table.addCell(normalCell(a.getAttDate() != null ? a.getAttDate().format(DATE_FMT) : "", alt));
                table.addCell(normalCell(a.getStatusFull(), alt));
            }
            doc.add(table);
            doc.close();
            log.info("Attendance report generated: {}", fileName);
            return fileName;
        } catch (Exception e) {
            log.error("Failed to generate attendance report: {}", e.getMessage(), e);
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 3. MARKS REPORT
    // ─────────────────────────────────────────────────────────────
    public static String generateMarksReport(List<Marks> list, String filterInfo) {
        String fileName = REPORTS_DIR + "/Marks_" +
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".pdf";
        ensureDir();
        try {
            Document doc = new Document(PageSize.A4.rotate(), 40, 40, 50, 50);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(fileName));
            writer.setPageEvent(new PageFooter());
            doc.open();
            addHeader(doc, "Marks Report" + (filterInfo != null ? " — " + filterInfo : ""));

            PdfPTable table = new PdfPTable(new float[] { 1, 3, 3, 1, 2, 2, 2, 1 });
            table.setWidthPercentage(100);
            table.addCell(headerCell("#"));
            table.addCell(headerCell("Student Name"));
            table.addCell(headerCell("Subject"));
            table.addCell(headerCell("Sem"));
            table.addCell(headerCell("Internal"));
            table.addCell(headerCell("External"));
            table.addCell(headerCell("Total"));
            table.addCell(headerCell("Grade"));
            for (int i = 0; i < list.size(); i++) {
                Marks m = list.get(i);
                boolean alt = i % 2 == 1;
                table.addCell(normalCell(String.valueOf(i + 1), alt));
                table.addCell(normalCell(m.getStudentName(), alt));
                table.addCell(normalCell(m.getSubject(), alt));
                table.addCell(normalCell(String.valueOf(m.getSemester()), alt));
                table.addCell(normalCell(String.valueOf(m.getInternal()), alt));
                table.addCell(normalCell(String.valueOf(m.getExternal()), alt));
                table.addCell(normalCell(String.valueOf(m.getTotal()), alt));
                table.addCell(normalCell(m.getGrade(), alt));
            }
            doc.add(table);
            doc.close();
            log.info("Marks report generated: {}", fileName);
            return fileName;
        } catch (Exception e) {
            log.error("Failed to generate marks report: {}", e.getMessage(), e);
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 4. FEE RECEIPT
    // ─────────────────────────────────────────────────────────────
    public static String generateFeeReceipt(Fee fee, Student student) {
        String fileName = REPORTS_DIR + "/Receipt_" + fee.getReceiptNo() + ".pdf";
        ensureDir();
        try {
            Document doc = new Document(new Rectangle(400, 600), 30, 30, 40, 40);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(fileName));
            writer.setPageEvent(new PageFooter());
            doc.open();

            addHeader(doc, "Fee Payment Receipt");

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            addInfoRow(table, "Receipt No.", fee.getReceiptNo());
            addInfoRow(table, "Date", fee.getPaymentDate() != null ? fee.getPaymentDate().format(DATE_FMT)
                    : LocalDate.now().format(DATE_FMT));
            addInfoRow(table, "Student ID", String.valueOf(student.getStudentId()));
            addInfoRow(table, "Student Name", student.getName());
            addInfoRow(table, "Department", student.getDeptName() != null ? student.getDeptName() : "");
            addInfoRow(table, "Academic Year", fee.getAcademicYear());
            addInfoRow(table, "Total Fee (₹)", String.format("%.2f", fee.getTotalAmount()));
            addInfoRow(table, "Amount Paid (₹)", String.format("%.2f", fee.getPaidAmount()));
            addInfoRow(table, "Pending (₹)", String.format("%.2f", fee.getPendingAmount()));
            doc.add(table);

            doc.add(new Paragraph("\n"));
            Paragraph thankyou = new Paragraph("Thank you for your payment!", BOLD_FONT);
            thankyou.setAlignment(Element.ALIGN_CENTER);
            doc.add(thankyou);

            doc.close();
            log.info("Fee receipt generated: {}", fileName);
            return fileName;
        } catch (Exception e) {
            log.error("Failed to generate fee receipt: {}", e.getMessage(), e);
            return null;
        }
    }

    // ── Helper: 2-column key-value info row ──────────────────────
    private static void addInfoRow(PdfPTable table, String key, String value) {
        PdfPCell keyCell = new PdfPCell(new Phrase(key, BOLD_FONT));
        keyCell.setPadding(5);
        keyCell.setBackgroundColor(ROW_ALT_BG);
        table.addCell(keyCell);
        PdfPCell valCell = new PdfPCell(new Phrase(value != null ? value : "", NORMAL_FONT));
        valCell.setPadding(5);
        table.addCell(valCell);
    }

    private static Paragraph sectionTitle(String text) {
        Paragraph p = new Paragraph(text, BOLD_FONT);
        p.setSpacingBefore(6);
        p.setSpacingAfter(4);
        return p;
    }

    /** Opens the generated PDF file using the OS default viewer. */
    public static void openPDF(String filePath) {
        try {
            java.awt.Desktop.getDesktop().open(new File(filePath));
        } catch (IOException e) {
            log.warn("Could not auto-open PDF: {}", e.getMessage());
        }
    }
}
