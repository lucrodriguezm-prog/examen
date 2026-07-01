package com.tienda.notificacion_service.exception;

public class ErrorResponse {
    private int status;
    private String mensaje;
    private long timestamp;

    public ErrorResponse(int status, String mensaje, long timestamp) {
        this.status = status;
        this.mensaje = mensaje;
        this.timestamp = timestamp;
    }

    public int getStatus() { return status; }
    public String getMensaje() { return mensaje; }
    public long getTimestamp() { return timestamp; }
}
