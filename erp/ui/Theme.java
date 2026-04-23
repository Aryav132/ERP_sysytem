package edu.univ.erp.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;

import javax.swing.ImageIcon;

public class Theme {
    public static final Color PRIMARY = new Color(0, 102, 102);
    public static final Color SECONDARY = new Color(245, 245, 245);
    public static final Color TEXT_DARK = new Color(50, 50, 50);
    public static final Color TEXT_WHITE = Color.WHITE;
        
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);

    public static final Font SUB_FONT = new Font("Segoe UI", Font.BOLD, 14);

    public static final Font STANDARD_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public static final Font SMALL_ITALIC = new Font("Segoe UI", Font.ITALIC, 12);

    public static ImageIcon loadIcon(String filename, int width, int height) {
        try {
            java.net.URL imgURL = Theme.class.getResource("/images/" + filename);
            if (imgURL == null) imgURL = Theme.class.getResource("images/" + filename);
            
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                return new ImageIcon(img);
            } else {
                System.err.println("Could not find image: " + filename);
                return null;
            }
        } catch (Exception e) {
            return null;
        }
    }
}