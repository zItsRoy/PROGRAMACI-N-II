package com.banco;

import com.banco.front.view.MainFrame;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        // Ejecutar en el Event Dispatch Thread de Swing
        SwingUtilities.invokeLater(() -> {
            try {
                // Forma correcta de establecer el look and feel del sistema
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.out.println("No se pudo cargar el look and feel del sistema: " + e.getMessage());
                // Continuar con el look and feel por defecto
            }

            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}