// ============================================================
// PATTERN: Singleton
// ============================================================
package com.zoo.util;

import java.io.*;
import java.time.LocalDateTime;

public class Logger {
    private static Logger instance;
    private PrintWriter writer;

    private Logger() {
        try {
            String logDir = "D:\\University\\AASTMT\\6thTerm\\Projects\\ZooManagementSystemProject\\zoo_logs";
            new File(logDir).mkdirs();
            writer = new PrintWriter(new FileWriter(logDir + "\\zoo.log", true), true);
        } catch (IOException e) {
            e.printStackTrace();
            writer = null;
        }
    }

    public static Logger getInstance() {
        if (instance == null) instance = new Logger();
        return instance;
    }

    public void info(String message) {
        String entry = LocalDateTime.now() + " [INFO] " + message;
        System.out.println(entry);
        if (writer != null) writer.println(entry);
    }
}