package cl.cineencasa.dao;

import cl.cineencasa.modelo.Arriendo;
import cl.cineencasa.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ArriendoDAOImpl implements ArriendoDAO {

    @Override
    public void registrar(Arriendo a, boolean descontarStock) throws SQLException {
        Connection con = null;
        try {
            con = ConexionBD.getConexion();
            con.setAutoCommit(false);

            if (descontarStock) {
                String sqlStock = "UPDATE pelicula SET stock = stock - 1 WHERE codigo = ? AND stock > 0";
                try (PreparedStatement ps = con.prepareStatement(sqlStock)) {
                    ps.setString(1, a.getCodigoPelicula());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Sin stock disponible");
                    }
                }
            }

            String sql = "INSERT INTO arriendo (codigo_pelicula, cliente, fecha, total) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, a.getCodigoPelicula());
                ps.setString(2, a.getCliente());
                ps.setDate(3, Date.valueOf(a.getFecha()));
                ps.setDouble(4, a.getTotal());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("No se pudo registrar el arriendo");
                }
            }
            con.commit();
        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ignorada) { }
            }
            throw e;
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException ignorada) { }
            }
        }
    }
}
