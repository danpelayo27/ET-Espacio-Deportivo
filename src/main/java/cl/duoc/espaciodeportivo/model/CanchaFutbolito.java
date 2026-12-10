package cl.duoc.espaciodeportivo.model;

import java.time.LocalDate;

public class CanchaFutbolito extends Reserva {
    private String tipoSuperficie;
    private boolean incluyeBalonPetos;

    public CanchaFutbolito() {
        super();
    }

    public CanchaFutbolito(int idReserva, Usuario usuario, LocalDate fecha, int horaInicio,
                           int duracionHoras, double valorBase, String tipoSuperficie, boolean incluyeBalonPetos) {
        super(idReserva, usuario, fecha, horaInicio, duracionHoras, valorBase);
        this.tipoSuperficie = tipoSuperficie;
        this.incluyeBalonPetos = incluyeBalonPetos;
    }

    @Override
    public double calcularMontoTotal() {
        double monto = "NATURAL".equalsIgnoreCase(tipoSuperficie)
                ? calcularSubtotalBase(0.10)
                : calcularSubtotalBase();
        if (incluyeBalonPetos) {
            monto += 5000;
        }
        return monto;
    }

    @Override
    public String getTipoCancha() {
        return "FUTBOLITO";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Superficie: " + tipoSuperficie + (incluyeBalonPetos ? " + Balón/Petos" : "");
    }

    public String getTipoSuperficie() { return tipoSuperficie; }
    public void setTipoSuperficie(String tipoSuperficie) { this.tipoSuperficie = tipoSuperficie; }

    public boolean isIncluyeBalonPetos() { return incluyeBalonPetos; }
    public void setIncluyeBalonPetos(boolean incluyeBalonPetos) { this.incluyeBalonPetos = incluyeBalonPetos; }
}
