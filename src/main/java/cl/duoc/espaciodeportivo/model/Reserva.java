package cl.duoc.espaciodeportivo.model;

import java.time.LocalDate;

public abstract class Reserva implements Promocionable {
    private int idReserva;
    private Usuario usuario;
    private LocalDate fecha;
    private int horaInicio;
    private int duracionHoras;
    private double valorBase;

    public Reserva() {
    }

    public Reserva(int idReserva, Usuario usuario, LocalDate fecha, int horaInicio, int duracionHoras, double valorBase) {
        this.idReserva = idReserva;
        this.usuario = usuario;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.duracionHoras = duracionHoras;
        this.valorBase = valorBase;
    }

    public abstract double calcularMontoTotal();
    public abstract String getTipoCancha();
    public abstract String getDetalleEspecifico();

    public double calcularSubtotalBase() {
        return this.valorBase * this.duracionHoras;
    }

    public double calcularSubtotalBase(double recargoExtraPorcentaje) {
        double base = calcularSubtotalBase();
        return base + (base * recargoExtraPorcentaje);
    }

    @Override
    public boolean aplicaHorarioValle() {
        return this.horaInicio >= 10 && this.horaInicio <= 16;
    }

    @Override
    public double calcularMontoFinalConDescuento() {
        double total = calcularMontoTotal();
        if (aplicaHorarioValle()) {
            total -= total * DESCUENTO_HORARIO_VALLE;
        }
        return total;
    }

    public int getIdReserva() { return idReserva; }
    public void setIdReserva(int idReserva) { this.idReserva = idReserva; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public int getHoraInicio() { return horaInicio; }
    public void setHoraInicio(int horaInicio) { this.horaInicio = horaInicio; }

    public int getDuracionHoras() { return duracionHoras; }
    public void setDuracionHoras(int duracionHoras) { this.duracionHoras = duracionHoras; }

    public double getValorBase() { return valorBase; }
    public void setValorBase(double valorBase) { this.valorBase = valorBase; }
}