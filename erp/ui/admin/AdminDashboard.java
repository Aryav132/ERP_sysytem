package edu.univ.erp.ui.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import edu.univ.erp.model.User;
import edu.univ.erp.ui.LoginFrame;

public class AdminDashboard extends JFrame {

    private User user;

    public AdminDashboard(User user) {
        this.user = user;
        setTitle("Admin Dashboard - University ERP");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(edu.univ.erp.ui.Theme.PRIMARY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel welcomeLabel = new JLabel("  Admin Dashboard");
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(edu.univ.erp.ui.Theme.HEADER_FONT);
        
        ImageIcon logoIcon = edu.univ.erp.ui.Theme.loadIcon("logo.png.jpg", 40, 40);
        if (logoIcon != null) welcomeLabel.setIcon(logoIcon);
        
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(edu.univ.erp.ui.Theme.PRIMARY);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(0, 2, 20, 20)); 
        menuPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JButton manageUsersBtn = createMenuButton("Manage Users", "Add Students & Instructors");
        manageUsersBtn.addActionListener(e -> new UserManagementFrame().setVisible(true));
        menuPanel.add(manageUsersBtn);

        JButton manageCoursesBtn = createMenuButton("Manage Courses", "Create Courses & Sections");
        manageCoursesBtn.addActionListener(e -> new CourseManagementFrame().setVisible(true));
        menuPanel.add(manageCoursesBtn);

        JButton maintBtn = createMenuButton("Maintenance Mode", "Toggle System Lock");
        maintBtn.addActionListener(e -> toggleMaintenance(maintBtn));
        menuPanel.add(maintBtn);

        JButton reportBtn = createMenuButton("Reports", "View System Stats");
        reportBtn.addActionListener(e -> showReports());
        menuPanel.add(reportBtn);

        JButton backupBtn = createMenuButton("Backup / Restore", "Save or Load Data");
        backupBtn.addActionListener(e -> handleBackupRestore());
        menuPanel.add(backupBtn);

        add(menuPanel, BorderLayout.CENTER);
    }
    private JButton createMenuButton(String title, String subtitle) {
        JButton btn = new JButton("<html><center><h2>" + title + "</h2>" + subtitle + "</center></html>");
        btn.setFocusPainted(false);
        btn.setBackground(new Color(240, 240, 245));
        return btn;
    }

    private void toggleMaintenance(JButton btn) {
        edu.univ.erp.service.AdminService service = new edu.univ.erp.service.AdminService();
        
        boolean currentStatus = service.isMaintenanceMode();
        boolean newStatus = !currentStatus; 
        
        service.setMaintenanceMode(newStatus);
        
        if (newStatus) {
            JOptionPane.showMessageDialog(this, "⚠️ MAINTENANCE MODE ENABLED\nStudents/Instructors cannot change data.");
            btn.setBackground(new Color(255, 200, 200)); 
        } else {
            JOptionPane.showMessageDialog(this, "✅ System is Live.");
            btn.setBackground(new Color(240, 240, 245)); 
        }
    }

    private void showReports() {
        edu.univ.erp.service.AdminService service = new edu.univ.erp.service.AdminService();
        String stats = service.getSystemStats();
        JOptionPane.showMessageDialog(this, stats, "System Reports", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleBackupRestore() {
        String[] options = {"Backup Data", "Restore Data", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, 
            "Select an action:\nBackup: Saves current data to file.\nRestore: Overwrites DB with saved file.",
            "Database Tools",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);

        edu.univ.erp.service.AdminService service = new edu.univ.erp.service.AdminService();

        if (choice == 0) { // Backup
            boolean success = service.backupDatabase();
            if (success) JOptionPane.showMessageDialog(this, "✅ Database Backup Created (erp_backup.sql)!");
            else JOptionPane.showMessageDialog(this, "❌ Backup Failed. Check console for errors.");
        } 
        else if (choice == 1) { // Restore
            int confirm = JOptionPane.showConfirmDialog(this, "⚠️ This will OVERWRITE current data. Continue?");
            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = service.restoreDatabase();
                if (success) JOptionPane.showMessageDialog(this, "✅ Database Restored Successfully!");
                else JOptionPane.showMessageDialog(this, "❌ Restore Failed. Is the backup file missing?");
            }
        }
    }
}