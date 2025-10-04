package com.banco.front.controller;

import com.banco.back.model.Account;
import com.banco.back.model.Transaction;
import com.banco.back.model.User;
import com.banco.back.service.BancoService;
import com.banco.back.util.Result;
import com.banco.front.view.MainFrame;

import java.util.List;
import java.util.function.Consumer;

public class BancoController {
    private MainFrame view;
    private BancoService bancoService;

    public BancoController(MainFrame view) {
        this.view = view;
        this.bancoService = new BancoService();
    }

    public void login(String username, String password, Consumer<Result<User>> callback) {
        bancoService.login(username, password)
                .subscribe(result -> callback.accept(result));
    }

    public void loadAccounts(Consumer<List<Account>> callback) {
        bancoService.getCurrentUserAccounts()
                .collectList()
                .subscribe(accounts -> callback.accept(accounts));
    }

    // === MÉTODOS EXISTENTES ===
    public void consultarSaldo(String accountNumber, Consumer<Result<Double>> callback) {
        bancoService.consultarSaldo(accountNumber)
                .subscribe(result -> callback.accept(result));
    }

    public void consignar(String accountNumber, double amount, Consumer<Result<Transaction>> callback) {
        bancoService.consignar(accountNumber, amount)
                .subscribe(result -> callback.accept(result));
    }

    public void retirar(String accountNumber, double amount, Consumer<Result<Transaction>> callback) {
        bancoService.retirar(accountNumber, amount)
                .subscribe(result -> callback.accept(result));
    }

    public void transferir(String fromAccount, String toAccount, double amount, Consumer<Result<Transaction>> callback) {
        bancoService.transferir(fromAccount, toAccount, amount)
                .subscribe(result -> callback.accept(result));
    }

    // === NUEVO MÉTODO PARA REPORTE DE TRANSACCIONES ===
    public void obtenerTransacciones(String accountNumber, Consumer<Result<List<Transaction>>> callback) {
        bancoService.obtenerTransacciones(accountNumber)
                .collectList() // Convertir Flux<Transaction> -> Mono<List<Transaction>>
                .subscribe(
                        transacciones -> callback.accept(Result.success(transacciones)),
                        error -> callback.accept(Result.failure("Error al obtener transacciones: " + error.getMessage()))
                );
    }

    public void showDashboard() {
        view.showDashboard();
    }

    public void logout() {
        bancoService.logout();
        view.showLogin();
    }

    public String getCurrentUsername() {
        User user = bancoService.getCurrentUser();
        return user != null ? user.getUsername() : "";
    }
}

