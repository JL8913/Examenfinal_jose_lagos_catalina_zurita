package cl.duoc.maquisur.model;

import cl.duoc.maquisur.exception.ValidacionException;

public class Cliente {
    private String rut;
    private String nombreRazonSocial;
    private String telefono;

    public Cliente(String rut, String nombreRazonSocial, String telefono) throws ValidacionException {
        setRut(rut);
        setNombreRazonSocial(nombreRazonSocial);
        setTelefono(telefono);
    }

    public String getRut() { return rut; }

    public void setRut(String rut) throws ValidacionException {
        if (rut == null || rut.trim().isEmpty()) {
            throw new ValidacionException("El campo RUT es obligatorio y no puede quedar vacío.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!limpio.matches("^[0-9]{1,2}?[0-9]{3}?[0-9]{3}-[0-9K]$") && !limpio.matches("^[0-9]{7,8}-[0-9K]$")) {
            throw new ValidacionException("El RUT ingresado no tiene un formato válido o ya está registrado.");
        }
        this.rut = limpio;
    }

    public String getNombreRazonSocial() { return nombreRazonSocial; }

    public void setNombreRazonSocial(String nombreRazonSocial) throws ValidacionException {
        if (nombreRazonSocial == null || nombreRazonSocial.trim().isEmpty()) {
            throw new ValidacionException("El campo Nombre o Razón Social es obligatorio y no puede quedar vacío.");
        }
        this.nombreRazonSocial = nombreRazonSocial.trim();
    }

    public String getTelefono() { return telefono; }

    public void setTelefono(String telefono) throws ValidacionException {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new ValidacionException("El campo Teléfono de contacto es obligatorio y no puede quedar vacío.");
        }
        String limpio = telefono.trim();
        if (!limpio.matches("d{9}$")) {
            throw new ValidacionException("El teléfono de contacto debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = limpio;
    }

    @Override
    public String toString() {
        return nombreRazonSocial + " (" + rut + ")";
    }
}
