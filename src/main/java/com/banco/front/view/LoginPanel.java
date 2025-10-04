package com.banco.front.view;

import com.banco.front.controller.BancoController;
import com.banco.back.util.Result;
import com.banco.back.model.User;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private BancoController controller;

    public LoginPanel(BancoController controller) {
        this.controller = controller;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new GridLayout(3, 2, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(new JLabel("Usuario:"));
        usernameField = new JTextField();
        add(usernameField);

        add(new JLabel("Contraseña:"));
        passwordField = new JPasswordField();
        add(passwordField);

        add(new JLabel()); // Espacio vacío

        loginButton = new JButton("Iniciar Sesión");
        loginButton.addActionListener(e -> handleLogin());
        add(loginButton);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        loginButton.setEnabled(false);

        controller.login(username, password, result -> {
            SwingUtilities.invokeLater(() -> {
                loginButton.setEnabled(true);

                if (result.isSuccess()) {
                    JOptionPane.showMessageDialog(this, "Login exitoso!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    controller.showDashboard();
                } else {
                    JOptionPane.showMessageDialog(this, result.getError(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
        });
    }
}