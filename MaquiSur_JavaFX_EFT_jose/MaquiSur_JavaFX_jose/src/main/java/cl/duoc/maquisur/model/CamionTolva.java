package cl.duoc.maquisur.model;

import cl.duoc.maquisur.exception.ValidacionException;

public class CamionTolva extends Maquinaria implements Certificable {
    private double capacidadCarga;
    private int cantidadEjes;
    private boolean certificacionVigente;

    public CamionTolva(String codigo, String modelo, double horasUso, int potenciaHp,
                       EstadoMaquina estado, Cliente cliente,
                       double capacidadCarga, int cantidadEjes, boolean certificacionVigente) throws ValidacionException {
        super(codigo, modelo, horasUso, potenciaHp, estado, cliente);
        setCapacidadCarga(capacidadCarga);
        setCantidadEjes(cantidadEjes);
        this.certificacionVigente = certificacionVigente;
    }

    public double getCapacidadCarga() { return capacidadCarga; }

    public void setCapacidadCarga(double capacidadCarga) throws ValidacionException {
        if (capacidadCarga < 10.0 || capacidadCarga > 40.0) {
            throw new ValidacionException("La capacidad de carga debe estar entre 10.0 y 40.0 toneladas.");
        }
        this.capacidadCarga = capacidadCarga;
    }

    public int getCantidadEjes() { return cantidadEjes; }

    public void setCantidadEjes(int cantidadEjes) throws ValidacionException {
        if (cantidadEjes < 2 || cantidadEjes > 4) {
            throw new ValidacionException("La cantidad de ejes debe estar entre 2 y 4.");
        }
        this.cantidadEjes = cantidadEjes;
    }

    @Override
    public double calcularCostoServicio() {
        return 110000 + (15000 * cantidadEjes);
    }

    @Override
    public boolean tieneCertificacionVigente() { return certificacionVigente; }

    @Override
    public void aprobarCertificacion() { this.certificacionVigente = true; }

    @Override
    public String getTipo() { return "Camión Tolva"; }

    @Override
    public String getDetalleEspecifico() {
        return String.format("Carga: %.1f t | Ejes: %d", capacidadCarga, cantidadEjes);
    }
}
