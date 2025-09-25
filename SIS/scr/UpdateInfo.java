package scr;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class UpdateInfo extends JFrame {
    private JTextField txtID, txtFirst, txtMiddle, txtLast, txtAge, txtBirthday, txtContact;
    private JTextField txtParent, txtParentContact, txtReligion, txtLastSchool;
    private JComboBox<String> cmbCourse, cmbStatus, cmbSex;
    private JLabel photoLabel;
    private String selectedImagePath;
    private Runnable onUpdateCallback;

    private static final String DB_FILE = System.getProperty("user.home") + File.separator + "student_db.txt";

    public UpdateInfo(ArrayList<String> studentData, Runnable onUpdateCallback) {
        this.onUpdateCallback = onUpdateCallback;

        setTitle("Update Student Information");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 900);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        Color formBackground = new Color(255, 229, 180);
        getContentPane().setBackground(formBackground);

        // --- Title Panel ---
        JPanel topPanel = new JPanel();
        topPanel.setBackground(formBackground);
        JLabel titleLabel = new JLabel("Update Student Details", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(Color.BLACK);
        topPanel.add(titleLabel);
        add(topPanel, BorderLayout.NORTH);

        // --- Form Panel ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(formBackground);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Photo
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        photoLabel = new JLabel();
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        setupPhotoLabel();
        formPanel.add(photoLabel, gbc);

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
            lbl.setForeground(Color.BLACK);
            lbl.setFont(new Font("Arial", Font.BOLD, 14));
            formPanel.add(lbl, gbc);

            gbc.gridx = 1;
            formPanel.add(fields[i], gbc);
        }

        txtID.setEditable(false);
        txtID.setBackground(new Color(220, 220, 220));

        // --- Button Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(formBackground);

        JButton btnUpdate = new JButton("Update Student");
        JButton btnCancel = new JButton("Cancel");

        btnUpdate.addActionListener(e -> updateStudent());
        btnCancel.addActionListener(e -> dispose());

        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnCancel);

        JScrollPane scrollForm = new JScrollPane(formPanel);
        scrollForm.getViewport().setBackground(formBackground);
        scrollForm.setBorder(null);
        add(scrollForm, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        populateForm(studentData);
    }

    private void setupPhotoLabel() {
        photoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        photoLabel.setForeground(Color.BLACK);
        photoLabel.setPreferredSize(new Dimension(120, 120));
        photoLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        photoLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        photoLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                chooseImage();
            }
        });
    }

    private void populateForm(ArrayList<String> data) {
        if (data.size() < 14) return;

        txtID.setText(data.get(0));
        txtFirst.setText(data.get(1));
        txtMiddle.setText(data.get(2));
        txtLast.setText(data.get(3));
        txtAge.setText(data.get(4));
        txtBirthday.setText(data.get(5));
        cmbSex.setSelectedItem(data.get(6));
        txtContact.setText(data.get(7));
        cmbCourse.setSelectedItem(data.get(8));
        cmbStatus.setSelectedItem(data.get(9));
        txtParent.setText(data.get(10));
        txtParentContact.setText(data.get(11));
        txtReligion.setText(data.get(12));
        txtLastSchool.setText(data.get(13));

        selectedImagePath = (data.size() > 14) ? data.get(14) : "";
        displaySelectedImage();
    }

    private void chooseImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedImagePath = fileChooser.getSelectedFile().getAbsolutePath();
            displaySelectedImage();
        }
    }

    private void displaySelectedImage() {
        if (selectedImagePath != null && !selectedImagePath.isEmpty() && new File(selectedImagePath).exists()) {
            ImageIcon imageIcon = new ImageIcon(new ImageIcon(selectedImagePath).getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH));
            photoLabel.setIcon(imageIcon);
            photoLabel.setText(null);
        } else {
            photoLabel.setText("ADD/EDIT PHOTO");
            photoLabel.setIcon(null);
        }
    }

    private void updateStudent() {
        String studentIdToUpdate = txtID.getText();
        List<String> allLines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(DB_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length > 0 && data[0].equals(studentIdToUpdate)) {
                    String updatedLine = String.join(",",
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
                        selectedImagePath != null ? selectedImagePath : ""
                    );
                    allLines.add(updatedLine);
                } else {
                    allLines.add(line);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading database: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DB_FILE, false))) {
            for (int i = 0; i < allLines.size(); i++) {
                bw.write(allLines.get(i));
                if (i < allLines.size() - 1) {
                    bw.newLine();
                }
            }
            JOptionPane.showMessageDialog(this, "Student updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            if (onUpdateCallback != null) {
                onUpdateCallback.run();
            }
            dispose();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving updated student data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}