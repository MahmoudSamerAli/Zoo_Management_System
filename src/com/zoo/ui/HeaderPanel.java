package com.zoo.ui;

import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {
    public HeaderPanel() {
        setBackground(ZooTheme.PRIMARY_DEEP_GREEN);
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        JLabel logoLabel = new JLabel(new ImageIcon(createPawPrintIcon(60)));
        logoLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("ZOO MANAGEMENT SYSTEM");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentY(Component.CENTER_ALIGNMENT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        add(logoLabel);
        add(titleLabel);
        add(Box.createHorizontalGlue());
    }

    Image createPawPrintIcon(int size) {
        return ZooTheme.createPawPrintIcon(size).getImage();
    }
}