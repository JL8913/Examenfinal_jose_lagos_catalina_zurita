package cl.duoc.maquisur.model;

import cl.duoc.maquisur.exception.ValidacionException;

public abstract class Maquinaria {
    private String codigo;
    private String modelo;
    private double horasUso;
    private int potenciaHp;
    private EstadoMaquina estado;
    private Cliente cliente;

    public Maquinaria(String codigo, String modelo, double horasUso, int potenciaHp,
                      EstadoMaquina estado, Cliente cliente) throws ValidacionException {
        setCodigo(codigo);
        setModelo(modelo);
        setHorasUso(horasUso);
        setPotenciaHp(potenciaHp);
        setEstado(estado);
        this.cliente = cliente;
    }

    public String getCodigo() { return codigo; }

    public void setCodigo(String codigo) throws ValidacionException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("El campo Código identificador es obligatorio y no puede quedar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!limpio.matches("^MAQ-d{4}$")) {
            throw new ValidacionException("El código debe respetar el formato MAQ-0000 (ejemplo: MAQ-1024) y no debe existir previamente en el sistema.");
        }
        this.codigo = limpio;
    }

    public String getModelo() { return modelo; }

    public void setModelo(String modelo) throws ValidacionException {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new ValidacionException("El campo Modelo es obligatorio y no puede quedar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public double getHorasUso() { return horasUso; }

    public void setHorasUso(double horasUso) throws ValidacionException {
        if (horasUso < 0 || horasUso > 20000) {
            throw new ValidacionException("Las horas de uso acumuladas deben estar entre 0 y 20.000.");
        }
        this.horasUso = horasUso;
    }

    public int getPotenciaHp() { return potenciaHp; }

    public void setPotenciaHp(int potenciaHp) throws ValidacionException {
        if (potenciaHp <= 0) {
            throw new ValidacionException("La potencia debe ser un valor numérico mayor a 0 HP.");
        }
        this.potenciaHp = potenciaHp;
    }

    public EstadoMaquina getEstado() { return estado; }

    public void setEstado(EstadoMaquina estado) throws ValidacionException {
        if (estado == null) {
            throw new ValidacionException("El campo Estado es obligatorio y no puede quedar vacío.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public abstract double calcularCostoServicio();

    // Sobrecarga de método (IE 1.2.1)
    public double calcularCostoServicio(int cantidadHoras) {
        return calcularCostoServicio() * Math.max(1, cantidadHoras);
    }

    public abstract String getTipo();
    public abstract String getDetalleEspecifico();

    public String getClienteNombre() {
        return cliente != null ? cliente.getNombreRazonSocial() : "Sin asignar";
    }

    public String getCertificacionTexto() {
        if (this instanceof Certificable c) {
            return c.tieneCertificacionVigente() ? "Vigente" : "Pendiente";
        }
        return "No aplica";
    }
}
