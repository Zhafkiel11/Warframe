package scr;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.net.URL;

public class Dashboard extends JFrame {
    private JLabel logoLabel;
    
    private StudentList studentListInstance; // Keep a reference to the StudentList window
    // Define colors for a clean, consistent theme
    private static final Color PRIMARY_COLOR = new Color(70, 130, 180); // SteelBlue
    private static final Color BACKGROUND_COLOR = new Color(245, 245, 245); // WhiteSmoke
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color DANGER_COLOR = new Color(220, 20, 60); // Crimson
    
    public Dashboard() {
        setTitle("Student Information System - Administrator Dashboard");
        setSize(1000, 800);

        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Set a solid, professional background color
        getContentPane().setBackground(BACKGROUND_COLOR);

        // Create header
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // Create main dashboard panel
        JPanel mainPanel = createMainPanel();
        add(mainPanel, BorderLayout.CENTER);

        // Create footer with logout
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(900, 120));

        // Logo panel
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        logoPanel.setOpaque(false);

        logoLabel = new JLabel();
        loadLogo();
        logoPanel.add(logoLabel);

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Student Information System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(TEXT_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Administrator Dashboard");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(230, 230, 230));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(Box.createVerticalStrut(20));
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        headerPanel.add(logoPanel, BorderLayout.WEST);
        headerPanel.add(titlePanel, BorderLayout.CENTER);

        return headerPanel;
    }

    private JPanel createMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        // First row of buttons
        gbc.gridx = 0;
        gbc.gridy = 0;
        mainPanel.add(createDashboardButton("See Information", "/photo/search.png", this::showInformation), gbc);

        gbc.gridx = 1;
        gbc.gridy = 0;
        mainPanel.add(createDashboardButton("Add Student", "/photo/student.png", this::addStudent), gbc); 

        return mainPanel;
    }

    private JPanel createFooterPanel() {
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        footerPanel.setOpaque(false);

        JButton logoutBtn;
        Icon logoutIcon = loadScaledIcon("/photo/log-out.png", 20, 20);
        if (logoutIcon != null) {
            logoutBtn = new JButton("Log Out", logoutIcon);
        } else {
            logoutBtn = new JButton("🚪 Log Out");
        }
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 14));
        logoutBtn.setBackground(DANGER_COLOR);
        logoutBtn.setForeground(TEXT_COLOR);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logoutBtn.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to log out?",
                    "Logout Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                dispose();
            }
        });

        footerPanel.add(logoutBtn);
        return footerPanel;
    }

    private JPanel createDashboardButton(String text, String iconPath, Runnable action) {
        JPanel buttonPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Draw shadow
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 20, 20);
                // Draw button
                g2d.setColor(getBackground()); // Use the panel's background color
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            }
        };

        buttonPanel.setLayout(new BorderLayout());
        buttonPanel.setBackground(PRIMARY_COLOR);
        buttonPanel.setPreferredSize(new Dimension(180, 120));
        buttonPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.setOpaque(false); // Important for custom painting

        Icon icon = loadScaledIcon(iconPath, 36, 36);
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        if (icon == null) {
            iconLabel.setText("?"); // Fallback if icon not found
            iconLabel.setFont(new Font("Arial", Font.BOLD, 36));
        }
        iconLabel.setForeground(TEXT_COLOR);

        JLabel textLabel = new JLabel(text, SwingConstants.CENTER);
        textLabel.setFont(new Font("Arial", Font.BOLD, 14));
        textLabel.setForeground(TEXT_COLOR);

        buttonPanel.add(iconLabel, BorderLayout.CENTER);
        buttonPanel.add(textLabel, BorderLayout.SOUTH);

        buttonPanel.addMouseListener(new MouseAdapter() {
            Color originalColor = PRIMARY_COLOR;
            @Override
            public void mouseEntered(MouseEvent e) {
                buttonPanel.setBackground(originalColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                buttonPanel.setBackground(originalColor);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });

        return buttonPanel;
    }

    private Icon loadScaledIcon(String path, int w, int h) {
        // Load from resources, not the file system
        URL resourceUrl = getClass().getResource(path);
        if (resourceUrl == null) {
            System.err.println("Icon not found: " + path);
            return null;
        }
        ImageIcon original = new ImageIcon(resourceUrl);
        Image img = original.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private void loadLogo() {
        Icon logoIcon = loadScaledIcon("/photo/AICSlogo.png", 80, 80);
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
            logoLabel.setText("");
        } else {
            // Fallback if logo is not found
            logoLabel.setText("AICS");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 16));
            logoLabel.setForeground(TEXT_COLOR);
            logoLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TEXT_COLOR, 2),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
            ));
            logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
            logoLabel.setVerticalAlignment(SwingConstants.CENTER);
            logoLabel.setPreferredSize(new Dimension(80, 80));
        }
    }

    // Dashboard button actions
private void showInformation() {
    // If the window doesn't exist or has been closed, create a new one.
    if (studentListInstance == null || !studentListInstance.isDisplayable()) {
        studentListInstance = new StudentList();
    }
    studentListInstance.setVisible(true);
    studentListInstance.toFront(); // Bring the window to the front
}


    private void addStudent() {
        // Create a callback that refreshes the student list if it's open
        Runnable onAddSuccess = () -> {
            if (studentListInstance != null && studentListInstance.isDisplayable()) {
                studentListInstance.refreshTableData();
            }
        };
        StudentProfile profile = new StudentProfile(onAddSuccess);
        profile.setTitle("Add New Student");
        profile.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Dashboard().setVisible(true));
    }
}
