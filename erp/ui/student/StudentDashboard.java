package edu.univ.erp.ui.student;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.model.User;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.ui.LoginFrame;

public class StudentDashboard extends JFrame {

    private User user;
    private StudentService studentService;
    
    private JTable catalogTable;
    private DefaultTableModel catalogModel;
    private JTable myRegTable;
    private DefaultTableModel myRegModel;
    private JTable gradeTable; 
    private DefaultTableModel gradeModel; 

    public StudentDashboard(User user) {
        this.user = user;
        this.studentService = new StudentService();

        setTitle("Student Dashboard - " + user.getUsername());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(edu.univ.erp.ui.Theme.PRIMARY);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("  Student Portal");
        titleLabel.setFont(edu.univ.erp.ui.Theme.HEADER_FONT); 
        titleLabel.setForeground(Color.WHITE);
        
        ImageIcon logoIcon = edu.univ.erp.ui.Theme.loadIcon("logo.png.jpg", 40, 40); 
        if (logoIcon != null) titleLabel.setIcon(logoIcon);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(edu.univ.erp.ui.Theme.PRIMARY);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
        
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(logoutBtn, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Course Catalog", createCatalogPanel());
        tabs.addTab("My Timetable", createMyRegistrationsPanel());
        tabs.addTab("Grades & Transcript", createGradesPanel());
        
        tabs.addChangeListener(e -> {
            loadMyRegistrations();
            loadGrades();
        });
        
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createCatalogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Code", "Title", "Credits", "Instructor Dept", "Day/Time", "Room", "Capacity"};
        
        catalogModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        catalogTable = new JTable(catalogModel);
        catalogTable.removeColumn(catalogTable.getColumnModel().getColumn(0)); 
        
        loadCatalogData();
        
        JButton regBtn = new JButton("Register for Selected Course");
        regBtn.setBackground(new Color(60, 179, 113)); 
        regBtn.setForeground(Color.WHITE);
        regBtn.addActionListener(e -> handleRegistration());

        panel.add(new JScrollPane(catalogTable), BorderLayout.CENTER);
        panel.add(regBtn, BorderLayout.SOUTH);
        return panel;
    }
    private JPanel createMyRegistrationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"ID", "Code", "Title", "Day/Time", "Room", "Instructor"};
        myRegModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        myRegTable = new JTable(myRegModel);
        myRegTable.removeColumn(myRegTable.getColumnModel().getColumn(0)); 

        JButton dropBtn = new JButton("Drop Selected Course");
        dropBtn.setBackground(new Color(220, 53, 69)); 
        dropBtn.setForeground(Color.WHITE);
        dropBtn.addActionListener(e -> handleDrop());

