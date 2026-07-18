package com.pharma.opd.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.pharma.opd.model.OpdEntry;
import com.pharma.opd.model.OpdMedicineItem;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfService {

    public ByteArrayInputStream generateOpdBill(OpdEntry entry) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Header
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph header = new Paragraph("PharmaOPD Management System", headFont);
            header.setAlignment(Element.ALIGN_CENTER);
            document.add(header);
            document.add(new Paragraph("OPD Consultation Bill", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(Chunk.NEWLINE);

            // Patient Info
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.addCell(getCell("UHID: " + entry.getUhid(), Element.ALIGN_LEFT));
            infoTable.addCell(
                    getCell("Date: " + entry.getVisitDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")),
                            Element.ALIGN_RIGHT));
            infoTable.addCell(getCell(
                    "Patient: "
                            + (entry.getPatient() != null ? entry.getPatient().getName() : entry.getTempPatientName()),
                    Element.ALIGN_LEFT));
            infoTable.addCell(getCell("Doctor: " + (entry.getDoctor() != null ? entry.getDoctor().getName() : "N/A"),
                    Element.ALIGN_RIGHT));
            document.add(infoTable);
            document.add(Chunk.NEWLINE);

            // Bill Items Table
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new int[] { 4, 2, 2, 2 });

            addTableHeader(table, "Particulars");
            addTableHeader(table, "Price");
            addTableHeader(table, "Qty");
            addTableHeader(table, "Total");

            // Row for Consultation
            table.addCell("Doctor Consultation Fee");
            table.addCell("₹" + entry.getConsultationFees());
            table.addCell("1");
            table.addCell("₹" + entry.getConsultationFees());

            // Rows for Medicines
            for (OpdMedicineItem item : entry.getMedicines()) {
                table.addCell(item.getMedicineName());
                table.addCell("₹" + item.getUnitPrice());
                table.addCell(String.valueOf(item.getQuantity()));
                table.addCell("₹" + item.getTotalPrice());
            }

            document.add(table);
            document.add(Chunk.NEWLINE);

            // Grand Total
            Paragraph total = new Paragraph("Grand Total: ₹" + entry.getGrandTotal(), headFont);
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);

            Paragraph paid = new Paragraph("Paid Amount: ₹" + entry.getPaidAmount(),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            paid.setAlignment(Element.ALIGN_RIGHT);
            document.add(paid);

            // Clinical Prescription & Notes Section
            if ((entry.getPrescriptionNotes() != null && !entry.getPrescriptionNotes().isBlank()) ||
                (entry.getTests() != null && !entry.getTests().isBlank()) ||
                (entry.getFollowUp() != null && !entry.getFollowUp().isBlank()) ||
                (entry.getRemarks() != null && !entry.getRemarks().isBlank())) {
                document.add(Chunk.NEWLINE);
                document.add(new Paragraph("Clinical Directions & Notes:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
                document.add(Chunk.NEWLINE);

                PdfPTable notesTable = new PdfPTable(2);
                notesTable.setWidthPercentage(100);
                notesTable.setWidths(new int[]{3, 7});

                if (entry.getPrescriptionNotes() != null && !entry.getPrescriptionNotes().isBlank()) {
                    PdfPCell labelCell = getCell("Treatment / Rx:", Element.ALIGN_LEFT);
                    labelCell.setPaddingBottom(5);
                    notesTable.addCell(labelCell);
                    PdfPCell valCell = getCell(entry.getPrescriptionNotes(), Element.ALIGN_LEFT);
                    valCell.setPaddingBottom(5);
                    notesTable.addCell(valCell);
                }
                if (entry.getTests() != null && !entry.getTests().isBlank()) {
                    PdfPCell labelCell = getCell("Diagnostics / Tests:", Element.ALIGN_LEFT);
                    labelCell.setPaddingBottom(5);
                    notesTable.addCell(labelCell);
                    PdfPCell valCell = getCell(entry.getTests(), Element.ALIGN_LEFT);
                    valCell.setPaddingBottom(5);
                    notesTable.addCell(valCell);
                }
                if (entry.getFollowUp() != null && !entry.getFollowUp().isBlank()) {
                    PdfPCell labelCell = getCell("Follow-up:", Element.ALIGN_LEFT);
                    labelCell.setPaddingBottom(5);
                    notesTable.addCell(labelCell);
                    PdfPCell valCell = getCell(entry.getFollowUp(), Element.ALIGN_LEFT);
                    valCell.setPaddingBottom(5);
                    notesTable.addCell(valCell);
                }
                if (entry.getRemarks() != null && !entry.getRemarks().isBlank()) {
                    PdfPCell labelCell = getCell("Remarks:", Element.ALIGN_LEFT);
                    labelCell.setPaddingBottom(5);
                    notesTable.addCell(labelCell);
                    PdfPCell valCell = getCell(entry.getRemarks(), Element.ALIGN_LEFT);
                    valCell.setPaddingBottom(5);
                    notesTable.addCell(valCell);
                }
                document.add(notesTable);
            }

            document.close();

        } catch (DocumentException ex) {
            ex.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private void addTableHeader(PdfPTable table, String headerTitle) {
        PdfPCell header = new PdfPCell();
        header.setBackgroundColor(BaseColor.LIGHT_GRAY);
        header.setBorderWidth(1);
        header.setPhrase(new Phrase(headerTitle));
        table.addCell(header);
    }

    private PdfPCell getCell(String text, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setPadding(0);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(PdfPCell.NO_BORDER);
        return cell;
    }
}
