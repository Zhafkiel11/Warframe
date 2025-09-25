package scr;

import java.awt.*;
import java.io.*;
import javax.swing.*;

import javax.swing.filechooser.FileNameExtensionFilter;
public class StudentProfile extends JFrame {
    private JTextField txtID, txtFirst, txtMiddle, txtLast, txtAge, txtBirthday, txtContact;
    private JTextField txtParent, txtParentContact, txtReligion, txtLastSchool;
    private JComboBox<String> cmbCourse, cmbStatus, cmbSex;
    private JLabel logoLabel;

    private static final String DB_FILE = System.getProperty("user.home") + File.separator + "student_db.txt";
    private String selectedImagePath = ""; // Initialize to empty string
    private Runnable onAddCallback;

    public StudentProfile(Runnable onAddCallback) {
        setTitle("Student Information - Add New Student");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 900); // Bigger window
        this.onAddCallback = onAddCallback;
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        Color lightblue = new Color(255,229, 180 );
        getContentPane().setBackground(lightblue);
        // --- Title Panel ---
        JPanel topPanel = new JPanel();
        topPanel.setBackground(lightblue);
        topPanel.setBorder(null);  
        JLabel titleLabel = new JLabel("Add New Student", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(Color.BLACK);
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);       
         setBackground(lightblue);
         
        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(lightblue);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;


        // Add logo
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        logoLabel = new JLabel();
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        createAddPhotoBtn();
        formPanel.add(logoLabel, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        String[] labels = {
            "Student ID", "First Name", "Middle Name", "Last Name", "Age", "Birthday",
            "Sex", "Contact Number", "Course", "Enrollment Status",
            "Name of Parent", "Contact No. of Parent", "Religion", "Last School Year"
        };

        Component[] fields = {
            txtID = new JTextField(18), txtFirst = new JTextField(18), txtMiddle = new JTextField(18), txtLast = new JTextField(18),
            txtAge = new JTextField(18), txtBirthday = new JTextField(18), cmbSex = new JComboBox<>(new String[]{"MALE", "FEMALE", "OTHER"}),
            txtContact = new JTextField(18), cmbCourse = new JComboBox<>(new String[]{"COMPUTER ENGINEERING", "COMPUTER SCIENCE", "ENTREPRENEUR"}),
            cmbStatus = new JComboBox<>(new String[]{"ENROLLED", "NOT ENROLLED"}), txtParent = new JTextField(18),
            txtParentContact = new JTextField(18), txtReligion = new JTextField(18), txtLastSchool = new JTextField(18)
        };

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i + 1;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setForeground(Color.WHITE);
           lbl.setForeground(Color.BLACK);
            lbl.setFont(new Font("Arial", Font.BOLD, 14));
            formPanel.add(lbl, gbc);

            gbc.gridx = 1;
            Component field = fields[i];
            if (field instanceof JTextField) {
                ((JTextField) field).setBackground(Color.WHITE);
               ((JTextField) field).setForeground(Color.BLACK);
            } else if (field instanceof JComboBox) {
                ((JComboBox<?>) field).setBackground(Color.WHITE);
                ((JComboBox<?>) field).setForeground(Color.BLACK);
            }
            formPanel.add(field, gbc);
        }

        // --- Button Panel ---
JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
buttonPanel.setBackground(lightblue);

JButton btnAdd = new JButton("Add Student");
JButton btnClear = new JButton("Clear");
JButton btnClose = new JButton("Close");

