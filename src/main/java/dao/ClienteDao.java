package dao;

import java.sql.SQLException;
import java.util.List;
import model.Cliente;

public interface ClienteDao {
    List<Cliente> listar() throws SQLException;
    Cliente buscar(String codigo) throws SQLException;
    void insertar(Cliente cliente) throws SQLException;
}
