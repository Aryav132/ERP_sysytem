package edu.univ.erp.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;

import edu.univ.erp.auth.AuthService;
import edu.univ.erp.model.User;

public class LoginFrame extends JFrame {

    private JTextField userField;
    private JPasswordField passField;
    private AuthService authService;

    public LoginFrame() {
        this.authService = new AuthService();
        
        setTitle("IIITD ERP - Login");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JLabel imageLabel = new JLabel();
        ImageIcon campusIcon = edu.univ.erp.ui.Theme.loadIcon("logo.png", 400, 500); 
        if (campusIcon != null) imageLabel.setIcon(campusIcon);
        imageLabel.setBackground(Color.BLACK);
        imageLabel.setOpaque(true);
        
        JPanel rightPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(225, 245, 245); 
                Color color2 = Color.WHITE;
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        rightPanel.setOpaque(false); 
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER; 
        gbc.fill = GridBagConstraints.NONE; 
        
        gbc.gridx = 0; gbc.gridy = 0; 
        gbc.insets = new Insets(20, 0, 10, 0); 
        
        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = edu.univ.erp.ui.Theme.loadIcon("logo.png.jpg", 80, 80); 
        if (logoIcon != null) logoLabel.setIcon(logoIcon);
        rightPanel.add(logoLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0); 
        
        JLabel titleLabel = new JLabel("IIIT Delhi ERP");
        titleLabel.setFont(edu.univ.erp.ui.Theme.HEADER_FONT);
        titleLabel.setForeground(edu.univ.erp.ui.Theme.PRIMARY);
        rightPanel.add(titleLabel, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 5, 5, 0); 
        
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(edu.univ.erp.ui.Theme.SUB_FONT);
        rightPanel.add(userLabel, gbc);
        
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0); 
        
        userField = new JTextField();
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 14)); 
        userField.setHorizontalAlignment(JTextField.LEFT);
        userField.setPreferredSize(new Dimension(220, 30)); 
        rightPanel.add(userField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 5, 5, 0);
        
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(edu.univ.erp.ui.Theme.SUB_FONT);
        rightPanel.add(passLabel, gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0); 
        
        passField = new JPasswordField();
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setHorizontalAlignment(JTextField.LEFT);
        passField.setPreferredSize(new Dimension(220, 30)); 
        rightPanel.add(passField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        
        JButton loginBtn = new JButton("Login");
        loginBtn.setFont(edu.univ.erp.ui.Theme.SUB_FONT);
        loginBtn.setBackground(edu.univ.erp.ui.Theme.PRIMARY);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setPreferredSize(new Dimension(220, 35)); 
        loginBtn.addActionListener(e -> handleLogin());
        rightPanel.add(loginBtn, gbc);

        gbc.gridy = 7;
        JButton changePassBtn = new JButton("Change Password");
        changePassBtn.setFont(edu.univ.erp.ui.Theme.SMALL_ITALIC);
        changePassBtn.setBorderPainted(false);
        changePassBtn.setContentAreaFilled(false);
        changePassBtn.setForeground(edu.univ.erp.ui.Theme.PRIMARY);
        changePassBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        changePassBtn.addActionListener(e -> openChangePasswordDialog());
        rightPanel.add(changePassBtn, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(30, 0, 0, 0); 
        gbc.fill = GridBagConstraints.HORIZONTAL; 

        String baseNews = "  *** [NEWS] R&D Showcase this Friday  *** [ALERT] End-Sem Exams start Dec 10th  *** [WIN] IIITD wins Smart India Hackathon!  *** ";
        String infiniteNews = baseNews + baseNews + baseNews; 
        NewsTicker ticker = new NewsTicker(infiniteNews);
        rightPanel.add(ticker, gbc);

        add(imageLabel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);
    }

    private void handleLogin() {
        String username = userField.getText();
        String password = new String(passField.getPassword());

        String result = authService.login(username, password);

        if (result.equals("INVALID")) {
            JOptionPane.showMessageDialog(this, "Invalid Username or Password", "Login Error", JOptionPane.ERROR_MESSAGE);
        } 
        else if (result.equals("LOCKED")) {
            JOptionPane.showMessageDialog(this, "⚠️ Account Locked!\nToo many failed attempts.\nTry again in 5 minutes.", "Security Alert", JOptionPane.WARNING_MESSAGE);
        } 
        else if (result.startsWith("SUCCESS")) {
            String[] parts = result.split(":");
            int userId = Integer.parseInt(parts[1]);
            String role = parts[2];
            
            User user = new User(userId, username, role);

            if (role.equalsIgnoreCase("ADMIN")) {
                new edu.univ.erp.ui.admin.AdminDashboard(user).setVisible(true);
                this.dispose();
            } else if (role.equalsIgnoreCase("STUDENT")) {
                new edu.univ.erp.ui.student.StudentDashboard(user).setVisible(true);
                this.dispose();
            } else if (role.equalsIgnoreCase("INSTRUCTOR")) {
                new edu.univ.erp.ui.instructor.InstructorDashboard(user).setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Role not recognized: " + role, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openChangePasswordDialog() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        JTextField userTxt = new JTextField();
        JPasswordField oldTxt = new JPasswordField();
        JPasswordField newTxt = new JPasswordField();
        JPasswordField confirmTxt = new JPasswordField();

        panel.add(new JLabel("Username:")); panel.add(userTxt);
        panel.add(new JLabel("Old Password:")); panel.add(oldTxt);
        panel.add(new JLabel("New Password:")); panel.add(newTxt);
        panel.add(new JLabel("Confirm Password:")); panel.add(confirmTxt);

        int result = JOptionPane.showConfirmDialog(this, panel, "Change Password", JOptionPane.OK_CANCEL_OPTION);
        
        if (result == JOptionPane.OK_OPTION) {
            String username = userTxt.getText();
            String oldPass = new String(oldTxt.getPassword());
            String newPass = new String(newTxt.getPassword());
            String confirmPass = new String(confirmTxt.getPassword());

            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "❌ New passwords do not match!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "❌ Password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = authService.changePassword(username, oldPass, newPass);
            if (success) JOptionPane.showMessageDialog(this, "✅ Password Changed Successfully!");
            else JOptionPane.showMessageDialog(this, "❌ Failed. Check username or old password.");
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(new FlatLightLaf()); } catch (Exception ex) {}
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    class NewsTicker extends JPanel {
        private String text;
        private int x;
        private int width;

        public NewsTicker(String text) {
            this.text = text;
            this.x = 10; 
            setOpaque(false); 
            setPreferredSize(new Dimension(600, 30)); 
            
            new Timer(20, e -> {
                if (width > 0) {
                    x -= 1; 
                    if (x < -width / 3) { 
                        x = 0; 
                    }
                    repaint();
                }
            }).start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setFont(edu.univ.erp.ui.Theme.STANDARD_FONT); 
            
            g2d.setColor(new Color(180, 40, 40)); 
            
            FontMetrics fm = g2d.getFontMetrics();
            width = fm.stringWidth(text);
            
            g2d.drawString(text, x, 20);
        }
    }
}