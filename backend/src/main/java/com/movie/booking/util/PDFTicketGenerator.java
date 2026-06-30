package com.movie.booking.util;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.movie.booking.entity.Booking;
import com.movie.booking.entity.Seat;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PDFTicketGenerator {

    public byte[] generateTicketPDF(Booking booking, List<Seat> bookedSeats) {
        Document document = new Document(PageSize.A5.rotate());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Font labelFont = new Font(Font.HELVETICA, 10, Font.BOLD);
            Font valueFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
            Font bannerFont = new Font(Font.HELVETICA, 20, Font.BOLD);

            Paragraph header = new Paragraph("AI MOVIE TICKET RESERVATION", bannerFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(20);
            document.add(header);

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.5f, 1.5f});

            PdfPCell detailsCell = new PdfPCell();
            detailsCell.setBorder(Rectangle.NO_BORDER);

            detailsCell.addElement(createField("Ticket ID: ", "MOV-" + booking.getId(), labelFont, valueFont));
            detailsCell.addElement(createField("Movie Name: ", booking.getShow().getMovie().getTitle(), labelFont, valueFont));
            detailsCell.addElement(createField("Theater: ", booking.getShow().getScreen().getTheater().getName(), labelFont, valueFont));
            detailsCell.addElement(createField("Screen: ", booking.getShow().getScreen().getName(), labelFont, valueFont));

            String seatNumbers = bookedSeats.stream()
                    .map(Seat::getSeatNumber)
                    .collect(Collectors.joining(", "));
            detailsCell.addElement(createField("Seat(s): ", seatNumbers, labelFont, valueFont));

            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm a");
            detailsCell.addElement(createField("Show Date & Time: ", booking.getShow().getShowTime().format(dtf), labelFont, valueFont));
            detailsCell.addElement(createField("Total Price: ", "$" + String.format("%.2f", booking.getTotalPrice()), labelFont, valueFont));
            detailsCell.addElement(createField("Customer: ", booking.getUser().getName(), labelFont, valueFont));
            detailsCell.addElement(createField("Status: ", booking.getStatus(), labelFont, valueFont));

            table.addCell(detailsCell);

            PdfPCell qrCell = new PdfPCell();
            qrCell.setBorder(Rectangle.NO_BORDER);
            qrCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            qrCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

            if (booking.getQrCode() != null) {
                byte[] qrBytes = Base64.getDecoder().decode(booking.getQrCode());
                Image qrImage = Image.getInstance(qrBytes);
                qrImage.scaleAbsolute(120, 120);
                qrCell.addElement(qrImage);
            } else {
                Paragraph noQr = new Paragraph("No QR Code", valueFont);
                qrCell.addElement(noQr);
            }

            table.addCell(qrCell);

            document.add(table);
            document.close();

        } catch (Exception e) {
            System.err.println("Error creating PDF ticket: " + e.getMessage());
        }

        return out.toByteArray();
    }

    private Paragraph createField(String label, String value, Font labelFont, Font valueFont) {
        Paragraph p = new Paragraph();
        p.add(new Chunk(label, labelFont));
        p.add(new Chunk(value, valueFont));
        p.setSpacingAfter(4);
        return p;
    }
}
