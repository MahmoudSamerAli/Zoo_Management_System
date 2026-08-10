package com.zoo;

import com.zoo.auth.LoginService;
import com.zoo.persistence.DatabaseManager;
import com.zoo.ui.LoginPanel;
import com.zoo.ui.MainFrame;
import com.zoo.util.Logger;
import javax.swing.*;

public class Main {

    private static String loggedInRole;  // captured after login

    public static void main(String[] args) {
        // Ensure database tables exist (including ZooDB_Users)
        LoginService.getInstance().ensureUsersTableExists();

        SwingUtilities.invokeLater(() -> {
            // Create the login panel, but store the reference after construction
            LoginPanel loginPanel = new LoginPanel();
            // Set the callback after construction
            loginPanel.setOnLoginSuccess(() -> {
                String role = loginPanel.getLoggedInRole();
                if (role == null) role = "STAFF";
                MainFrame mainFrame = new MainFrame(role);
                mainFrame.setVisible(true);
            });
            loginPanel.setVisible(true);
        });
        
    }
}

//============================================================
//Flow:
//  1. DatabaseManager initialises (SQL or CSV fallback).
//  2. LoginService seeds the ZooDB_Users table if needed.
//  3. LoginPanel is shown.
//  4. On successful login → LoginPanel closes → MainFrame opens.
//============================================================

