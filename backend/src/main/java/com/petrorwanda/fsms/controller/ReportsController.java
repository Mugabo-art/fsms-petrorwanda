package com.petrorwanda.fsms.controller;

import com.petrorwanda.fsms.model.Sale;
import com.petrorwanda.fsms.service.SaleService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}