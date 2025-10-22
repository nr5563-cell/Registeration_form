package studentregistration;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Properties;
import java.io.FileInputStream;

/**
 * Enhanced Student Registration (Swing) with JDBC
 * - Form validation
 * - Add / Edit / Delete students
 * - Uses MySQL (db.properties) - includes SQL script
 */
public class StudentRegistrationForm extends JFrame {
    private JTextField regField = new JTextField(12);
    private JTextField nameField = new JTextField(20);
    private JTextField deptField = new JTextField(15);
    private JTextField emailField = new JTextField(20);
    private DefaultListModel<String> listModel = new DefaultListModel<>();
    private JList<String> studentList = new JList<>(listModel);
    private Connection conn;

    public StudentRegistrationForm() {
        setTitle("Student Registration (Enhanced)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800,450);
        setLocationRelativeTo(null);
        try { conn = studentregistration.DbUtil.getConnection(); } catch (Exception ex) { JOptionPane.showMessageDialog(this, "DB Error: "+ex.getMessage()); }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);

        c.gridx=0; c.gridy=0; form.add(new JLabel("Register No:"), c);
        c.gridx=1; form.add(regField, c);
        c.gridx=0; c.gridy=1; form.add(new JLabel("Name:"), c);
        c.gridx=1; form.add(nameField, c);
        c.gridx=0; c.gridy=2; form.add(new JLabel("Department:"), c);
        c.gridx=1; form.add(deptField, c);
        c.gridx=0; c.gridy=3; form.add(new JLabel("Email:"), c);
        c.gridx=1; form.add(emailField, c);

        JButton addBtn = new JButton("Add / Update");
        addBtn.addActionListener(e -> saveOrUpdate());
        JButton delBtn = new JButton("Delete");
        delBtn.addActionListener(e -> deleteStudent());
        JButton loadBtn = new JButton("Load All");
        loadBtn.addActionListener(e -> loadAll());

        JPanel btns = new JPanel();
        btns.add(addBtn); btns.add(delBtn); btns.add(loadBtn);
        c.gridx=0; c.gridy=4; c.gridwidth=2; form.add(btns, c);

        add(form, BorderLayout.WEST);
        add(new JScrollPane(studentList), BorderLayout.CENTER);
        loadAll();
    }

    private void saveOrUpdate() {
        String reg = regField.getText().trim();
        String name = nameField.getText().trim();
        String dept = deptField.getText().trim();
        String email = emailField.getText().trim();
        if (reg.isEmpty() || name.isEmpty()) { JOptionPane.showMessageDialog(this, "Reg No and Name required."); return; }
        try {
            String sql = "INSERT INTO students(reg_no,name,department,email) VALUES(?,?,?,?) ON DUPLICATE KEY UPDATE name=VALUES(name), department=VALUES(department), email=VALUES(email)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, reg); ps.setString(2, name); ps.setString(3, dept); ps.setString(4, email);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Saved.");
                loadAll();
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void deleteStudent() {
        String reg = regField.getText().trim();
        if (reg.isEmpty()) { JOptionPane.showMessageDialog(this, "Provide reg no to delete."); return; }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE reg_no=?")) {
            ps.setString(1, reg);
            int c = ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Deleted: "+c);
            loadAll();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: "+ex.getMessage()); }
    }

    private void loadAll() {
        listModel.clear();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT reg_no,name,department,email FROM students ORDER BY name")) {
            while (rs.next()) {
                String line = String.join(" | ", rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4));
                listModel.addElement(line);
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Load error: "+ex.getMessage()); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentRegistrationForm app = new StudentRegistrationForm();
            app.setVisible(true);
        });
    }
}