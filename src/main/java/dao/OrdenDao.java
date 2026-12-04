package dao;

import java.sql.SQLException;
import java.util.List;
import model.OrdenImpresion;

public interface OrdenDao {
    List<OrdenImpresion> listar() throws SQLException;
    void insertar(OrdenImpresion orden) throws SQLException;
    void actualizar(OrdenImpresion orden) throws SQLException;
    void eliminar(String codigo) throws SQLException;
    boolean existe(String codigo) throws SQLException;
    String siguienteCodigo() throws SQLException;
}
