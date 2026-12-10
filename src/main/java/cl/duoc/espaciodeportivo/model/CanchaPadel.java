package cl.duoc.espaciodeportivo.model;

import java.time.LocalDate;

public class CanchaPadel extends Reserva {
    private boolean esTechada;
    private int cantidadPaletas;

    public CanchaPadel() {
        super();
    }

    public CanchaPadel(int idReserva, Usuario usuario, LocalDate fecha, int horaInicio,
                       int duracionHoras, double valorBase, boolean esTechada, int cantidadPaletas) {
        super(idReserva, usuario, fecha, horaInicio, duracionHoras, valorBase);
        this.esTechada = esTechada;
        this.cantidadPaletas = cantidadPaletas;
    }

    @Override
    public double calcularMontoTotal() {
        double monto = calcularSubtotalBase();
        if (esTechada) {
            monto += 4000;
        }
        monto += cantidadPaletas * 2500;
        return monto;
    }

    @Override
    public String getTipoCancha() {
        return "PADEL";
    }

    @Override
    public String getDetalleEspecifico() {
        return (esTechada ? "Techada" : "Aire libre") + " | Paletas: " + cantidadPaletas;
    }

    public boolean isEsTechada() { return esTechada; }
    public void setEsTechada(boolean esTechada) { this.esTechada = esTechada; }

    public int getCantidadPaletas() { return cantidadPaletas; }
    public void setCantidadPaletas(int cantidadPaletas) { this.cantidadPaletas = cantidadPaletas; }
}