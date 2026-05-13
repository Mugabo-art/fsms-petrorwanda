package com.petrorwanda.fsms.controller;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.petrorwanda.fsms.model.Sale;
import com.petrorwanda.fsms.service.SaleService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * ReportsController — REST API for generating reports.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportsController {

    private final SaleService saleService;

    public ReportsController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping("/sales/csv")
    public ResponseEntity<byte[]> exportSalesReportCsv() throws IOException {
        List<Sale> sales = saleService.getAllSales();

        StringBuilder csv = new StringBuilder();
        csv.append("ID,Fuel ID,Employee ID,Quantity Liters,Total Amount,Payment Method,Sale Date\n");

        for (Sale sale : sales) {
            csv.append(sale.getId()).append(",")
                    .append(sale.getFuelId()).append(",")
                    .append(sale.getEmployeeId()).append(",")
                    .append(sale.getQuantityLiters()).append(",")
                    .append(sale.getTotalAmount()).append(",")
                    .append(sale.getPaymentMethod()).append(",")
                    .append(sale.getSaleDate()).append("\n");
        }

        byte[] csvBytes = csv.toString().getBytes();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDispositionFormData("attachment", "sales_report.csv");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvBytes);
    }

    @GetMapping("/sales/pdf")
    public ResponseEntity<byte[]> exportSalesReportPdf() throws IOException {
        List<Sale> sales = saleService.getAllSales();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        Document document = new Document(pdfDoc);

        // Add title
        Paragraph title = new Paragraph("PetroRwanda FSMS - Sales Report")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(18);
        document.add(title);
        document.add(new Paragraph("\n"));

        // Create table
        Table table = new Table(UnitValue.createPercentArray(new float[] { 2, 3, 3, 2, 3, 3, 4 }))
                .useAllAvailableWidth();

        // Add headers
        table.addHeaderCell("ID");
        table.addHeaderCell("Fuel ID");
        table.addHeaderCell("Employee ID");
        table.addHeaderCell("Liters");
        table.addHeaderCell("Total Amount");
        table.addHeaderCell("Payment");
        table.addHeaderCell("Date");

        // Add data rows
        for (Sale sale : sales) {
            table.addCell(String.valueOf(sale.getId()));
            table.addCell(String.valueOf(sale.getFuelId()));
            table.addCell(String.valueOf(sale.getEmployeeId()));
            table.addCell(String.format("%.2f", sale.getQuantityLiters()));
            table.addCell(String.format("%.2f", sale.getTotalAmount()));
            table.addCell(sale.getPaymentMethod());
            table.addCell(sale.getSaleDate().toString());
        }

        document.add(table);
        document.close();

        byte[] pdfBytes = baos.toByteArray();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "sales_report.pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}