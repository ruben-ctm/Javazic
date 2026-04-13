package com.musicapp.view.gui;

import com.musicapp.model.service.AuthService;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class LoginPanel extends JPanel {
    private MainFrame parent;
    private AuthService authService;
    private JTextField userField;
    private JPasswordField passField;
    private JLabel errorLbl;
    private JLabel titleLbl;
    private JButton loginBtn;
    private JButton registerToggleButton;
    private boolean isLoginMode = true;

    public LoginPanel(MainFrame parent, AuthService authService) {
        this.parent = parent;
        this.authService = authService;

        setLayout(new GridBagLayout());
        setBackground(Color.BLACK);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.BLACK);
        content.setPreferredSize(new Dimension(350, 800)); // Increased to 800px to accommodate a massive logo

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setOpaque(false);
        try {
            ImageIcon icon = new ImageIcon("javazic.png");
            Image img = icon.getImage();
            double ratio = (double) img.getWidth(null) / img.getHeight(null);
            int targetH = 220; // Massive 220px logo based on user feedback
            int targetW = (int) (targetH * ratio);

            Image scaled = img.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH);
            logoPanel.add(new JLabel(new ImageIcon(scaled)));
        } catch (Exception e) {
        }
        content.add(logoPanel);

        content.add(Box.createRigidArea(new Dimension(0, 15)));

        titleLbl = new JLabel("Bienvenue");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 36));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(titleLbl);

        content.add(Box.createRigidArea(new Dimension(0, 40)));

        errorLbl = new JLabel(" ");
        errorLbl.setForeground(new Color(241, 94, 108));
        errorLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        errorLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        content.add(errorLbl);
        content.add(Box.createRigidArea(new Dimension(0, 5)));

        // Fields Container for perfect alignment
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        fieldsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 8, 0);

        JLabel userLbl = new JLabel("E-mail ou nom d'utilisateur");
        userLbl.setFont(new Font("Arial", Font.BOLD, 14));
        userLbl.setForeground(Color.WHITE);
        gbc.gridy = 0;
        fieldsPanel.add(userLbl, gbc);

        userField = createStyledTextField(false);
        userField.setPreferredSize(new Dimension(350, 45)); // Higher boxes
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 0);
        fieldsPanel.add(userField, gbc);

        JLabel passLbl = new JLabel("Mot de passe");
        passLbl.setFont(new Font("Arial", Font.BOLD, 14));
        passLbl.setForeground(Color.WHITE);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 8, 0);
        fieldsPanel.add(passLbl, gbc);

        passField = (JPasswordField) createStyledTextField(true);
        passField.setPreferredSize(new Dimension(350, 45)); // Higher boxes
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 5, 0);
        fieldsPanel.add(passField, gbc);

        JCheckBox showPassCheck = new JCheckBox("Afficher le mot de passe");
        showPassCheck.setOpaque(false);
        showPassCheck.setForeground(Color.WHITE);
        showPassCheck.setFont(new Font("Arial", Font.PLAIN, 12));
        showPassCheck.setFocusPainted(false);
        showPassCheck.addActionListener(e -> {
            if (showPassCheck.isSelected())
                passField.setEchoChar((char) 0);
            else
                passField.setEchoChar('•');
        });
        gbc.gridy = 4;
        fieldsPanel.add(showPassCheck, gbc);

        content.add(fieldsPanel);

        content.add(Box.createRigidArea(new Dimension(0, 30)));

        loginBtn = createSpotifyBtn("Se connecter", true);
        loginBtn.addActionListener(e -> {
            if (isLoginMode)
                handleLogin();
            else
                handleRegister();
        });
        content.add(loginBtn);

        content.add(Box.createRigidArea(new Dimension(0, 30)));

        JPanel dividerPanel = new JPanel(new BorderLayout());
        dividerPanel.setOpaque(false);
        dividerPanel.setMaximumSize(new Dimension(350, 10));
        dividerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel line1 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(60, 60, 60));
                g.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
        JPanel line2 = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(60, 60, 60));
                g.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
        line1.setOpaque(false);
        line2.setOpaque(false);
        JLabel orLbl = new JLabel("  Vous n'avez pas de compte ?  ");
        orLbl.setForeground(new Color(179, 179, 179));
        orLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        dividerPanel.add(line1, BorderLayout.WEST);
        dividerPanel.add(orLbl, BorderLayout.CENTER);
        dividerPanel.add(line2, BorderLayout.EAST);
        content.add(dividerPanel);

        content.add(Box.createRigidArea(new Dimension(0, 20)));

        registerToggleButton = createSpotifyBtn("S'inscrire sur Javazic", false);
        registerToggleButton.addActionListener(e -> toggleMode());
        content.add(registerToggleButton);

        content.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton visitorBtn = createSpotifyBtn("Continuer en tant que visiteur", false);
        visitorBtn.addActionListener(e -> {
            authService.loginAsVisitor();
            parent.showDashboard();
        });
        content.add(visitorBtn);

        add(content, new GridBagConstraints());
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            titleLbl.setText("Bienvenue");
            loginBtn.setText("Se connecter");
            registerToggleButton.setText("S'inscrire sur Javazic");
            errorLbl.setText(" ");
        } else {
            titleLbl.setText("S'inscrire gratuitement");
            loginBtn.setText("Créer un compte");
            registerToggleButton.setText("Vous avez déjà un compte ? Connexion");
            errorLbl.setText(" ");
        }
        revalidate();
        repaint();
    }

    private JTextField createStyledTextField(boolean isPassword) {
        JTextField tf = isPassword ? new JPasswordField() : new JTextField();
        tf.setMaximumSize(new Dimension(350, 48));
        tf.setPreferredSize(new Dimension(350, 48));
        tf.setBackground(new Color(18, 18, 18));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("Arial", Font.PLAIN, 16));

        Border defaultBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(114, 114, 114), 1),
                new EmptyBorder(0, 15, 0, 15));
        Border focusedBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2),
                new EmptyBorder(0, 14, 0, 14) // compensate for +1 thickness
        );
        tf.setBorder(defaultBorder);

        tf.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                tf.setBorder(focusedBorder);
            }

            public void focusLost(FocusEvent e) {
                tf.setBorder(defaultBorder);
            }
        });
        return tf;
    }

    private JButton createSpotifyBtn(String txt, boolean isPrimary) {
        JButton btn = new JButton(txt) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (isPrimary) {
                    g2.setColor(hovered ? new Color(30, 215, 96) : new Color(29, 185, 84));
                } else {
                    g2.setColor(Color.BLACK); // background is black for secondary
                }

                if (hovered && isPrimary) {
                    g2.translate(getWidth() / 2.0, getHeight() / 2.0);
                    g2.scale(1.02, 1.02);
                    g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 48, 48);

                if (!isPrimary) {
                    g2.setColor(hovered ? Color.WHITE : new Color(114, 114, 114));
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 46, 46);
                }

                g2.setFont(new Font("Arial", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(getText())) / 2;
                int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

                g2.setColor(isPrimary ? Color.BLACK : Color.WHITE);
                g2.drawString(getText(), textX, textY);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusable(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(350, 48));
        btn.setPreferredSize(new Dimension(350, 48));
        return btn;
    }

    private void handleLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        try {
            authService.login(username, password);
            userField.setText("");
            passField.setText("");
            errorLbl.setText(" ");
            parent.showDashboard();
        } catch (IllegalArgumentException ex) {
            errorLbl.setText("⚠ " + ex.getMessage());
        }
    }

    private void handleRegister() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        try {
            authService.registerStandardUser(username, password);
            errorLbl.setForeground(new Color(29, 185, 84)); // Success green
            errorLbl.setText("Compte créé ! Vous pouvez continuer.");
        } catch (IllegalArgumentException ex) {
            errorLbl.setForeground(new Color(241, 94, 108));
            errorLbl.setText("⚠ " + ex.getMessage());
        }
    }
}
