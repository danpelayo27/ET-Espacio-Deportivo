package cl.duoc.espaciodeportivo.dao;

import cl.duoc.espaciodeportivo.conexion.ConexionBD;
import cl.duoc.espaciodeportivo.model.CanchaFutbolito;
import cl.duoc.espaciodeportivo.model.CanchaPadel;
import cl.duoc.espaciodeportivo.model.Reserva;
import cl.duoc.espaciodeportivo.model.Usuario;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ReservaMySQLDAO implements ReservaDAO {

    @Override
    public List<Usuario> listarUsuarios() throws PersistenciaException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre, telefono, perfil FROM usuario ORDER BY nombre";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Usuario(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("perfil")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("Error al listar usuarios desde MySQL: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Reserva> listarTodas() throws PersistenciaException {
        List<Reserva> lista = new ArrayList<>();
        String sql = """
                SELECT r.id_reserva, r.tipo_cancha, r.fecha, r.hora_inicio, r.duracion_horas, r.valor_base,
                       u.rut, u.nombre, u.telefono, u.perfil,
                       f.tipo_superficie, f.incluye_balon_petos,
                       p.es_techada, p.cantidad_paletas
                FROM reserva r
                INNER JOIN usuario u ON r.rut_usuario = u.rut
                LEFT JOIN detalle_futbolito f ON r.id_reserva = f.id_reserva
                LEFT JOIN detalle_padel p ON r.id_reserva = p.id_reserva
                ORDER BY r.fecha DESC, r.hora_inicio ASC
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("perfil")
                );

                String tipo = rs.getString("tipo_cancha");
                if ("FUTBOLITO".equalsIgnoreCase(tipo)) {
                    lista.add(new CanchaFutbolito(
                            rs.getInt("id_reserva"),
                            usuario,
                            rs.getDate("fecha").toLocalDate(),
                            rs.getInt("hora_inicio"),
                            rs.getInt("duracion_horas"),
                            rs.getDouble("valor_base"),
                            rs.getString("tipo_superficie"),
                            rs.getBoolean("incluye_balon_petos")
                    ));
                } else {
                    lista.add(new CanchaPadel(
                            rs.getInt("id_reserva"),
                            usuario,
                            rs.getDate("fecha").toLocalDate(),
                            rs.getInt("hora_inicio"),
                            rs.getInt("duracion_horas"),
                            rs.getDouble("valor_base"),
                            rs.getBoolean("es_techada"),
                            rs.getInt("cantidad_paletas")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("Error al consultar las reservas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(Reserva reserva) throws PersistenciaException {
        String sqlBase = """
                INSERT INTO reserva (rut_usuario, tipo_cancha, fecha, hora_inicio, duracion_horas, valor_base, monto_final)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlBase, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, reserva.getUsuario().getRut());
                ps.setString(2, reserva.getTipoCancha());
                ps.setDate(3, Date.valueOf(reserva.getFecha()));
                ps.setInt(4, reserva.getHoraInicio());
                ps.setInt(5, reserva.getDuracionHoras());
                ps.setDouble(6, reserva.getValorBase());
                ps.setDouble(7, reserva.calcularMontoFinalConDescuento());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se pudo insertar la reserva principal.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        reserva.setIdReserva(keys.getInt(1));
                    }
                }
            }

            if (reserva instanceof CanchaFutbolito f) {
                String sqlFut = "INSERT INTO detalle_futbolito (id_reserva, tipo_superficie, incluye_balon_petos) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlFut)) {
                    ps.setInt(1, reserva.getIdReserva());
                    ps.setString(2, f.getTipoSuperficie());
                    ps.setBoolean(3, f.isIncluyeBalonPetos());
                    ps.executeUpdate();
                }
            } else if (reserva instanceof CanchaPadel p) {
                String sqlPad = "INSERT INTO detalle_padel (id_reserva, es_techada, cantidad_paletas) VALUES (?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPad)) {
                    ps.setInt(1, reserva.getIdReserva());
                    ps.setBoolean(2, p.isEsTechada());
                    ps.setInt(3, p.getCantidadPaletas());
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            e.printStackTrace();
            throw new PersistenciaException("Error al guardar la reserva en MySQL: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void actualizar(Reserva reserva) throws PersistenciaException {
        String sqlBase = """
                UPDATE reserva
                SET rut_usuario = ?, fecha = ?, hora_inicio = ?, duracion_horas = ?, valor_base = ?, monto_final = ?
                WHERE id_reserva = ?
                """;
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                ps.setString(1, reserva.getUsuario().getRut());
                ps.setDate(2, Date.valueOf(reserva.getFecha()));
                ps.setInt(3, reserva.getHoraInicio());
                ps.setInt(4, reserva.getDuracionHoras());
                ps.setDouble(5, reserva.getValorBase());
                ps.setDouble(6, reserva.calcularMontoFinalConDescuento());
                ps.setInt(7, reserva.getIdReserva());

                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró la reserva para actualizar.");
                }
            }

            if (reserva instanceof CanchaFutbolito f) {
                String sqlFut = "UPDATE detalle_futbolito SET tipo_superficie = ?, incluye_balon_petos = ? WHERE id_reserva = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlFut)) {
                    ps.setString(1, f.getTipoSuperficie());
                    ps.setBoolean(2, f.isIncluyeBalonPetos());
                    ps.setInt(3, reserva.getIdReserva());
                    ps.executeUpdate();
                }
            } else if (reserva instanceof CanchaPadel p) {
                String sqlPad = "UPDATE detalle_padel SET es_techada = ?, cantidad_paletas = ? WHERE id_reserva = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlPad)) {
                    ps.setBoolean(1, p.isEsTechada());
                    ps.setInt(2, p.getCantidadPaletas());
                    ps.setInt(3, reserva.getIdReserva());
                    ps.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            e.printStackTrace();
            throw new PersistenciaException("Error al actualizar la reserva: " + e.getMessage(), e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void eliminar(int idReserva) throws PersistenciaException {
        String sql = "DELETE FROM reserva WHERE id_reserva = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró la reserva a eliminar.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException("Error al eliminar la reserva: " + e.getMessage(), e);
        }
    }
}