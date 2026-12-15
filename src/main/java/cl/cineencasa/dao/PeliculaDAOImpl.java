package cl.cineencasa.dao;

import cl.cineencasa.modelo.Pelicula;
import cl.cineencasa.modelo.PeliculaFisica;
import cl.cineencasa.modelo.PeliculaOnline;
import cl.cineencasa.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PeliculaDAOImpl implements PeliculaDAO {

    @Override
    public int insertar(Pelicula p) throws SQLException {
        String sql = "INSERT INTO pelicula (codigo, titulo, genero, anio, precio_base, tipo, "
                + "formato, stock, calidad, horas_acceso) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getTitulo());
            ps.setString(3, p.getGenero());
            ps.setInt(4, p.getAnio());
            ps.setDouble(5, p.getPrecioBase());
            if (p instanceof PeliculaFisica f) {
                ps.setString(6, "FISICA");
                ps.setString(7, f.getFormato());
                ps.setInt(8, f.getStock());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
            } else if (p instanceof PeliculaOnline o) {
                ps.setString(6, "ONLINE");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setString(9, o.getCalidad());
                ps.setInt(10, o.getHorasAcceso());
            }
            return ps.executeUpdate();
        }
    }

    @Override
    public int actualizar(Pelicula p) throws SQLException {
        String sql = "UPDATE pelicula SET titulo = ?, genero = ?, anio = ?, precio_base = ?, "
                + "formato = ?, stock = ?, calidad = ?, horas_acceso = ? WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getTitulo());
            ps.setString(2, p.getGenero());
            ps.setInt(3, p.getAnio());
            ps.setDouble(4, p.getPrecioBase());
            if (p instanceof PeliculaFisica f) {
                ps.setString(5, f.getFormato());
                ps.setInt(6, f.getStock());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
            } else if (p instanceof PeliculaOnline o) {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.INTEGER);
                ps.setString(7, o.getCalidad());
                ps.setInt(8, o.getHorasAcceso());
            }
            ps.setString(9, p.getCodigo());
            return ps.executeUpdate();
        }
    }

    @Override
    public int eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM pelicula WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate();
        }
    }

    @Override
    public List<Pelicula> listar() throws SQLException {
        String sql = "SELECT * FROM pelicula ORDER BY titulo";
        List<Pelicula> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pelicula WHERE codigo = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Pelicula mapear(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo");
        String titulo = rs.getString("titulo");
        String genero = rs.getString("genero");
        int anio = rs.getInt("anio");
        double precio = rs.getDouble("precio_base");
        if ("FISICA".equals(rs.getString("tipo"))) {
            return new PeliculaFisica(codigo, titulo, genero, anio, precio,
                    rs.getString("formato"), rs.getInt("stock"));
        }
        return new PeliculaOnline(codigo, titulo, genero, anio, precio,
                rs.getString("calidad"), rs.getInt("horas_acceso"));
    }
}
