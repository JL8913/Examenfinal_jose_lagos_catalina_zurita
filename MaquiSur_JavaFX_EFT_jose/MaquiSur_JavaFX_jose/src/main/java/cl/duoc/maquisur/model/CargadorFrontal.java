package cl.duoc.maquisur.model;

import cl.duoc.maquisur.exception.ValidacionException;

public class CargadorFrontal extends Maquinaria {
    private double capacidadBalde;
    private String tipoNeumatico;

    public CargadorFrontal(String codigo, String modelo, double horasUso, int potenciaHp,
                           EstadoMaquina estado, Cliente cliente,
                           double capacidadBalde, String tipoNeumatico) throws ValidacionException {
        super(codigo, modelo, horasUso, potenciaHp, estado, cliente);
        setCapacidadBalde(capacidadBalde);
        setTipoNeumatico(tipoNeumatico);
    }

    public double getCapacidadBalde() { return capacidadBalde; }

    public void setCapacidadBalde(double capacidadBalde) throws ValidacionException {
        if (capacidadBalde < 1.0 || capacidadBalde > 8.0) {
            throw new ValidacionException("La capacidad del balde debe estar entre 1.0 y 8.0 m³.");
        }
        this.capacidadBalde = capacidadBalde;
    }

    public String getTipoNeumatico() { return tipoNeumatico; }

    public void setTipoNeumatico(String tipoNeumatico) throws ValidacionException {
        if (tipoNeumatico == null || (!tipoNeumatico.equalsIgnoreCase("Industrial") && !tipoNeumatico.equalsIgnoreCase("Minero"))) {
            throw new ValidacionException("Debe seleccionar un tipo de neumático válido (Industrial o Minero).");
        }
        this.tipoNeumatico = tipoNeumatico.equalsIgnoreCase("Industrial") ? "Industrial" : "Minero";
    }

    @Override
    public double calcularCostoServicio() {
        double costo = 120000;
        if (capacidadBalde > 3.0) {
            costo += 24000;
        }
        return costo;
    }

    @Override
    public String getTipo() { return "Cargador Frontal"; }

    @Override
    public String getDetalleEspecifico() {
        return String.format("Balde: %.1f m³ | Neumático: %s", capacidadBalde, tipoNeumatico);
    }
}
