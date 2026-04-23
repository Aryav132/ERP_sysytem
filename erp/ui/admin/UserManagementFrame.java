package edu.univ.erp.ui.admin;

import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import edu.univ.erp.service.AdminService;

public class UserManagementFrame extends JFrame {

    private AdminService adminService;

    public UserManagementFrame() {
        adminService = new AdminService();
        setTitle("Manage Users");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Add Student", createStudentPanel());
        tabs.addTab("Add Instructor", createInstructorPanel());
        tabs.addTab("Add Admin", createAdminPanel()); 

        add(tabs);
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JButton saveBtn = new JButton("Save Admin");

        panel.add(new JLabel("Username:")); panel.add(userField);
        panel.add(new JLabel("Password:")); panel.add(passField);
        panel.add(new JLabel("")); panel.add(saveBtn);

        saveBtn.addActionListener(e -> {
            boolean success = adminService.addAdmin(userField.getText(), new String(passField.getPassword()));
            if (success) {
                JOptionPane.showMessageDialog(this, "Admin Added Successfully!");
                userField.setText(""); passField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error: Username might exist.");
            }
        });
        return panel;
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField rollField = new JTextField();
        JTextField progField = new JTextField();
        JTextField yearField = new JTextField();
        JButton saveBtn = new JButton("Save Student");

        panel.add(new JLabel("Username:")); panel.add(userField);
        panel.add(new JLabel("Password:")); panel.add(passField);
        panel.add(new JLabel("Roll No:")); panel.add(rollField);
        panel.add(new JLabel("Program:")); panel.add(progField);
        panel.add(new JLabel("Year:")); panel.add(yearField);
        panel.add(new JLabel("")); panel.add(saveBtn);

        saveBtn.addActionListener(e -> {
            boolean success = adminService.addStudent(
                userField.getText(),
                new String(passField.getPassword()),
                rollField.getText(),
                progField.getText(),
                Integer.parseInt(yearField.getText())
            );
            if (success) {
                JOptionPane.showMessageDialog(this, "Student Added Successfully!");
                userField.setText(""); rollField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error adding student. Username or RollNo might be duplicate.");
            }
        });

        return panel;
    }

    private JPanel createInstructorPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();
        JTextField deptField = new JTextField();
        JTextField desigField = new JTextField();
        JButton saveBtn = new JButton("Save Instructor");

        panel.add(new JLabel("Username:")); panel.add(userField);
        panel.add(new JLabel("Password:")); panel.add(passField);
        panel.add(new JLabel("Department:")); panel.add(deptField);
        panel.add(new JLabel("Designation:")); panel.add(desigField);
        panel.add(new JLabel("")); panel.add(saveBtn);

        saveBtn.addActionListener(e -> {
            boolean success = adminService.addInstructor(
                userField.getText(),
                new String(passField.getPassword()),
                deptField.getText(),
                desigField.getText()
            );
            if (success) {
                JOptionPane.showMessageDialog(this, "Instructor Added Successfully!");
                userField.setText(""); deptField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Error adding instructor.");
            }
        });

        return panel;
    }
}
