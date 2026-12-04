package es.ugr.dss.dssshop.api;

import retrofit2.*;

import java.util.function.Consumer;

public final class Result {
    public static <T> void run(Call<T> call, Consumer<T> success, Consumer<String> failure) {
        call.enqueue(new Callback<T>() {
            public void onResponse(Call<T> c, Response<T> r) {
                if (r.isSuccessful()) success.accept(r.body());
                else failure.accept(message(r.code()));
            }

            public void onFailure(Call<T> c, Throwable t) {
                failure.accept("Error de conexión o respuesta no válida. Comprueba el backend.");
            }
        });
    }

    private static String message(int c) {
        switch (c) {
            case 401:
                return "401 - Credenciales incorrectas o requeridas";
            case 403:
                return "403 - No tienes permiso";
            case 404:
                return "404 - Producto o servicio no encontrado";
            case 409:
                return "409 - Producto eliminado o stock insuficiente";
            case 400:
                return "400 - Datos no válidos";
            default:
                return "Error HTTP " + c;
        }
    }
}

