package com.laesquina.dominio.excepciones;

/**
 * Se lanza cuando una operación incumple una regla de negocio (RN1 a RN7),
 * por ejemplo dejar el stock en negativo o registrar un ajuste sin motivo.
 * Es una excepción no verificada, por lo que Spring revierte la transacción
 * en curso y la capa web muestra el mensaje al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
