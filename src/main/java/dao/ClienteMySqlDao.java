package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Cliente;

public class ClienteMySqlDao implements ClienteDao {
    public List<Cliente> listar() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM cliente ORDER BY codigo";
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(new Cliente(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo")));
        }
        return lista;
    }

    public Cliente buscar(String codigo) throws SQLException {
        String sql = "SELECT * FROM cliente WHERE codigo=?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Cliente(rs.getString("codigo"), rs.getString("nombre"), rs.getString("correo"));
            }
        }
        return null;
    }

    public void insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO cliente(codigo,nombre,correo) VALUES(?,?,?)";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,c.getCodigo()); ps.setString(2,c.getNombre()); ps.setString(3,c.getCorreo()); ps.executeUpdate();
        }
    }
}
