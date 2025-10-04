package com.banco.API;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.http.*;

/**
 * Clase que se conecta a un endpoint remoto para obtener
 * un reporte de transacciones en formato JSON.
 */
public class ReporteTransaccionesAPI {

    private static final String API_URL = "https://api.mocki.io/v2/79fb05cb";

    public String obtenerReporteTransacciones() {
        StringBuilder response = new StringBuilder();
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                throw new RuntimeException("Error HTTP: " + conn.getResponseCode());
            }

            BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
            String output;
            while ((output = br.readLine()) != null) {
                response.append(output);
            }
            conn.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return response.toString();
    }

    public void imprimirReporte(String json) {
        JSONObject reporte = new JSONObject(json);
        JSONArray transacciones = reporte.getJSONArray("transacciones");

        System.out.println("📊 REPORTE DE TRANSACCIONES");
        System.out.println("Fecha de generación: " + reporte.getString("fecha"));
        System.out.println("Total transacciones: " + reporte.getInt("total"));

        for (int i = 0; i < transacciones.length(); i++) {
            JSONObject tx = transacciones.getJSONObject(i);
            System.out.println("➡ Cuenta: " + tx.getString("cuenta"));
            System.out.println("   Tipo: " + tx.getString("tipo"));
            System.out.println("   Monto: " + tx.getDouble("monto"));
            System.out.println("   Detalle: " + tx.getString("detalle"));
            System.out.println("   Fecha: " + tx.getString("fecha"));
        }
    }
}
