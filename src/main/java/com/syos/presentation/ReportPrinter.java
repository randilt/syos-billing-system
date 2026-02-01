package com.syos.presentation;

import com.syos.application.usecase.report.Report;

import java.util.List;
import java.util.Map;

public class ReportPrinter {
    public void print(Report report) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println(report.getTitle());
        System.out.println("=".repeat(80));

        List<Map<String, Object>> data = report.getData();
        if (data.isEmpty()) {
            System.out.println("No data available.");
            return;
        }

        for (Map<String, Object> row : data) {
            System.out.println(formatRow(row));
        }

        System.out.println("=".repeat(80));
        System.out.println("Total records: " + data.size());
    }

    private String formatRow(Map<String, Object> row) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (sb.length() > 0) {
                sb.append(" | ");
            }
            sb.append(entry.getKey()).append(": ").append(entry.getValue());
        }
        return sb.toString();
    }
}
