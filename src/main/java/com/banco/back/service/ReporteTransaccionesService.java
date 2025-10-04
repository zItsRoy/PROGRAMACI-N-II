package com.banco.service;

import com.banco.API.ReporteTransaccionesAPI;
import java.util.Scanner;

public class ReporteTransaccionesService {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ReporteTransaccionesAPI api = new ReporteTransaccionesAPI();

        while (true) {
            System.out.println("\n=== MENÚ BANCO ===");
            System.out.println("1. Generar Reporte de Transacciones");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            int opcion = sc.nextInt();

            if (opcion == 1) {
                String jsonReporte = api.obtenerReporteTransacciones();
                api.imprimirReporte(jsonReporte);
            } else if (opcion == 0) {
                System.out.println("👋 Saliendo del sistema...");
                break;
            } else {
                System.out.println("⚠ Opción inválida, intente de nuevo.");
            }
        }

        sc.close();
    }
}
