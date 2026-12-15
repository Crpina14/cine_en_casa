package cl.cineencasa.dao;

import cl.cineencasa.modelo.Pelicula;

import java.sql.SQLException;
import java.util.List;


public interface PeliculaDAO {
    int insertar(Pelicula pelicula) throws SQLException;
    int actualizar(Pelicula pelicula) throws SQLException;
    int eliminar(String codigo) throws SQLException;
    List<Pelicula> listar() throws SQLException;
    boolean existeCodigo(String codigo) throws SQLException;
}