        btnAdd.addActionListener(e -> addStudent());
        btnClear.addActionListener(e -> clearFields());
        btnClose.addActionListener(e -> dispose());

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnClose);

        JScrollPane scrollForm = new JScrollPane(formPanel);
        scrollForm.getViewport().setBackground(lightblue); // teal background inside scroll
        scrollForm.setBorder(null);
        add(scrollForm, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
         scrollForm.setBackground(lightblue);
         
            }

       private void createAddPhotoBtn() {
        logoLabel.setText("ADD PHOTO");
        logoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        logoLabel.setForeground(Color.BLACK);
        logoLabel.setPreferredSize(new Dimension(120, 120));
        logoLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        logoLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                chooseImage();
            }
        });
    }


            private void chooseImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter(
                "Images", "jpg", "jpeg", "png", "gif"));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            selectedImagePath = selectedFile.getAbsolutePath();
            displaySelectedImage();
        }
    }

    private void displaySelectedImage() {
        try {
            ImageIcon imageIcon = new ImageIcon(new ImageIcon(selectedImagePath).getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH));
            logoLabel.setIcon(imageIcon);
            logoLabel.setText(null);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading image: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addStudent() {
        if (validateInput()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(DB_FILE, true))) {
            bw.write(String.join(",",
                txtID.getText().toUpperCase(),
                txtFirst.getText().toUpperCase(),
                txtMiddle.getText().toUpperCase(),
                txtLast.getText().toUpperCase(),
                txtAge.getText(),
                txtBirthday.getText(),
                cmbSex.getSelectedItem().toString(),
                txtContact.getText(),
                cmbCourse.getSelectedItem().toString(),
                cmbStatus.getSelectedItem().toString(),
                txtParent.getText(),
                txtParentContact.getText(),
                txtReligion.getText(),
                txtLastSchool.getText(),
                selectedImagePath // Add the image path correctly
));
            bw.newLine();
            JOptionPane.showMessageDialog(this, "Student added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // If a callback was provided, run it to refresh the list
            if (onAddCallback != null) {
                onAddCallback.run();
            }
            clearFields();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error saving student: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean validateInput() {
        String id = txtID.getText().trim();
        String firstName = txtFirst.getText().trim();
        String lastName = txtLast.getText().trim();
        String age = txtAge.getText().trim();
        String birthday = txtBirthday.getText().trim();
        String contact = txtContact.getText().trim();
        String parentContact = txtParentContact.getText().trim();

        // 1. Validate Student ID
        if (!id.matches("\\d{6}")) {
            JOptionPane.showMessageDialog(this, "Student ID must be exactly 6 digits.", "Invalid ID", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (isIdDuplicate(id)) {
            JOptionPane.showMessageDialog(this, "A student with ID " + id + " already exists.", "Duplicate ID", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 2. Validate Required Fields
        if (firstName.isEmpty() || lastName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "First Name and Last Name cannot be empty.", "Required Fields", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 3. Validate Numeric Fields
        if (!age.isEmpty() && !age.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number.", "Invalid Age", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!contact.isEmpty() && !contact.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Contact Number must contain only digits.", "Invalid Contact", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!parentContact.isEmpty() && !parentContact.matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Parent Contact Number must contain only digits.", "Invalid Contact", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // 4. Validate Date Format
        if (!birthday.isEmpty() && !birthday.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this, "Birthday format must be YYYY-MM-DD.", "Invalid Date Format", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    private boolean isIdDuplicate(String id) {
        try (BufferedReader reader = new BufferedReader(new FileReader(DB_FILE))) {
            return reader.lines().anyMatch(line -> line.startsWith(id + ","));
        } catch (IOException e) {
            return false; // If file doesn't exist or can't be read, assume no duplicate.
        }
    }

    private void clearFields() {
        txtID.setText(""); txtFirst.setText(""); txtMiddle.setText(""); txtLast.setText("");
        txtAge.setText(""); txtBirthday.setText(""); txtContact.setText(""); txtParent.setText("");
        txtParentContact.setText(""); txtReligion.setText(""); txtLastSchool.setText("");
        cmbSex.setSelectedIndex(0); cmbCourse.setSelectedIndex(0); cmbStatus.setSelectedIndex(0);
        selectedImagePath = ""; // Clear selected image path
        displaySelectedImage(); // Reset logo label to "ADD PHOTO"
        txtID.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentProfile().setVisible(true));
    }
}
