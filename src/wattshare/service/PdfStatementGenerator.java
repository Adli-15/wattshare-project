package wattshare.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.*;
import wattshare.model.*;

public class PdfStatementGenerator {

    public void write(BillPeriod period, Statement s, boolean draft, Path folder)
            throws IOException, DocumentException {
        Files.createDirectories(folder);
        Path file = folder.resolve("bill-" + period.start() + "-resident-" + s.residentId() + ".pdf");
        try (OutputStream out = Files.newOutputStream(file)) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph("WattShare Statement" + (draft ? " (DRAFT)" : "")));
            doc.add(new Paragraph("Resident: " + s.name()));
            doc.add(new Paragraph("Period: " + period));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            for (String heading : new String[] {"Appliance", "Method", "Total kWh", "Your kWh"})
                table.addCell(heading);
            BigDecimal listed = BigDecimal.ZERO;
            for (Statement.Line line : s.lines()) {
                table.addCell(line.appliance());
                table.addCell(line.method());
                table.addCell(String.format("%.2f", line.totalKwh()));
                table.addCell(String.format("%.2f", line.share()));
                listed = listed.add(line.share());
            }
            doc.add(table);

            doc.add(new Paragraph(String.format("Unlisted usage share: %.2f kWh",
                    s.finalKwh().subtract(listed).abs())));
            doc.add(new Paragraph(String.format("Total: %.2f kWh", s.finalKwh())));
            doc.add(new Paragraph(String.format("Amount due: RM%.2f", s.amount())));
            doc.close();
        }
    }
}