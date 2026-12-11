package cl.duoc.espaciodeportivo.dao;

import cl.duoc.espaciodeportivo.model.Reserva;
import cl.duoc.espaciodeportivo.model.Usuario;
import java.util.List;

public interface ReservaDAO {
    List<Reserva> listarTodas() throws PersistenciaException;
    List<Usuario> listarUsuarios() throws PersistenciaException;
    void insertar(Reserva reserva) throws PersistenciaException;
    void actualizar(Reserva reserva) throws PersistenciaException;
    void eliminar(int idReserva) throws PersistenciaException;
}