package edu.univ.erp.ui.admin;

import java.awt.GridLayout;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import edu.univ.erp.service.AdminService;

public class CourseManagementFrame extends JFrame {

    private AdminService adminService;
    private JTabbedPane tabs;
    
    private JTextField sectionCodeField;
    private JComboBox<String> instructorBox;

    public CourseManagementFrame() {
        adminService = new AdminService();

        setTitle("Manage Courses & Sections");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        tabs = new JTabbedPane();
        tabs.addTab("Create Course", createCoursePanel());
        tabs.addTab("Schedule Section", createSectionPanel());

        add(tabs);
    }

    private JPanel createCoursePanel() {
        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextField codeField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField creditsField = new JTextField();
        JTextField descField = new JTextField();
        JButton saveBtn = new JButton("Save Course & Next");

        panel.add(new JLabel("Course Code (e.g. CS101):")); panel.add(codeField);
        panel.add(new JLabel("Course Title:")); panel.add(titleField);
        panel.add(new JLabel("Credits:")); panel.add(creditsField);
        panel.add(new JLabel("Description:")); panel.add(descField);
        panel.add(new JLabel("")); panel.add(saveBtn);

        saveBtn.addActionListener(e -> {
            try {
                boolean success = adminService.addCourse(
                    codeField.getText(),
                    titleField.getText(),
                    Integer.parseInt(creditsField.getText()),
                    descField.getText()
                );
                if (success) {
                    JOptionPane.showMessageDialog(this, "Course Created!");
                    
                    sectionCodeField.setText(codeField.getText());
                    tabs.setSelectedIndex(1); 
                    
                    codeField.setText(""); titleField.setText(""); creditsField.setText(""); descField.setText("");
                } else {
                    JOptionPane.showMessageDialog(this, "Error: Course code might already exist.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Credits must be a number.");
            }
        });
        return panel;
    }

    private JPanel createSectionPanel() {
        JPanel panel = new JPanel(new GridLayout(8, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        sectionCodeField = new JTextField();
        JTextField timeField = new JTextField();
        JTextField roomField = new JTextField();
        JTextField capField = new JTextField();
        JTextField termField = new JTextField("Fall 2025");
        JTextField deadlineField = new JTextField("2025-09-30"); 
        
        instructorBox = new JComboBox<>();
        loadInstructors();

        JButton saveBtn = new JButton("Add Section");

        panel.add(new JLabel("Course Code:")); panel.add(sectionCodeField);
        panel.add(new JLabel("Instructor:")); panel.add(instructorBox);
        panel.add(new JLabel("Day & Time:")); panel.add(timeField);
        panel.add(new JLabel("Room:")); panel.add(roomField);
        panel.add(new JLabel("Capacity:")); panel.add(capField);
        panel.add(new JLabel("Term:")); panel.add(termField);
        panel.add(new JLabel("Drop Deadline (YYYY-MM-DD):")); panel.add(deadlineField);
        panel.add(new JLabel("")); panel.add(saveBtn);

        saveBtn.addActionListener(e -> {
            try {
                String selected = (String) instructorBox.getSelectedItem();
                if (selected == null) return;
                int instId = Integer.parseInt(selected.replaceAll("[^0-9]", ""));


                String dateStr = deadlineField.getText();
                if (!dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    JOptionPane.showMessageDialog(this, "Date must be YYYY-MM-DD");
                    return;
                }

                int capacity = Integer.parseInt(capField.getText());
                if (capacity <= 0) {
                    JOptionPane.showMessageDialog(this, "❌ Capacity must be a positive number!");
                    return;
                }

                boolean success = adminService.addSection(
                    sectionCodeField.getText(),
                    instId,
                    timeField.getText(),
                    roomField.getText(),
                    capacity,
                    termField.getText(),
                    dateStr
                );
                
                if (success) {
                    JOptionPane.showMessageDialog(this, "Section Scheduled!");
                } else {
                    JOptionPane.showMessageDialog(this, "Error: Check Course Code.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input (Capacity must be a number).");
            }
        });
        return panel;
    }

    private void loadInstructors() {
        Map<Integer, String> instructors = adminService.getAllInstructors();
        for (Map.Entry<Integer, String> entry : instructors.entrySet()) {
            instructorBox.addItem(entry.getValue() + " (" + entry.getKey() + ")");
        }
    }
}