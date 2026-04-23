package edu.univ.erp.ui.instructor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.model.User;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.ui.LoginFrame;

public class InstructorDashboard extends JFrame {

    private User user;
    private InstructorService instructorService;
    
    private JComboBox<SectionItem> sectionDropdown;
    private JTable studentTable;
    private DefaultTableModel tableModel;

    private static class SectionItem {
        int id;
        String name;
        public SectionItem(int id, String name) { this.id = id; this.name = name; }
        @Override public String toString() { return name; }
    }

    public InstructorDashboard(User user) {
        this.user = user;
        this.instructorService = new InstructorService();

        setTitle("Instructor Dashboard - " + user.getUsername());
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(edu.univ.erp.ui.Theme.PRIMARY);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel titleLabel = new JLabel("  Instructor Dashboard");
        titleLabel.setFont(edu.univ.erp.ui.Theme.HEADER_FONT);
        titleLabel.setForeground(Color.WHITE);

        ImageIcon logoIcon = edu.univ.erp.ui.Theme.loadIcon("logo.png.jpg", 40, 40);
        if (logoIcon != null) titleLabel.setIcon(logoIcon);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.WHITE);
        logoutBtn.setForeground(edu.univ.erp.ui.Theme.PRIMARY);
        logoutBtn.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });

        JPanel mainHeader = new JPanel(new BorderLayout());
        mainHeader.add(topPanel, BorderLayout.NORTH);
        
        JPanel dropdownPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dropdownPanel.setBackground(new Color(240, 240, 240));
        dropdownPanel.add(new JLabel("Select Section:"));
        sectionDropdown = new JComboBox<>();
        loadSections();
        sectionDropdown.addActionListener(e -> loadStudents());
        dropdownPanel.add(sectionDropdown);
        
        mainHeader.add(dropdownPanel, BorderLayout.SOUTH);
        
        topPanel.add(titleLabel, BorderLayout.WEST);
        topPanel.add(logoutBtn, BorderLayout.EAST);
        
        add(mainHeader, BorderLayout.NORTH);

        String[] columns = {"Enrollment ID", "Roll No", "Name", "Program"};
        tableModel = new DefaultTableModel(columns, 0) {
             public boolean isCellEditable(int row, int col) { return false; }
        };
        studentTable = new JTable(tableModel);
        add(new JScrollPane(studentTable), BorderLayout.CENTER);

        loadStudents();

        JPanel bottomPanel = new JPanel(new FlowLayout());
        
        JButton configBtn = new JButton("Configure Scheme");
        configBtn.addActionListener(e -> openConfig());
        bottomPanel.add(configBtn);

        JButton statsBtn = new JButton("View Stats");
        statsBtn.addActionListener(e -> showStats());
        bottomPanel.add(statsBtn);

        JButton csvBtn = new JButton("Export CSV");
        csvBtn.addActionListener(e -> exportCSV());
        bottomPanel.add(csvBtn);

        JButton gradeBtn = new JButton("Enter Grade");
        gradeBtn.setBackground(new Color(100, 149, 237));
        gradeBtn.setForeground(Color.WHITE);
        gradeBtn.addActionListener(e -> handleGrading());
        bottomPanel.add(gradeBtn);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadSections() {
        Map<Integer, String> sections = instructorService.getMySectionsMap(user.getUserId());
        for (Map.Entry<Integer, String> entry : sections.entrySet()) {
            sectionDropdown.addItem(new SectionItem(entry.getKey(), entry.getValue()));
        }
    }

    private void loadStudents() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);
        
        SectionItem selected = (SectionItem) sectionDropdown.getSelectedItem();
        if (selected == null) return;

        List<String[]> students = instructorService.getStudentsInSection(selected.id);
        for (String[] row : students) tableModel.addRow(row);
    }

    private void openConfig() {
        SectionItem selected = (SectionItem) sectionDropdown.getSelectedItem();
        if (selected != null) {
            new GradingConfigDialog(this, selected.id).setVisible(true);
        }
    }

    private void showStats() {
        SectionItem selected = (SectionItem) sectionDropdown.getSelectedItem();
        if (selected == null) return;

        String stats = instructorService.getClassStats(selected.id);
        JTextArea area = new JTextArea(stats);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Class Statistics", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportCSV() {
        SectionItem selected = (SectionItem) sectionDropdown.getSelectedItem();
        if (selected == null) return;

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("Gradebook_" + selected.name + ".csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            List<String> csvLines = instructorService.getGradebookForCSV(selected.id);
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileChooser.getSelectedFile()))) {
                for (String line : csvLines) writer.println(line);
                JOptionPane.showMessageDialog(this, "✅ Export Successful!");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file.");
            }
        }
    }

    private void handleGrading() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student first.");
            return;
        }

        String enrollIdStr = (String) tableModel.getValueAt(row, 0);
        int enrollId = Integer.parseInt(enrollIdStr);
        String studentName = (String) tableModel.getValueAt(row, 2);
        
        SectionItem selected = (SectionItem) sectionDropdown.getSelectedItem();
        Map<String, Integer> scheme = instructorService.getSectionScheme(selected.id);
        if (scheme.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ No grading scheme found!\nPlease Configure Scheme first.");
            return;
        }

        JDialog gradeDialog = new JDialog(this, "Grading: " + studentName, true);
        gradeDialog.setSize(400, 300);
        gradeDialog.setLocationRelativeTo(this);
        gradeDialog.setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 0, 20));
        
        JComboBox<String> componentBox = new JComboBox<>();
        for (String comp : scheme.keySet()) componentBox.addItem(comp);
        
        JLabel maxMarksLabel = new JLabel("Max Marks: " + scheme.get((String) componentBox.getSelectedItem()));
        JTextField scoreField = new JTextField();

        componentBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                int max = scheme.get((String) e.getItem());
                maxMarksLabel.setText("Max Marks: " + max);
            }
        });

        formPanel.add(new JLabel("Select Assessment:"));
        formPanel.add(componentBox);
        formPanel.add(maxMarksLabel);
        formPanel.add(new JLabel("Enter Score:"));
        formPanel.add(scoreField);

        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton saveBtn = new JButton("Save Grade");
        JButton closeBtn = new JButton("Close");
        saveBtn.setBackground(new Color(60, 179, 113));
        saveBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> {
            try {
                String component = (String) componentBox.getSelectedItem();
                double score = Double.parseDouble(scoreField.getText());
                int max = scheme.get(component);

                if (score < 0 || score > max) {
                    JOptionPane.showMessageDialog(gradeDialog, "❌ Invalid Score! Must be 0-" + max);
                    return;
                }

                String result = instructorService.addGrade(enrollId, component, score);
                if (result.equals("Success")) {
                    JOptionPane.showMessageDialog(gradeDialog, "✅ Saved!");
                    scoreField.setText("");
                } else if (result.equals("MAINTENANCE")) {
                    JOptionPane.showMessageDialog(gradeDialog, "⚠️ Maintenance Mode is ON.", "Blocked", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(gradeDialog, "❌ Error saving.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(gradeDialog, "Invalid number.");
            }
        });

        closeBtn.addActionListener(e -> gradeDialog.dispose());
        btnPanel.add(saveBtn);
        btnPanel.add(closeBtn);

        gradeDialog.add(formPanel, BorderLayout.CENTER);
        gradeDialog.add(btnPanel, BorderLayout.SOUTH);
        gradeDialog.setVisible(true);
    }
}