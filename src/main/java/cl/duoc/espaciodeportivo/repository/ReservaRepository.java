package cl.duoc.espaciodeportivo.repository;

import cl.duoc.espaciodeportivo.dao.PersistenciaException;
import cl.duoc.espaciodeportivo.dao.ReservaDAO;
import cl.duoc.espaciodeportivo.model.Reserva;
import cl.duoc.espaciodeportivo.model.Usuario;

import java.util.List;

public class ReservaRepository {
    private final ReservaDAO dao;

    public ReservaRepository(ReservaDAO dao) {
        this.dao = dao;
    }

    public List<Reserva> obtenerTodas() throws PersistenciaException {
        return dao.listarTodas();
    }

    public List<Usuario> obtenerUsuarios() throws PersistenciaException {
        return dao.listarUsuarios();
    }

    public void guardar(Reserva reserva) throws PersistenciaException {
        dao.insertar(reserva);
    }

    public void editar(Reserva reserva) throws PersistenciaException {
        dao.actualizar(reserva);
    }

    public void eliminar(int idReserva) throws PersistenciaException {
        dao.eliminar(idReserva);
    }
}