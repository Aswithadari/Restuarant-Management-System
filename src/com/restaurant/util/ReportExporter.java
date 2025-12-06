package com.restaurant.util;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class ReportExporter {

    public static void exportToCSV(String fileName, List<Map<String, Object>> data, String[] headers) {
        try (FileWriter writer = new FileWriter(fileName)) {
            // Write Headers
            for (int i = 0; i < headers.length; i++) {
                writer.append(headers[i]);
                if (i < headers.length - 1)
                    writer.append(",");
            }
            writer.append("\n");

            // Write Data
            for (Map<String, Object> row : data) {
                for (int i = 0; i < headers.length; i++) {
                    Object value = row.get(headers[i]); // Assuming keys match headers for simplicity, or we map them
                    // Actually, headers are usually display names. Keys are different.
                    // Let's assume headers are the keys for simplicity in this helper, or we pass
                    // keys separately.
                    // To be more robust, let's pass keys.
                    // But for now, let's just iterate over values if order is guaranteed? No, Map
                    // is unordered.
                    // Let's change signature to accept keys.
                    writer.append(value != null ? value.toString() : "");
                    if (i < headers.length - 1)
                        writer.append(",");
                }
                writer.append("\n");
            }
            System.out.println("Report exported to " + fileName);
            LoggerHelper.logInfo("Report exported: " + fileName);
        } catch (IOException e) {
            System.err.println("Error exporting report: " + e.getMessage());
            LoggerHelper.logError("Error exporting report", e);
        }
    }

    // Overloaded method to handle keys mapping
    public static void exportToCSV(String fileName, List<Map<String, Object>> data, String[] headers, String[] keys) {
        try (FileWriter writer = new FileWriter(fileName)) {
            // Write Headers
            for (int i = 0; i < headers.length; i++) {
                writer.append(headers[i]);
                if (i < headers.length - 1)
                    writer.append(",");
            }
            writer.append("\n");

            // Write Data
            for (Map<String, Object> row : data) {
                for (int i = 0; i < keys.length; i++) {
                    Object value = row.get(keys[i]);
                    writer.append(value != null ? value.toString() : "");
                    if (i < keys.length - 1)
                        writer.append(",");
                }
                writer.append("\n");
            }
            System.out.println("Report exported to " + fileName);
            LoggerHelper.logInfo("Report exported: " + fileName);
        } catch (IOException e) {
            System.err.println("Error exporting report: " + e.getMessage());
            LoggerHelper.logError("Error exporting report", e);
        }
    }
}
