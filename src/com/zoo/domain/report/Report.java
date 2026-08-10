package com.zoo.domain.report;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class Report {
    private final List<String> headers;
    private final List<List<String>> rows;

    public Report(List<String> headers, List<List<String>> rows) {
        this.headers = headers;
        this.rows = rows;
    }

    public void saveToCsv(String filePath) throws IOException {
        try (FileWriter fw = new FileWriter(filePath)) {
            fw.write(String.join(",", headers) + "\n");
            for (List<String> row : rows) {
                fw.write(String.join(",", row) + "\n");
            }
        }
    }
}