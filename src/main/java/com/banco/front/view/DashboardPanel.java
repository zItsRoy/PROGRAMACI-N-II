package com.banco.front.view;

import com.banco.front.controller.BancoController;
import com.banco.back.model.Account;
import com.banco.back.model.Transaction;
import com.banco.back.util.Result;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private JLabel welcomeLabel;
    private JTable accountsTable;
    private JComboBox<String> accountCombo;
    private JTextArea resultArea;
    private JButton consultarSaldoButton;
    private JButton consignarButton;
    private JButton retirarButton;
    private JButton transferirButton;
    private JButton refreshButton;
    private JButton logoutButton;
    private JButton reporteTransaccionesButton; // Nuevo botón
    private BancoController controller;

    // Paneles para diferentes operaciones
    private JPanel operacionesPanel;
    private CardLayout operacionesCardLayout;

    public DashboardPanel(BancoController controller) {
        this.controller = controller;
        initializeUI();
        loadAccounts();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        welcomeLabel = new JLabel("Bienvenido");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));

        logoutButton = new JButton("Cerrar Sesión");
        logoutButton.addActionListener(e -> controller.logout());

        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(logoutButton, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Centro - Tabla de cuentas
        String[] columnNames = {"Número de Cuenta", "Tipo", "Saldo"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        accountsTable = new JTable(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(accountsTable);
        add(tableScrollPane, BorderLayout.CENTER);

        // Panel inferior - Operaciones
        JPanel mainOperacionesPanel = new JPanel(new BorderLayout());

        // Panel de botones de operaciones
        JPanel botonesPanel = new JPanel(new FlowLayout());
        consultarSaldoButton = new JButton("Consultar Saldo");
        consignarButton = new JButton("Consignar");
        retirarButton = new JButton("Retirar");
        transferirButton = new JButton("Transferir");
        refreshButton = new JButton("Actualizar");
        reporteTransaccionesButton = new JButton("Reporte de Transacciones"); // agregado

        botonesPanel.add(consultarSaldoButton);
        botonesPanel.add(consignarButton);
        botonesPanel.add(retirarButton);
        botonesPanel.add(transferirButton);
        botonesPanel.add(refreshButton);
        botonesPanel.add(reporteTransaccionesButton); // agregado al panel

        mainOperacionesPanel.add(botonesPanel, BorderLayout.NORTH);

        // Panel de controles de operaciones (CardLayout para cambiar entre operaciones)
        operacionesCardLayout = new CardLayout();
        operacionesPanel = new JPanel(operacionesCardLayout);

        // Panel para Consultar Saldo
        JPanel consultarPanel = crearConsultarPanel();
        operacionesPanel.add(consultarPanel, "CONSULTAR");

        // Panel para Consignar
        JPanel consignarPanel = crearConsignarPanel();
        operacionesPanel.add(consignarPanel, "CONSIGNAR");

        // Panel para Retirar
        JPanel retirarPanel = crearRetirarPanel();
        operacionesPanel.add(retirarPanel, "RETIRAR");

        // Panel para Transferir
        JPanel transferirPanel = crearTransferirPanel();
        operacionesPanel.add(transferirPanel, "TRANSFERIR");

        mainOperacionesPanel.add(operacionesPanel, BorderLayout.CENTER);

        // Área de resultados
        resultArea = new JTextArea(4, 50);
        resultArea.setEditable(false);
        JScrollPane resultScrollPane = new JScrollPane(resultArea);
        mainOperacionesPanel.add(resultScrollPane, BorderLayout.SOUTH);

        add(mainOperacionesPanel, BorderLayout.SOUTH);

        // Configurar listeners de botones
        configurarListeners();

        // Mostrar panel de consultar por defecto
        operacionesCardLayout.show(operacionesPanel, "CONSULTAR");
    }

    private JPanel crearConsultarPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(new JLabel("Cuenta:"));
        accountCombo = new JComboBox<>();
        panel.add(accountCombo);

        JButton consultarBtn = new JButton("Consultar");
        consultarBtn.addActionListener(e -> handleConsultarSaldo());
        panel.add(consultarBtn);

        return panel;
    }

    private JPanel crearConsignarPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(new JLabel("Cuenta:"));
        JComboBox<String> cuentaCombo = new JComboBox<>();
        panel.add(cuentaCombo);

        panel.add(new JLabel("Monto:"));
        JTextField montoField = new JTextField(10);
        panel.add(montoField);

        JButton consignarBtn = new JButton("Consignar");
        consignarBtn.addActionListener(e -> handleConsignar(cuentaCombo, montoField));
        panel.add(consignarBtn);

        return panel;
    }

    private JPanel crearRetirarPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(new JLabel("Cuenta:"));
        JComboBox<String> cuentaCombo = new JComboBox<>();
        panel.add(cuentaCombo);

        panel.add(new JLabel("Monto:"));
        JTextField montoField = new JTextField(10);
        panel.add(montoField);

        JButton retirarBtn = new JButton("Retirar");
        retirarBtn.addActionListener(e -> handleRetirar(cuentaCombo, montoField));
        panel.add(retirarBtn);

        return panel;
    }

    private JPanel crearTransferirPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.add(new JLabel("Desde:"));
        JComboBox<String> desdeCombo = new JComboBox<>();
        panel.add(desdeCombo);

        panel.add(new JLabel("Hacia:"));
        JComboBox<String> haciaCombo = new JComboBox<>();
        panel.add(haciaCombo);

        panel.add(new JLabel("Monto:"));
        JTextField montoField = new JTextField(10);
        panel.add(montoField);

        JButton transferirBtn = new JButton("Transferir");
        transferirBtn.addActionListener(e -> handleTransferir(desdeCombo, haciaCombo, montoField));
        panel.add(transferirBtn);

        return panel;
    }

    private void configurarListeners() {
        consultarSaldoButton.addActionListener(e -> operacionesCardLayout.show(operacionesPanel, "CONSULTAR"));
        consignarButton.addActionListener(e -> operacionesCardLayout.show(operacionesPanel, "CONSIGNAR"));
        retirarButton.addActionListener(e -> operacionesCardLayout.show(operacionesPanel, "RETIRAR"));
        transferirButton.addActionListener(e -> operacionesCardLayout.show(operacionesPanel, "TRANSFERIR"));
        refreshButton.addActionListener(e -> loadAccounts());
        reporteTransaccionesButton.addActionListener(e -> handleReporteTransacciones()); // listener nuevo
    }

    // === NUEVO MÉTODO PARA REPORTE DE TRANSACCIONES ===
    private void handleReporteTransacciones() {
        String cuenta = (String) accountCombo.getSelectedItem();
        if (cuenta == null) {
            showError("Seleccione una cuenta");
            return;
        }

        controller.obtenerTransacciones(cuenta, result -> {
            SwingUtilities.invokeLater(() -> {
                if (result.isSuccess()) {
                    StringBuilder reporte = new StringBuilder("=== REPORTE DE TRANSACCIONES ===\n");
                    for (Transaction t : result.getValue()) {
                        reporte.append("Descripción: ").append(t.getDescription())
                                .append(" | Monto: $").append(String.format("%.2f", t.getAmount()))
                                .append(" | Fecha: ").append(t.getTimestamp())
                                .append("\n");
                    }
                    resultArea.setText(reporte.toString());
                } else {
                    resultArea.setText("Error: " + result.getError());
                }
            });
        });
    }

    // MÉTODOS PARA MANEJAR LAS OPERACIONES
    private void handleConsultarSaldo() {
        String cuenta = (String) accountCombo.getSelectedItem();
        if (cuenta == null) {
            showError("Seleccione una cuenta");
            return;
        }

        controller.consultarSaldo(cuenta, result -> {
            SwingUtilities.invokeLater(() -> {
                if (result.isSuccess()) {
                    resultArea.setText("Saldo de la cuenta " + cuenta + ": $" +
                            String.format("%.2f", result.getValue()));
                } else {
                    resultArea.setText("Error: " + result.getError());
                }
            });
        });
    }

    private void handleConsignar(JComboBox<String> cuentaCombo, JTextField montoField) {
        String cuenta = (String) cuentaCombo.getSelectedItem();
        String montoTexto = montoField.getText();

        if (cuenta == null || montoTexto.isEmpty()) {
            showError("Complete todos los campos");
            return;
        }

        try {
            double monto = Double.parseDouble(montoTexto);
            if (monto <= 0) {
                showError("El monto debe ser mayor a cero");
                return;
            }

            controller.consignar(cuenta, monto, result -> {
                SwingUtilities.invokeLater(() -> {
                    if (result.isSuccess()) {
                        resultArea.setText("Consignación exitosa!\n" +
                                "Cuenta: " + cuenta + "\n" +
                                "Monto: $" + monto + "\n" +
                                "Nuevo saldo disponible");
                        montoField.setText("");
                        loadAccounts(); // Actualizar tabla
                    } else {
                        resultArea.setText("Error: " + result.getError());
                    }
                });
            });

        } catch (NumberFormatException e) {
            showError("Monto inválido");
        }
    }

    private void handleRetirar(JComboBox<String> cuentaCombo, JTextField montoField) {
        String cuenta = (String) cuentaCombo.getSelectedItem();
        String montoTexto = montoField.getText();

        if (cuenta == null || montoTexto.isEmpty()) {
            showError("Complete todos los campos");
            return;
        }

        try {
            double monto = Double.parseDouble(montoTexto);
            if (monto <= 0) {
                showError("El monto debe ser mayor a cero");
                return;
            }

            controller.retirar(cuenta, monto, result -> {
                SwingUtilities.invokeLater(() -> {
                    if (result.isSuccess()) {
                        resultArea.setText("Retiro exitoso!\n" +
                                "Cuenta: " + cuenta + "\n" +
                                "Monto: $" + monto + "\n" +
                                "Nuevo saldo disponible");
                        montoField.setText("");
                        loadAccounts(); // Actualizar tabla
                    } else {
                        resultArea.setText("Error: " + result.getError());
                    }
                });
            });

        } catch (NumberFormatException e) {
            showError("Monto inválido");
        }
    }

    private void handleTransferir(JComboBox<String> desdeCombo, JComboBox<String> haciaCombo, JTextField montoField) {
        String desde = (String) desdeCombo.getSelectedItem();
        String hacia = (String) haciaCombo.getSelectedItem();
        String montoTexto = montoField.getText();

        if (desde == null || hacia == null || montoTexto.isEmpty()) {
            showError("Complete todos los campos");
            return;
        }

        if (desde.equals(hacia)) {
            showError("No puede transferir a la misma cuenta");
            return;
        }

        try {
            double monto = Double.parseDouble(montoTexto);
            if (monto <= 0) {
                showError("El monto debe ser mayor a cero");
                return;
            }

            controller.transferir(desde, hacia, monto, result -> {
                SwingUtilities.invokeLater(() -> {
                    if (result.isSuccess()) {
                        resultArea.setText("Transferencia exitosa!\n" +
                                "De: " + desde + "\n" +
                                "A: " + hacia + "\n" +
                                "Monto: $" + monto + "\n" +
                                "Fecha: " + result.getValue().getTimestamp());
                        montoField.setText("");
                        loadAccounts(); // Actualizar saldos
                    } else {
                        resultArea.setText("Error: " + result.getError());
                    }
                });
            });

        } catch (NumberFormatException e) {
            showError("Monto inválido");
        }
    }

    public void setWelcomeMessage(String username) {
        welcomeLabel.setText("Bienvenido, " + username);
    }

    private void loadAccounts() {
        controller.loadAccounts(accounts -> {
            SwingUtilities.invokeLater(() -> {
                DefaultTableModel model = (DefaultTableModel) accountsTable.getModel();
                model.setRowCount(0);

                // Limpiar todos los combobox
                accountCombo.removeAllItems();

                // Obtener referencia a los combobox de los otros paneles
                Component[] components = operacionesPanel.getComponents();
                for (Component comp : components) {
                    if (comp instanceof JPanel) {
                        limpiarYLLenarCombobox((JPanel) comp, accounts);
                    }
                }

                // Llenar tabla y combobox principal
                for (Account account : accounts) {
                    model.addRow(new Object[]{
                            account.getAccountNumber(),
                            account.getType().toString(),
                            String.format("$%.2f", account.getBalance())
                    });
                    accountCombo.addItem(account.getAccountNumber());
                }

                // Actualizar área de resultados
                resultArea.setText("Cuentas actualizadas correctamente");
            });
        });
    }

    private void limpiarYLLenarCombobox(JPanel panel, List<Account> accounts) {
        Component[] components = panel.getComponents();
        for (Component comp : components) {
            if (comp instanceof JComboBox) {
                @SuppressWarnings("unchecked")
                JComboBox<String> comboBox = (JComboBox<String>) comp;
                comboBox.removeAllItems();
                for (Account account : accounts) {
                    comboBox.addItem(account.getAccountNumber());
                }
            }
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
