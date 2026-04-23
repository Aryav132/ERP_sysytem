package edu.univ.erp.ui.instructor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import edu.univ.erp.service.InstructorService;

public class GradingConfigDialog extends JDialog {

    private int sectionId;
    private InstructorService service;
    
    private JTextField wMid, wEnd, wQuiz, wAss;
    private JTextField mMid, mEnd, mQuiz, mAss;

    public GradingConfigDialog(Frame parent, int sectionId) {
        super(parent, "Configure Grading Scheme", true);
        this.sectionId = sectionId;
        this.service = new InstructorService();
        
        setSize(500, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JLabel header = new JLabel("Set Weights (Must sum to 100%) and Max Marks");
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setHorizontalAlignment(SwingConstants.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 3, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        formPanel.add(new JLabel("Component", SwingConstants.CENTER));
        formPanel.add(new JLabel("Weight (%)", SwingConstants.CENTER));
        formPanel.add(new JLabel("Max Marks", SwingConstants.CENTER));

        wMid = new JTextField("30"); mMid = new JTextField("50");
        addRows(formPanel, "Midsem", wMid, mMid);

        wEnd = new JTextField("40"); mEnd = new JTextField("100");
        addRows(formPanel, "Endsem", wEnd, mEnd);

        wQuiz = new JTextField("15"); mQuiz = new JTextField("20");
        addRows(formPanel, "Quizzes", wQuiz, mQuiz);

        wAss = new JTextField("15"); mAss = new JTextField("20");
        addRows(formPanel, "Assignments", wAss, mAss);

        add(formPanel, BorderLayout.CENTER);

        JButton saveBtn = new JButton("Save Configuration");
        saveBtn.setBackground(new Color(60, 179, 113));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> save());
        
        add(saveBtn, BorderLayout.SOUTH);
    }

    private void addRows(JPanel p, String label, JTextField w, JTextField m) {
        p.add(new JLabel(label));
        p.add(w);
        p.add(m);
    }

    private void save() {
        try {
            int[] weights = {
                Integer.parseInt(wMid.getText()),
                Integer.parseInt(wEnd.getText()),
                Integer.parseInt(wQuiz.getText()),
                Integer.parseInt(wAss.getText())
            };

            int[] maxMarks = {
                Integer.parseInt(mMid.getText()),
                Integer.parseInt(mEnd.getText()),
                Integer.parseInt(mQuiz.getText()),
                Integer.parseInt(mAss.getText())
            };

            String result = service.saveGradingScheme(sectionId, weights, maxMarks);
            
            if (result.equals("Success")) {
                JOptionPane.showMessageDialog(this, "✅ Scheme Saved Successfully!");
                dispose();
            } else {
                // This will now show the "MAINTENANCE MODE IS ON" message returned by the service
                JOptionPane.showMessageDialog(this, "❌ " + result);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter valid whole numbers only.");
        }
    }
}
