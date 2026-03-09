package utils;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import model.Ticket;

import java.time.format.DateTimeFormatter;

public class PdfGenerator {
    public static String generateBill(Ticket ticket, double amount, String exitTimeStr) {
        String fileName = "bill_" + ticket.getTicketId().replaceAll("[^a-zA-Z0-9]", "_") + ".pdf";

        try {
            PdfWriter writer = new PdfWriter(fileName);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("🚗 PARKING RECEIPT").setBold().setFontSize(20));
            document.add(new Paragraph("Aditya Parking Hub - Mumbai"));
            document.add(new Paragraph("Ticket ID: " + ticket.getTicketId()));
            document.add(new Paragraph("Vehicle: " + ticket.getVehicle()));
            document.add(new Paragraph("Floor " + ticket.getFloorNumber() + " | Slot " + ticket.getSlotNumber()));
            document.add(new Paragraph("Entry: " + ticket.getEntryTime().format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a"))));
            document.add(new Paragraph("Exit : " + exitTimeStr));
            document.add(new Paragraph("\nTOTAL AMOUNT: ₹ " + String.format("%.2f", amount)).setBold());
            document.add(new Paragraph("Thank you! Visit again 😊"));

            document.close();
            return fileName;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}