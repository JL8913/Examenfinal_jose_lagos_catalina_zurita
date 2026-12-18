package cl.duoc.maquisur.model;

import cl.duoc.maquisur.exception.ValidacionException;

public class Excavadora extends Maquinaria implements Certificable {
    private double pesoOperativo;
    private String tipoTrenRodaje;
    private boolean certificacionVigente;

    public Excavadora(String codigo, String modelo, double horasUso, int potenciaHp,
                      EstadoMaquina estado, Cliente cliente,
                      double pesoOperativo, String tipoTrenRodaje, boolean certificacionVigente) throws ValidacionException {
        super(codigo, modelo, horasUso, potenciaHp, estado, cliente);
        setPesoOperativo(pesoOperativo);
        setTipoTrenRodaje(tipoTrenRodaje);
        this.certificacionVigente = certificacionVigente;
    }

    public double getPesoOperativo() { return pesoOperativo; }

    public void setPesoOperativo(double pesoOperativo) throws ValidacionException {
        if (pesoOperativo < 5.0 || pesoOperativo > 50.0) {
            throw new ValidacionException("El peso operativo debe estar entre 5.0 y 50.0 toneladas.");
        }
        this.pesoOperativo = pesoOperativo;
    }

    public String getTipoTrenRodaje() { return tipoTrenRodaje; }

    public void setTipoTrenRodaje(String tipoTrenRodaje) throws ValidacionException {
        if (tipoTrenRodaje == null || (!tipoTrenRodaje.equalsIgnoreCase("Orugas") && !tipoTrenRodaje.equalsIgnoreCase("Ruedas"))) {
            throw new ValidacionException("Debe seleccionar un tipo de tren de rodaje válido (Orugas o Ruedas).");
        }
        this.tipoTrenRodaje = tipoTrenRodaje.equalsIgnoreCase("Orugas") ? "Orugas" : "Ruedas";
    }

    @Override
    public double calcularCostoServicio() {
        double costo = 150000;
        if ("Orugas".equalsIgnoreCase(tipoTrenRodaje)) {
            costo += 20000;
        }
        return costo;
    }

    @Override
    public boolean tieneCertificacionVigente() { return certificacionVigente; }

    @Override
    public void aprobarCertificacion() { this.certificacionVigente = true; }

    @Override
    public String getTipo() { return "Excavadora"; }

    @Override
    public String getDetalleEspecifico() {
        return String.format("Peso: %.1f t | Rodaje: %s", pesoOperativo, tipoTrenRodaje);
    }
}
