package com.pushpendra.expensemanager.application.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.pushpendra.expensemanager.application.dto.CategoryExpenseDto;
import com.pushpendra.expensemanager.application.dto.MonthlyReportDto;
import com.pushpendra.expensemanager.domain.exception.ValidationException;
import com.pushpendra.expensemanager.domain.model.FinancialTransaction;
import com.pushpendra.expensemanager.domain.repository.FinancialTransactionRepository;

/** Application service for user-requested CSV and PDF exports. */
public final class ExportApplicationService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExportApplicationService.class);
    private static final PDType1Font FONT = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private final FinancialTransactionRepository transactions;
    private final ReportApplicationService reports;

    public ExportApplicationService(FinancialTransactionRepository transactions, ReportApplicationService reports) {
        this.transactions = transactions;
        this.reports = reports;
    }

    public Path exportTransactionsCsv(long userId, LocalDate from, LocalDate to, Path output) {
        List<FinancialTransaction> rows = transactionsFor(userId, from, to);
        Path target = prepareOutput(output, ".csv");
        try (var writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            writer.write("id,type,category_id,date,amount,currency,merchant_or_source,description");
            writer.write(System.lineSeparator());
            for (FinancialTransaction row : rows) {
                writeCsvRow(writer,
                        row.id(), row.type(), row.categoryId(), row.transactionDate(),
                        row.amount().amount(), row.amount().currency().getCurrencyCode(),
                        row.merchantName(), row.note());
            }
            LOGGER.info("Transactions exported to CSV: userId={}, count={}, path={}", userId, rows.size(), target);
            return target;
        } catch (IOException e) {
            throw new ValidationException("Unable to write CSV export: " + e.getMessage());
        }
    }

    public Path exportMonthlyReportCsv(long userId, YearMonth month, Path output) {
        MonthlyReportDto summary = reports.monthly(userId, month);
        List<CategoryExpenseDto> categories = reports.categoryExpenses(userId, month);
        Path target = prepareOutput(output, ".csv");
        try (var writer = Files.newBufferedWriter(target, StandardCharsets.UTF_8)) {
            writer.write("report_type,month,income,expense,balance,savings_rate_percent,category_id,category_name,category_expense");
            writer.write(System.lineSeparator());
            writeCsvRow(writer, "SUMMARY", month, summary.income(), summary.expense(), summary.balance(),
                    summary.savingsRatePercent(), "", "", "");
            for (CategoryExpenseDto category : categories) {
                writeCsvRow(writer, "CATEGORY", month, "", "", "", "", category.categoryId(),
                        category.categoryName(), category.expense());
            }
            LOGGER.info("Monthly report exported to CSV: userId={}, month={}, path={}", userId, month, target);
            return target;
        } catch (IOException e) {
            throw new ValidationException("Unable to write report CSV: " + e.getMessage());
        }
    }

    public Path exportTransactionsPdf(long userId, LocalDate from, LocalDate to, Path output) {
        List<FinancialTransaction> rows = transactionsFor(userId, from, to);
        Path target = prepareOutput(output, ".pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            float y;
            int index = 0;
            while (index < rows.size() || index == 0) {
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    y = startPage(content, "AI Expense Manager - Transaction Report", from + " to " + to);
                    while (index < rows.size() && y >= 55) {
                        y = writeTransaction(content, rows.get(index++), y);
                    }
                }
                if (index >= rows.size()) break;
                page = new PDPage();
                document.addPage(page);
            }
            document.save(target.toFile());
            LOGGER.info("Transactions exported to PDF: userId={}, count={}, path={}", userId, rows.size(), target);
            return target;
        } catch (IOException e) {
            throw new ValidationException("Unable to write transaction PDF: " + e.getMessage());
        }
    }

    public Path exportMonthlyReportPdf(long userId, YearMonth month, Path output) {
        MonthlyReportDto summary = reports.monthly(userId, month);
        List<CategoryExpenseDto> categories = reports.categoryExpenses(userId, month);
        Path target = prepareOutput(output, ".pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = startPage(content, "AI Expense Manager - Monthly Report", month.toString());
                y = writeLine(content, "Income: " + summary.income(), 50, y, BOLD);
                y = writeLine(content, "Expense: " + summary.expense(), 50, y, FONT);
                y = writeLine(content, "Balance: " + summary.balance(), 50, y, FONT);
                y = writeLine(content, "Savings rate: " + summary.savingsRatePercent() + "%", 50, y, FONT);
                y -= 8;
                y = writeLine(content, "Category-wise expenses", 50, y, BOLD);
                for (CategoryExpenseDto category : categories) {
                    if (y < 55) break;
                    y = writeLine(content, truncate(category.categoryName(), 34) + " - " + category.expense(), 60, y, FONT);
                }
            }
            document.save(target.toFile());
            LOGGER.info("Monthly report exported to PDF: userId={}, month={}, path={}", userId, month, target);
            return target;
        } catch (IOException e) {
            throw new ValidationException("Unable to write report PDF: " + e.getMessage());
        }
    }

    private List<FinancialTransaction> transactionsFor(long userId, LocalDate from, LocalDate to) {
        if (userId <= 0 || from == null || to == null || from.isAfter(to)) {
            throw new ValidationException("A valid export date range is required");
        }
        return transactions.findByUserAndDateRange(userId, from, to);
    }

    private Path prepareOutput(Path output, String extension) {
        if (output == null) throw new ValidationException("Output path is required");
        Path target = output.toAbsolutePath().normalize();
        if (!target.getFileName().toString().toLowerCase().endsWith(extension)) {
            target = target.resolveSibling(target.getFileName() + extension);
        }
        try {
            if (target.getParent() != null) Files.createDirectories(target.getParent());
        } catch (IOException e) {
            throw new ValidationException("Unable to prepare export directory: " + e.getMessage());
        }
        return target;
    }

    private static void writeCsvRow(java.io.Writer writer, Object... values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) writer.write(',');
            writer.write(csv(values[i]));
        }
        writer.write(System.lineSeparator());
    }

    private static String csv(Object value) {
        if (value == null) return "";
        String text = String.valueOf(value);
        if (text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }

    private static float startPage(PDPageContentStream content, String title, String subtitle) throws IOException {
        content.beginText();
        content.setFont(BOLD, 16);
        content.newLineAtOffset(50, 750);
        content.showText(safePdf(title));
        content.endText();
        return writeLine(content, subtitle, 50, 725, FONT);
    }

    private static float writeTransaction(PDPageContentStream content, FinancialTransaction row, float y) throws IOException {
        String line = String.format("%d | %s | cat:%d | %s | %s %s | %s",
                row.id(), row.type(), row.categoryId(), row.transactionDate(),
                row.amount().amount(), row.amount().currency().getCurrencyCode(),
                truncate(row.merchantName() == null ? row.note() : row.merchantName(), 38));
        return writeLine(content, line, 50, y, FONT);
    }

    private static float writeLine(PDPageContentStream content, String text, float x, float y, PDType1Font font) throws IOException {
        content.beginText();
        content.setFont(font, 9);
        content.newLineAtOffset(x, y);
        content.showText(safePdf(text));
        content.endText();
        return y - 14;
    }

    private static String truncate(String value, int max) {
        if (value == null) return "";
        return value.length() <= max ? value : value.substring(0, max - 3) + "...";
    }

    private static String safePdf(String value) {
        if (value == null) return "";
        return value.replaceAll("[^\\x20-\\x7E]", "?");
    }
}
