package scr;
import javax.swing.*;
import javax.swing.border.Border;

import java.awt.*;
import java.io.File;
import java.awt.Image;
import java.util.regex.Pattern;

public class LoginForm extends JFrame {
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JButton btnLogin, btnCancel, btnRegister;
    private static final String LOGO_PATH = "C:\\Users\\WKS66\\Documents\\SIS\\photo\\AICSlogo.png";

    // Static variables to store registered credentials
    public static String registeredEmail = "admin@example.com";
    public static String registeredPassword = "123456";

    public LoginForm() {
        setTitle("Login");
        setSize(420, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        JPanel mainPanel = createRoundedPanel();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Logo
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        JLabel logoLabel = new JLabel();
        Icon logoIcon = loadScaledIcon(LOGO_PATH, 80, 80);
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        }
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(logoLabel, gbc);

        // Title
        JLabel lblTitle = new JLabel("Student Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(new Color(40, 70, 110));
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);

        // Add this class to your file (outside any other class)
class RoundedBorder implements Border {
    private int radius;
    public RoundedBorder(int radius) {
        this.radius = radius;
    }
    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(this.radius+1, this.radius+1, this.radius+2, this.radius);
    }
    @Override
    public boolean isBorderOpaque() {
        return false;
    }
    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        g.setColor(Color.LIGHT_GRAY);
        g.drawRoundRect(x, y, width-1, height-1, radius, radius);
    }
}
        // Email
        gbc.gridwidth = 1;
        JLabel lblEmail = new JLabel("Email:");
        lblEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(lblEmail, gbc);

        txtEmail = new JTextField(20);
        txtEmail.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 2;
        mainPanel.add(txtEmail, gbc);
        txtEmail.setBorder(new RoundedBorder(9)); // Text field border round

        // Password
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(lblPassword, gbc);

        txtPassword = new JPasswordField(20);
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 3;
        mainPanel.add(txtPassword, gbc);
        txtPassword.setBorder(new RoundedBorder(9)); // Text field border round



        // Buttons
        btnLogin = new JButton("Login");
        btnCancel = new JButton("Cancel");
        btnRegister = new JButton("Register");

        styleButton(btnLogin, new Color(72, 149, 239));
        styleButton(btnCancel, new Color(72, 149, 239));
        styleButton(btnRegister, new Color(72, 149, 239));

        JPanel panelButtons = new JPanel();
        panelButtons.setOpaque(false);
        panelButtons.add(btnLogin);
        panelButtons.add(btnCancel);
        panelButtons.add(btnRegister);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        mainPanel.add(panelButtons, gbc);

        add(mainPanel);

        // Actions
        btnLogin.addActionListener(e -> loginAction());
        btnCancel.addActionListener(e -> System.exit(0));
        btnRegister.addActionListener(e -> {
            new RegisterForm().setVisible(true);
            dispose();
        });
    }

    private JPanel createRoundedPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(240, 248, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            }
        };
        panel.setPreferredSize(new Dimension(380, 340));
        panel.setOpaque(false);
        return panel;
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }

    private Icon loadScaledIcon(String path, int w, int h) {
        File f = new File(path);
        if (!f.exists()) return null;
        ImageIcon original = new ImageIcon(path);
        Image img = original.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    
    private void loginAction() {
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.",
                    "Login Incomplete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check if email is correct first
        if (email.equals(registeredEmail)) {
            // If email is correct, check password
            if (password.equals(registeredPassword)) {
                JOptionPane.showMessageDialog(this, "Login successful!");
                SwingUtilities.invokeLater(() -> {
                    new Dashboard().setVisible(true);
                });
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "The password you entered is incorrect.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "The email address you entered is not registered.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}

// ===================== REGISTER FORM =====================
class RegisterForm extends JFrame {
    private JTextField txtName, txtEmail;
    private JPasswordField txtPassword, txtConfirm;
    private JButton btnRegister, btnBack;
    private static final String LOGO_PATH = "C:\\Users\\WKS66\\Documents\\SIS\\photo\\AICSlogo.png";

    public RegisterForm() {
        setTitle("Register");
        setSize(420, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());

        JPanel mainPanel = createRoundedPanel();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Logo
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        JLabel logoLabel = new JLabel();
        Icon logoIcon = loadScaledIcon(LOGO_PATH, 80, 80);
        if (logoIcon != null) {
            logoLabel.setIcon(logoIcon);
        }
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(logoLabel, gbc);

        // Title
        JLabel lblTitle = new JLabel("Register", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(new Color(40, 70, 110));
        gbc.gridy = 1;
        mainPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        txtName = new JTextField(20);
        mainPanel.add(txtName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        txtEmail = new JTextField(20);
        mainPanel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        mainPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        mainPanel.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        mainPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        txtConfirm = new JPasswordField(20);
        mainPanel.add(txtConfirm, gbc);

        btnRegister = new JButton("Register");
        btnBack = new JButton("Back to Login");
        styleButton(btnRegister, new Color(46, 204, 113));
        styleButton(btnBack, new Color(72, 149, 239));

        JPanel panelButtons = new JPanel();
        panelButtons.setOpaque(false);
        panelButtons.add(btnRegister);
        panelButtons.add(btnBack);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        mainPanel.add(panelButtons, gbc);

        add(mainPanel);

        btnRegister.addActionListener(e -> registerAction());
        btnBack.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
    }

    private JPanel createRoundedPanel() {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(240, 248, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
            }
        };
        panel.setPreferredSize(new Dimension(380, 400));
        panel.setOpaque(false);
        return panel;
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }

    private Icon loadScaledIcon(String path, int w, int h) {
        File f = new File(path);
        if (!f.exists()) return null;
        ImageIcon original = new ImageIcon(path);
        Image img = original.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(img);
    }

    private void registerAction() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirm = new String(txtConfirm.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Email validation using regex
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,6}$";
        if (!Pattern.compile(emailRegex).matcher(email).matches()) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address (e.g., user@example.com).", "Invalid Email Format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Store registered credentials for LoginForm
        LoginForm.registeredEmail = email;
        LoginForm.registeredPassword = password;

        JOptionPane.showMessageDialog(this, "Registration successful for " + name + "!");
        new LoginForm().setVisible(true);
        dispose();
    }
}
