package cl.duoc.espaciodeportivo.model;

public interface Promocionable {
    double DESCUENTO_HORARIO_VALLE = 0.15;

    boolean aplicaHorarioValle();
    double calcularMontoFinalConDescuento();
}