        panel.add(new JScrollPane(myRegTable), BorderLayout.CENTER);
        panel.add(dropBtn, BorderLayout.SOUTH);
        return panel;
    }
    private JPanel createGradesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Course Code", "Title", "Assessment", "Score"};
        gradeModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        gradeTable = new JTable(gradeModel);
        
        JButton exportBtn = new JButton("Download Transcript (CSV)");
        exportBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        exportBtn.addActionListener(e -> handleExport());

        panel.add(new JScrollPane(gradeTable), BorderLayout.CENTER);
        panel.add(exportBtn, BorderLayout.SOUTH);
        return panel;
    }

    private void loadCatalogData() {
        catalogModel.setRowCount(0);
        List<String[]> rows = studentService.getAvailableSections();
        for (String[] row : rows) catalogModel.addRow(row);
    }

    private void loadMyRegistrations() {
        myRegModel.setRowCount(0);
        List<String[]> rows = studentService.getMyRegistrations(user.getUserId());
        for (String[] row : rows) myRegModel.addRow(row);
    }

    private void loadGrades() {
        gradeModel.setRowCount(0); 
        List<String[]> rows = studentService.getGrades(user.getUserId());
        
        String previousCourse = "";
        double courseTotalPercent = 0.0;
        double totalWeightSeen = 0.0;
        boolean isSchemeBroken = false;
        
        for (String[] row : rows) {
            String currentCourse = row[0];
            String title = row[1];
            String component = row[2];
            double score = Double.parseDouble(row[3]);
            int max = Integer.parseInt(row[4]);
            int weight = Integer.parseInt(row[5]);

            if (!previousCourse.isEmpty() && !currentCourse.equals(previousCourse)) {
                printFinalGradeRow(courseTotalPercent, isSchemeBroken, totalWeightSeen);
                
                courseTotalPercent = 0.0;
                totalWeightSeen = 0.0;
                isSchemeBroken = false;
            }
            String scoreDisplay = score + (max > 0 ? " / " + max : "");
            gradeModel.addRow(new Object[]{currentCourse, title, component, scoreDisplay});
            if (weight > 0) {
                if (max > 0) {
                    double contribution = (score / max) * weight;
                    courseTotalPercent += contribution;
                    totalWeightSeen += weight; 
                } else {
                    isSchemeBroken = true;
                }
            } 
            
            previousCourse = currentCourse;
        }
        if (!previousCourse.isEmpty()) {
            printFinalGradeRow(courseTotalPercent, isSchemeBroken, totalWeightSeen);
        }
    }

    private void printFinalGradeRow(double totalPercent, boolean isSchemeBroken, double totalWeightSeen) {
        String gradeLabel;
        
        if (isSchemeBroken) {
            gradeLabel = "Error (Invalid Max Marks)";
        } 
        else if (totalWeightSeen < 99.0) {
            gradeLabel = "Pending (Incomplete Grades)";
        } 
        else {
            int gradePoint;
            if (totalPercent >= 90) gradePoint = 10;
            else if (totalPercent >= 80) gradePoint = 9;
            else if (totalPercent >= 70) gradePoint = 8;
            else if (totalPercent >= 60) gradePoint = 7;
            else if (totalPercent >= 50) gradePoint = 6;
            else if (totalPercent >= 40) gradePoint = 5;
            else gradePoint = 0;
            
            gradeLabel = "Grade: " + gradePoint + " / 10";
        }

        // Add the row to the table
        gradeModel.addRow(new Object[]{
            "<html><b>TOTAL</b></html>", 
            "", 
            "<html><b>" + String.format("%.1f", totalPercent) + "%</b></html>", 
            "<html><font color='blue'><b>" + gradeLabel + "</b></font></html>"
        });

        // Add the divider line
        gradeModel.addRow(new Object[]{
            "<html><b>________________</b></html>", "<html><b>________________</b></html>", 
            "<html><b>________________</b></html>", "<html><b>________________</b></html>"
        });
    }
    private void handleRegistration() {
        int selectedRow = catalogTable.getSelectedRow();
        if (selectedRow == -1) { JOptionPane.showMessageDialog(this, "Select a course."); return; }
        String sectionId = (String) catalogModel.getValueAt(catalogTable.convertRowIndexToModel(selectedRow), 0);
        
        String result = studentService.register(user.getUserId(), Integer.parseInt(sectionId));
        if (result.startsWith("Success")) {
            JOptionPane.showMessageDialog(this, "✅ Registered!");
            loadMyRegistrations();
        } else JOptionPane.showMessageDialog(this, "❌ " + result);
    }

    private void handleDrop() {
        int selectedRow = myRegTable.getSelectedRow();
        if (selectedRow == -1) { JOptionPane.showMessageDialog(this, "Select a course."); return; }
        String sectionId = (String) myRegModel.getValueAt(myRegTable.convertRowIndexToModel(selectedRow), 0);
        
        if (JOptionPane.showConfirmDialog(this, "Drop this course?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String result = studentService.dropCourse(user.getUserId(), Integer.parseInt(sectionId));
            if (result.startsWith("Success")) {
                JOptionPane.showMessageDialog(this, "Dropped.");
                loadMyRegistrations();
            } else JOptionPane.showMessageDialog(this, "❌ " + result);
        }
    }

    private void handleExport() {
        if (gradeTable.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No grades to export yet.");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("Transcript_" + user.getUsername() + ".csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                writer.println("Course Code,Title,Assessment,Score"); 

                for (int i = 0; i < gradeModel.getRowCount(); i++) {
                    StringBuilder rowStr = new StringBuilder();
                    boolean isSeparator = false;

                    for (int j = 0; j < gradeModel.getColumnCount(); j++) {
                        Object rawValue = gradeModel.getValueAt(i, j);
                        String value = (rawValue == null) ? "" : rawValue.toString();

                        if (value.contains("_____")) {
                            isSeparator = true;
                            break;
                        }

                        value = value.replaceAll("\\<.*?\\>", "");
                        rowStr.append(value);
                        if (j < gradeModel.getColumnCount() - 1) rowStr.append(",");
                    }
                    if (!isSeparator) {
                        writer.println(rowStr.toString());
                    }
                }
                JOptionPane.showMessageDialog(this, "✅ Transcript saved successfully!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage());
            }
        }
    }
}