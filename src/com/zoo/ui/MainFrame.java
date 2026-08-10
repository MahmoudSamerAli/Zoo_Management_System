package com.zoo.ui;

import com.zoo.persistence.DatabaseManager;
import com.zoo.ui.panels.*;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final String userRole;

    public MainFrame(String userRole) {
        this.userRole = userRole;
        setTitle("Zoo Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setIconImage(createFrameIcon());

        GradientPanel mainPanel = new GradientPanel(new Color(200, 230, 201), new Color(139, 195, 74));
        mainPanel.setLayout(new BorderLayout());
        mainPanel.add(new HeaderPanel(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(ZooTheme.SUBHEADER_FONT);
        tabbedPane.setForeground(ZooTheme.TEXT_DARK);
        tabbedPane.setBackground(ZooTheme.BACKGROUND_LIGHT);
        tabbedPane.setOpaque(true);

        // Common panels for all roles
        tabbedPane.addTab("Species", createTabPanel(new SpeciesPanel(this)));
        tabbedPane.addTab("Individual Animals", createTabPanel(new AnimalPanel(this)));
        tabbedPane.addTab("Enclosures", createTabPanel(new EnclosurePanel(this)));
        tabbedPane.addTab("Employees", createTabPanel(new EmployeePanel(this)));
        tabbedPane.addTab("Visitors / Tickets", createTabPanel(new VisitorPanel(this)));
        tabbedPane.addTab("Finances", createTabPanel(new IncomePanel(this)));
        tabbedPane.addTab("Animal Report", createTabPanel(new AnimalReportPanel()));

        // Only ADMIN sees the financial Reports panel
        if ("ADMIN".equalsIgnoreCase(userRole)) {
            tabbedPane.addTab("Reports", createTabPanel(new ReportingPanel(this)));
        }

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Bottom toolbar with sync (visible for all roles – you may hide for non-admins if desired)
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(ZooTheme.PRIMARY_DEEP_GREEN);
        JButton syncButton = ZooTheme.createStyledButton("Sync File → SQL");
        syncButton.setBackground(ZooTheme.ACCENT_GOLD);
        syncButton.setForeground(Color.BLACK);
        syncButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                syncButton.setBackground(ZooTheme.PRIMARY_LEAF_GREEN);
                syncButton.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                syncButton.setBackground(ZooTheme.ACCENT_GOLD);
                syncButton.setForeground(Color.BLACK);
            }
        });
        syncButton.addActionListener(e -> {
            try {
                DatabaseManager.getInstance().syncFileToSql();
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Synchronisation completed successfully.", "Sync", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Sync failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });
        bottomBar.add(syncButton);
        mainPanel.add(bottomBar, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createTabPanel(JPanel panel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(255, 255, 255, 200));
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }

    private Image createFrameIcon() {
        return new HeaderPanel().createPawPrintIcon(32);
    }
}