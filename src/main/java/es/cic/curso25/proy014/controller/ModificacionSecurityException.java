package es.cic.curso25.proy014.controller;

public class ModificacionSecurityException extends RuntimeException {

    public ModificacionSecurityException() {
        super("Intendo de modificacion en la creación");
    }
    public ModificacionSecurityException(String mensaje) {
        super(mensaje);
    }
    public ModificacionSecurityException(String mensaje, Throwable throwable) {
        super(mensaje, throwable);
    }
    
}
