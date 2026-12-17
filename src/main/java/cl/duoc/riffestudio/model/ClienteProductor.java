package cl.duoc.riffestudio.model;

import cl.duoc.riffestudio.exception.ValidacionException;
import java.util.Objects;

public class ClienteProductor {
    private String rut;
    private String nombreContacto;
    private String telefono;

    public ClienteProductor(String rut, String nombreContacto, String telefono) throws ValidacionException {
        setRut(rut);
        setNombreContacto(nombreContacto);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El RUT del cliente/productor no puede estar vacío.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!limpio.matches("^[0-9]{1,2}\\.?[0-9]{3}\\.?[0-9]{3}-[0-9K]$")) {
            throw new ValidacionException("El RUT debe tener un formato válido (ejemplo: 17.452.890-3 o 17452890-3).");
        }
        this.rut = limpio;
    }

    public String getNombreContacto() { return nombreContacto; }

    public void setNombreContacto(String nombreContacto) throws ValidacionException {
        if (nombreContacto == null || nombreContacto.trim().isEmpty()) {
            throw new ValidacionException("El nombre de contacto no puede estar vacío.");
        }
        this.nombreContacto = nombreContacto.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ValidacionException("El teléfono de contacto no puede estar vacío.");
        }
        String limpio = telefono.trim();
        if (!limpio.matches("^[+0-9 ()-]{7,20}$")) {
            throw new ValidacionException("Ingrese un teléfono válido (entre 7 y 20 caracteres numéricos/separadores).");
        }
        this.telefono = limpio;
    }

    @Override
    public String toString() {
        return nombreContacto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ClienteProductor that)) return false;
        return Objects.equals(rut, that.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}
