package com.isil.edu.pe.spedidos.client.supervision;

public class SupervisionApiException extends RuntimeException {

    private final int statusCode;

    public SupervisionApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public SupervisionApiException(int statusCode, String message, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
