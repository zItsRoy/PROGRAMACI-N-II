package com.banco.back.service;

import com.banco.back.model.Account;
import com.banco.back.model.Transaction;
import com.banco.back.model.TransactionStatus;
import com.banco.back.model.User;
import com.banco.back.util.Result;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class BancoService {
    // Datos en memoria con concurrencia
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();
    private User currentUser;

    public BancoService() {
        // Datos de prueba
        initializeSampleData();
    }

    private void initializeSampleData() {
        User user1 = new User("admin", "123", "admin@banco.com");
        User user2 = new User("user", "123", "user@banco.com");

        users.put("admin", user1);
        users.put("user", user2);

        // Agregar todas las cuentas al mapa de accounts
        for (Account acc : user1.getAccounts()) {
            accounts.put(acc.getAccountNumber(), acc);
        }
        for (Account acc : user2.getAccounts()) {
            accounts.put(acc.getAccountNumber(), acc);
        }
    }

    // REACTIVO + CONCURRENCIA - Login
    public Mono<Result<User>> login(String username, String password) {
        return Mono.fromCallable(() -> {
                    User user = users.get(username);
                    if (user != null && user.getPassword().equals(password)) {
                        currentUser = user;
                        return Result.success(user);
                    }
                    return Result.<User>failure("Credenciales inválidas");
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    // REACTIVO + PARALELISMO - Obtener cuentas
    public Flux<Account> getCurrentUserAccounts() {
        if (currentUser == null) {
            return Flux.empty();
        }

        return Flux.fromIterable(currentUser.getAccounts())
                .parallel()
                .runOn(Schedulers.parallel())
                .sequential();
    }

    // CONSULTAR SALDO - REACTIVO
    public Mono<Result<Double>> consultarSaldo(String accountNumber) {
        return Mono.fromCallable(() -> {
                    Account account = accounts.get(accountNumber);
                    if (account == null) {
                        return Result.<Double>failure("Cuenta no encontrada: " + accountNumber);
                    }
                    return Result.success(account.getBalance());
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    // CONSIGNAR - REACTIVO + CONCURRENCIA
    public Mono<Result<Transaction>> consignar(String accountNumber, double amount) {
        return Mono.fromCallable(() -> {
                    Account account = accounts.get(accountNumber);
                    if (account == null) {
                        return Result.<Transaction>failure("Cuenta no encontrada: " + accountNumber);
                    }
                    if (amount <= 0) {
                        return Result.<Transaction>failure("El monto debe ser mayor a cero");
                    }

                    // Procesar consignación
                    account.setBalance(account.getBalance() + amount);

                    Transaction transaction = new Transaction("CONSIGNACIÓN", accountNumber, amount);
                    transaction.setDescription("Consignación a la cuenta");
                    transaction.setStatus(TransactionStatus.COMPLETED);

                    // Agregar a historial
                    account.getTransactions().add(transaction);

                    return Result.success(transaction);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    // RETIRAR - REACTIVO + CONCURRENCIA
    public Mono<Result<Transaction>> retirar(String accountNumber, double amount) {
        return Mono.fromCallable(() -> {
                    Account account = accounts.get(accountNumber);
                    if (account == null) {
                        return Result.<Transaction>failure("Cuenta no encontrada: " + accountNumber);
                    }
                    if (amount <= 0) {
                        return Result.<Transaction>failure("El monto debe ser mayor a cero");
                    }
                    if (account.getBalance() < amount) {
                        return Result.<Transaction>failure("Saldo insuficiente. Saldo actual: $" + account.getBalance());
                    }

                    // Procesar retiro
                    account.setBalance(account.getBalance() - amount);

                    Transaction transaction = new Transaction(accountNumber, "RETIRO", amount);
                    transaction.setDescription("Retiro de la cuenta");
                    transaction.setStatus(TransactionStatus.COMPLETED);

                    // Agregar a historial
                    account.getTransactions().add(transaction);

                    return Result.success(transaction);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    // TRANSFERIR - REACTIVO + CONCURRENCIA
    public Mono<Result<Transaction>> transferir(String fromAccount, String toAccount, double amount) {
        return Mono.fromCallable(() -> {
                    Account from = accounts.get(fromAccount);
                    Account to = accounts.get(toAccount);

                    if (from == null) {
                        return Result.<Transaction>failure("Cuenta origen no encontrada: " + fromAccount);
                    }
                    if (to == null) {
                        return Result.<Transaction>failure("Cuenta destino no encontrada: " + toAccount);
                    }
                    if (from.getBalance() < amount) {
                        return Result.<Transaction>failure("Saldo insuficiente. Saldo actual: $" + from.getBalance());
                    }
                    if (amount <= 0) {
                        return Result.<Transaction>failure("El monto debe ser mayor a cero");
                    }

                    // Procesar transferencia
                    from.setBalance(from.getBalance() - amount);
                    to.setBalance(to.getBalance() + amount);

                    Transaction transaction = new Transaction(fromAccount, toAccount, amount);
                    transaction.setStatus(TransactionStatus.COMPLETED);

                    // Agregar a historial de ambas cuentas
                    from.getTransactions().add(transaction);
                    to.getTransactions().add(transaction);

                    return Result.success(transaction);
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    // === NUEVO MÉTODO PARA OBTENER TRANSACCIONES ===
    public Flux<Transaction> obtenerTransacciones(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account != null) {
            // Devolver historial real de la cuenta
            return Flux.fromIterable(account.getTransactions());
        }

        // Si no existe la cuenta, devolvemos un mock con constructor extendido
        List<Transaction> mock = List.of(
                new Transaction(accountNumber, "CAJA", 50000,
                        "Consignación en efectivo", LocalDateTime.now().minusDays(2), TransactionStatus.COMPLETED),
                new Transaction(accountNumber, "CAJERO", -20000,
                        "Retiro en cajero automático", LocalDateTime.now().minusDays(1), TransactionStatus.COMPLETED),
                new Transaction(accountNumber, "987654", -10000,
                        "Transferencia enviada", LocalDateTime.now(), TransactionStatus.COMPLETED),
                new Transaction("987654", accountNumber, 15000,
                        "Transferencia recibida", LocalDateTime.now(), TransactionStatus.COMPLETED)
        );

        return Flux.fromIterable(mock);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }
}
