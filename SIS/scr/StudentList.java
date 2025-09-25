package scr;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.io.*;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StudentList extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private int hoveredRow = -1;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JPopupMenu popupMenu;
    
    // Consistent color scheme from Dashboard
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180); // SteelBlue
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245); // WhiteSmoke
    private static final Color HOVER_COLOR = new Color(220, 235, 245); // Light blue for hover

    public StudentList() {
        setTitle("Student Information List");
        setSize(1200, 900); // Adjusted size
        setLocationRelativeTo(null);
    
        getContentPane().setBackground(BACKGROUND_COLOR);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // Close only this window        
        model = new DefaultTableModel(new String[]{"ID", "First Name", "Middle Name", "Last Name", "Age", "Sex", "Contact Number", "Course", "Enrollment Status"}, 0) {};

        table = new JTable(model);
        styleTable();
        table.getTableHeader().setReorderingAllowed(false); // Prevent column dragging
        table.setFillsViewportHeight(true);

        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (row != hoveredRow) {
                    hoveredRow = row;
                    table.repaint();
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredRow = -1;
                table.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int r = table.rowAtPoint(e.getPoint());
                    if (r >= 0 && r < table.getRowCount()) {
                        // Select the row under the cursor before showing the popup
                        table.setRowSelectionInterval(r, r);
                    } else {
                        table.clearSelection();
                    }

                    // The JPopupMenu is shown only for selected rows
                    int selectedRow = table.getSelectedRow();
                    if (selectedRow != -1) {
                        popupMenu.show(e.getComponent(), e.getX(), e.getY());
                    }
                }
            }
        });
        // Add sorting system
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // Set preferred width for the "Course" column (index 8)
        table.getColumnModel().getColumn(7).setPreferredWidth(150);

        // Create Popup Menu
        popupMenu = new JPopupMenu();
        JMenuItem showInfoItem = new JMenuItem("Show Info");
        JMenuItem updateItem = new JMenuItem("Update Student");
        JMenuItem deleteItem = new JMenuItem("Delete Student");
        popupMenu.add(showInfoItem);
        popupMenu.addSeparator(); // Visually separates view from edit actions
        popupMenu.add(updateItem);
        popupMenu.add(deleteItem);
        showInfoItem.addActionListener(e -> showSelectedStudentInfo());
        updateItem.addActionListener(e -> updateSelectedStudent());
        deleteItem.addActionListener(e -> deleteSelectedStudent());
        
        JPanel topPanel = createTopPanel();

       // Search components
       JLabel searchLabel = new JLabel("Search:");
       searchField = new JTextField(25);
       searchField.getDocument().addDocumentListener(new DocumentListener() {
           @Override
           public void insertUpdate(DocumentEvent e) {
               filterTable();
           }
           @Override
           public void removeUpdate(DocumentEvent e) {
               filterTable();
           }
           @Override
           public void changedUpdate(DocumentEvent e) {
               filterTable();
           }
       });

       // Sorting components
       JLabel sortLabel = new JLabel("Sort by:");
        String[] sortOptions = {"Last Name", "Course", "ID"};
        JComboBox<String> sortCombo = new JComboBox<>(sortOptions);

        sortCombo.addActionListener(e -> {
            int col = 3; // Default: Last Name
            switch (sortCombo.getSelectedIndex()) {
                case 1: col = 7; break; // Course
                case 2: col = 0; break; // ID
            }
            List<RowSorter.SortKey> keys = new ArrayList<>();
            keys.add(new RowSorter.SortKey(col, SortOrder.ASCENDING));
            sorter.setSortKeys(keys);
            sorter.sort();
        });

        // Group search and sort components for better layout
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        sortPanel.setOpaque(false);
        sortPanel.add(sortLabel);
        sortPanel.add(sortCombo);

        topPanel.add(searchPanel, BorderLayout.WEST);
        topPanel.add(sortPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
    
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 40, 20, 40)); // Adjust padding
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.setOpaque(false);
        add(centerPanel, BorderLayout.CENTER);

        // --- Bottom Panel with Back Button ---
        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

       loadStudentsFromFile();

    }

    private void styleTable() {
        table.setDefaultRenderer(Object.class, new HoverRenderer());
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setGridColor(new Color(220, 220, 220));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.getTableHeader().setBackground(PRIMARY_COLOR);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setOpaque(false); // Required for custom background on some systems
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BACKGROUND_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 35, 15, 35));
        return topPanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 40, 15));
        bottomPanel.setBackground(BACKGROUND_COLOR);

        JButton backButton = new JButton("Back to Dashboard");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setBackground(new Color(108, 122, 137)); // Slate Gray
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backButton.addActionListener(e -> {
            new Dashboard().setVisible(true);
            dispose();
        });

        bottomPanel.add(backButton);
        return bottomPanel;
    }

    private void filterTable() {
        String text = searchField.getText();
        if (text.trim().length() == 0) {
            sorter.setRowFilter(null);
        } else {
            // The (?i) flag makes the regex case-insensitive
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
        }
    }

    private void showSelectedStudentInfo() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = table.convertRowIndexToModel(selectedRow);

        // Fetch the full, original data record from the file to show all details
        String studentId = model.getValueAt(modelRow, 0).toString();
        String[] fullData = getFullStudentData(studentId);
        if (fullData == null) return; // Exit if full data can't be found

        // --- Create a custom panel for a richer UI ---
        JPanel mainPanel = new JPanel(new BorderLayout(0, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);
        mainPanel.setPreferredSize(new Dimension(500, 600)); // Set a preferred size for the dialog
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Header Panel
        String studentName = fullData[1] + " " + fullData[3];
        
        JLabel titleLabel = new JLabel(studentName, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JPanel topContentPanel = new JPanel(new BorderLayout(0, 10)); // Container for header and photo
        // Photo Panel
        String photoPath = (fullData.length > 14) ? fullData[14] : ""; // Get photo path
        JLabel photoLabel = new JLabel();
        photoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        photoLabel.setPreferredSize(new Dimension(150, 150)); // Set a fixed size for the photo area
        
        photoLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(4, 4, 4, 4)
        ));

        if (photoPath != null && !photoPath.isEmpty()) {
            try {
                ImageIcon originalIcon = new ImageIcon(photoPath);
                Image scaledImage = originalIcon.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH); 
                photoLabel.setIcon(new ImageIcon(scaledImage));
            } catch (Exception e) {
                photoLabel.setText("No Photo");
                photoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                photoLabel.setForeground(Color.GRAY);
            }
        } else {
            photoLabel.setText("No Photo");
            photoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
            photoLabel.setForeground(Color.GRAY);
        }

        JPanel photoContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        photoContainer.setOpaque(false);
        photoContainer.add(photoLabel);

        topContentPanel.setOpaque(false);
        topContentPanel.add(headerPanel, BorderLayout.NORTH);
        topContentPanel.add(photoContainer, BorderLayout.CENTER);

        mainPanel.add(topContentPanel, BorderLayout.NORTH); // Add the combined header and photo to mainPanel

        // Details Panel
        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;
        
        int detailRow = 0;
        
        // Define all column names as they appear in the file
        String[] allColumnNames = {"ID", "First Name", "Middle Name", "Last Name", "Age", "Birthday", "Sex", "Contact Number", "Course", "Enrollment Status", "Parent Name", "Parent Contact", "Religion", "Last School"};

        // Iterate through the full data record, excluding the photo path at the end
        for (int i = 0; i < allColumnNames.length; i++) {
            if (i >= fullData.length) continue; // Safety check

            String columnName = allColumnNames[i];
            String valueStr = fullData[i];
            if (valueStr == null || valueStr.isEmpty()) {
                valueStr = "N/A";
            }

            // Column Name Label
            gbc.gridx = 0;
            gbc.gridy = detailRow;
            gbc.weightx = 0;
            JLabel label = new JLabel(columnName + ":");
            label.setFont(new Font("Arial", Font.BOLD, 13));
            detailsPanel.add(label, gbc);

            // Value Label
            gbc.gridx = 1;
            gbc.weightx = 1;
            JLabel valueLabel = new JLabel(valueStr);
            valueLabel.setFont(new Font("Arial", Font.PLAIN, 13));
            detailsPanel.add(valueLabel, gbc);
            
            detailRow++;
        }
        
        // Wrap detailsPanel in a JScrollPane if it gets too long
        JScrollPane detailsScrollPane = new JScrollPane(detailsPanel);
        detailsScrollPane.setBorder(BorderFactory.createEmptyBorder()); // Remove border
        mainPanel.add(detailsScrollPane, BorderLayout.CENTER);

        JOptionPane.showMessageDialog(this, mainPanel, "Student Details - ID: " + studentId, JOptionPane.PLAIN_MESSAGE, null);
    }

    private void updateSelectedStudent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String studentId = (String) model.getValueAt(modelRow, 0);

        String[] fullData = getFullStudentData(studentId);
        if (fullData != null) {
            ArrayList<String> studentDataList = new ArrayList<>(Arrays.asList(fullData));
            
            // The callback will just refresh this table
            UpdateInfo updateForm = new UpdateInfo(studentDataList, this::refreshTableData);
            updateForm.setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Could not retrieve full details for student ID: " + studentId, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedStudent() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) return;

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String studentId = (String) model.getValueAt(modelRow, 0);

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete student with ID: " + studentId + "?\nThis action cannot be undone.",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            if (deleteStudentFromFile(studentId)) {
                model.removeRow(modelRow);
                JOptionPane.showMessageDialog(this, "Student deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean deleteStudentFromFile(String studentId) {
        String dbFile = System.getProperty("user.home") + File.separator + "student_db.txt";
        File file = new File(dbFile);
        if (!file.exists()) return false;

        List<String> lines = new ArrayList<>();
        boolean found = false;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length > 0 && data[0].equals(studentId)) {
                    found = true; // Mark as found, but don't add to lines to "delete" it
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) { return false; }

        if (!found) return false;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) { // Overwrite file
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) { return false; }

        return true;
    }

    private String[] getFullStudentData(String studentId) {
        String dbFile = System.getProperty("user.home") + File.separator + "student_db.txt";
        try (BufferedReader br = new BufferedReader(new FileReader(dbFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1);
                if (data.length > 0 && data[0].equals(studentId)) {
                    return data;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void loadStudentsFromFile() {
        String dbFile = System.getProperty("user.home") + File.separator + "student_db.txt";
        File file = new File(dbFile);
        
        if (!file.exists()) {
            JOptionPane.showMessageDialog(this, "No student database found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",", -1); // -1 keeps empty values
                // The file has 15 columns, but the table model now has 9.
                // We need to skip Birthday(5), Parent Name(10), Parent Contact(11), Religion(12), Last School(13).
                if (data.length >= 14) { 
                    Object[] rowData = new Object[9]; // Prepare for 9 columns
                    // Copy first 5 columns (ID, Names, Age)
                    System.arraycopy(data, 0, rowData, 0, 5);

                    // Manually map the remaining columns, skipping the ones to be hidden.
                    rowData[5] = data[6];  // Sex
                    rowData[6] = data[7];  // Contact Number
                    rowData[7] = data[8];  // Course
                    rowData[8] = data[9];  // Enrollment Status

                    // Add the constructed row to the table model
                    model.addRow(rowData);
                }
         }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading student database: " + e.getMessage());
        }
    
    }

    public void refreshTableData() {
        model.setRowCount(0); // Clear existing data
        loadStudentsFromFile(); // Reload all data
    }

    class HoverRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5)); // Add cell padding

            if (!isSelected) {
                if (row == hoveredRow) {
                    setBackground(HOVER_COLOR);
                } else {
                    setBackground(row % 2 == 0 ? new Color(252, 252, 252) : BACKGROUND_COLOR);
                }
            }
            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentList().setVisible(true));
    }

}
