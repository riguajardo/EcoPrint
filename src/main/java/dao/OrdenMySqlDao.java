package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.*;

public class OrdenMySqlDao implements OrdenDao {
    private ClienteMySqlDao clienteDao = new ClienteMySqlDao();

    public List<OrdenImpresion> listar() throws SQLException {
        List<OrdenImpresion> lista = new ArrayList<>();
        String sql = "SELECT * FROM orden_impresion";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = clienteDao.buscar(rs.getString("cliente_codigo"));
                String tipo = rs.getString("tipo");
                if (tipo.equals("Documento")) {
                    lista.add(new Documento(rs.getString("codigo"), rs.getString("descripcion"), rs.getInt("copias"),
                            rs.getString("estado"), cliente, rs.getInt("paginas"), rs.getString("modalidad")));
                } else {
                    lista.add(new Afiche(rs.getString("codigo"), rs.getString("descripcion"), rs.getInt("copias"),
                            rs.getString("estado"), cliente, rs.getString("tamano"), rs.getString("acabado")));
                }
            }
        }
        return lista;
    }

    public void insertar(OrdenImpresion o) throws SQLException {
        String sql = "INSERT INTO orden_impresion(codigo,tipo,descripcion,copias,estado,cliente_codigo,paginas,modalidad,tamano,acabado) VALUES(?,?,?,?,?,?,?,?,?,?)";
        guardarSQL(sql, o, false);
    }

    public void actualizar(OrdenImpresion o) throws SQLException {
        String sql = "UPDATE orden_impresion SET tipo=?,descripcion=?,copias=?,estado=?,cliente_codigo=?,paginas=?,modalidad=?,tamano=?,acabado=? WHERE codigo=?";
        guardarSQL(sql, o, true);
    }

    private void guardarSQL(String sql, OrdenImpresion o, boolean editar) throws SQLException {
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            if (editar) ps.setString(i++, o instanceof Documento ? "Documento" : "Afiche");
            else { ps.setString(i++, o.getCodigo()); ps.setString(i++, o instanceof Documento ? "Documento" : "Afiche"); }
            ps.setString(i++,o.getDescripcion()); ps.setInt(i++,o.getCopias()); ps.setString(i++,o.getEstado());
            ps.setString(i++,o.getCliente().getCodigo());
            if (o instanceof Documento d) {
                ps.setInt(i++,d.getPaginas()); ps.setString(i++,"" + d.getModalidad()); ps.setNull(i++,Types.VARCHAR); ps.setNull(i++,Types.VARCHAR);
            } else {
                Afiche a = (Afiche)o;
                ps.setNull(i++,Types.INTEGER); ps.setNull(i++,Types.VARCHAR); ps.setString(i++,a.getTamano()); ps.setString(i++,a.getAcabado());
            }
            if (editar) ps.setString(i++,o.getCodigo());
            ps.executeUpdate();
        }
    }

    public void eliminar(String codigo) throws SQLException {
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement("DELETE FROM orden_impresion WHERE codigo=?")) {
            ps.setString(1,codigo); ps.executeUpdate();
        }
    }
    public boolean existe(String codigo) throws SQLException {
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement("SELECT codigo FROM orden_impresion WHERE codigo=?")) {
            ps.setString(1,codigo); try (ResultSet rs=ps.executeQuery()) { return rs.next(); }
        }
    }
    public String siguienteCodigo() throws SQLException {
        try (Connection con=Conexion.conectar(); PreparedStatement ps=con.prepareStatement("SELECT MAX(CAST(SUBSTRING(codigo,5) AS UNSIGNED)) AS numero FROM orden_impresion");
             ResultSet rs=ps.executeQuery()) {
            int n=0; if(rs.next()) n=rs.getInt("numero"); return String.format("IMP-%04d",n+1);
        }
    }
}
