package cl.cineencasa.dao;

import cl.cineencasa.modelo.Arriendo;

import java.sql.SQLException;


public interface ArriendoDAO {

    void registrar(Arriendo arriendo, boolean descontarStock) throws SQLException;
}
