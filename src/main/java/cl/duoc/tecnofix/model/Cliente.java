package cl.duoc.tecnofix.model;

import java.util.Objects;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) throws ValidacionException {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public final void setRut(String rut) throws ValidacionException {
        if (rut == null || !rut.trim().matches("^[0-9]{7,8}-[0-9Kk]$")) {
            throw new ValidacionException("El RUT debe tener formato válido sin puntos y con guion (ej: 18456789-2).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public final void setNombreCompleto(String nombreCompleto) throws ValidacionException {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new ValidacionException("El nombre completo del cliente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public final void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || !telefono.trim().matches("^[0-9]{9}$")) {
            throw new ValidacionException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = telefono.trim();
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente cliente)) return false;
        return Objects.equals(rut, cliente.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}
