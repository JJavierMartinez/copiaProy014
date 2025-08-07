package es.cic.curso25.proy014.controller;

public class CreacionSecurityException extends RuntimeException{

    public CreacionSecurityException() {
        super("Intendo de creación en la modificación");
    }
    public CreacionSecurityException(String mensaje) {
        super(mensaje);
    }
    public CreacionSecurityException(String mensaje, Throwable throwable) {
        super(mensaje, throwable);
    }
    
}
