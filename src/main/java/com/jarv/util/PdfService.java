package com.jarv.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.jarv.domain.WorkOrder;
import com.jarv.domain.WorkOrderLine;

import java.awt.Color;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;

public class PdfService {

    public static void exportWorkOrder(WorkOrder workOrder, String filePath) throws Exception {
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font subtitleFont = new Font(Font.HELVETICA, 12, Font.BOLD);
        Font normalFont = new Font(Font.HELVETICA, 10);
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);

        Paragraph title = new Paragraph("Bikeshop Manager", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("Encargo #" + workOrder.getId(), subtitleFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(20);
        document.add(subtitle);

        document.add(new Paragraph("Datos del cliente", subtitleFont));
        document.add(new Paragraph("Nombre: " + workOrder.getCustomer().getName() + " " + workOrder.getCustomer().getFirstSurname(), normalFont));
        document.add(new Paragraph("Teléfono: " + workOrder.getCustomer().getPhoneNumber(), normalFont));
        document.add(new Paragraph("Email: " + workOrder.getCustomer().getEmail(), normalFont));

        Paragraph encargoDatos = new Paragraph("Datos del encargo", subtitleFont);
        encargoDatos.setSpacingBefore(15);
        document.add(encargoDatos);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        document.add(new Paragraph("Fecha estimada: " + workOrder.getEstimatedDate().format(formatter), normalFont));

        document.add(new Paragraph("Estado: " + workOrder.getStatus().getDisplayName(), normalFont));
        if (workOrder.getBicycle() != null) {
            document.add(new Paragraph("Bicicleta: " + workOrder.getBicycle().getBrand() + " " + workOrder.getBicycle().getModel(), normalFont));
        }
        if (workOrder.getComments() != null && !workOrder.getComments().isEmpty()) {
            document.add(new Paragraph("Comentarios: " + workOrder.getComments(), normalFont));
        }

        Paragraph lineasTitle = new Paragraph("Detalle", subtitleFont);
        lineasTitle.setSpacingBefore(15);
        lineasTitle.setSpacingAfter(8);
        document.add(lineasTitle);

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2f, 4f, 2f, 2f, 2f});

        for (String col : new String[]{"Tipo", "Descripción", "Precio unit.", "Cantidad", "Subtotal"}) {
            PdfPCell cell = new PdfPCell(new Phrase(col, headerFont));
            cell.setBackgroundColor(new Color(61, 90, 128));
            cell.setPadding(6);
            table.addCell(cell);
        }

        for (WorkOrderLine line : workOrder.getLines()) {
            String tipo = line.getPiece() != null ? "Pieza" : "Prestación";
            String nombre = line.getPiece() != null ? line.getPiece().getName() : line.getLabor().getName();
            table.addCell(new PdfPCell(new Phrase(tipo, normalFont)));
            table.addCell(new PdfPCell(new Phrase(nombre, normalFont)));
            table.addCell(new PdfPCell(new Phrase(line.getUnitPrice() + " €", normalFont)));
            table.addCell(new PdfPCell(new Phrase(String.valueOf(line.getQuantity()), normalFont)));
            table.addCell(new PdfPCell(new Phrase(line.getSubtotal() + " €", normalFont)));
        }
        document.add(table);

        Paragraph estimatedTime = new Paragraph("Tiempo estimado: " + workOrder.getEstimatedTime() + " min", normalFont);
        estimatedTime.setSpacingBefore(10);
        document.add(estimatedTime);

        Paragraph total = new Paragraph("Total: " + workOrder.getTotalPrice() + " €", new Font(Font.HELVETICA, 12, Font.BOLD));
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);

        document.close();
    }
}

