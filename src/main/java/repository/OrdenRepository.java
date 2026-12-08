package repository;

import dao.*;
import java.sql.SQLException;
import java.util.List;
import model.*;

public class OrdenRepository {
    private final OrdenDao ordenDao;
    private final ClienteDao clienteDao;

    public OrdenRepository() {
        ordenDao = new OrdenMySqlDao();
        clienteDao = new ClienteMySqlDao();
    }

    public List<OrdenImpresion> listar() throws SQLException { return ordenDao.listar(); }
    public List<Cliente> listarClientes() throws SQLException { return clienteDao.listar(); }
    public Cliente buscarCliente(String codigo) throws SQLException { return clienteDao.buscar(codigo); }
    public void guardarCliente(Cliente c) throws SQLException {
        if (c.getNombre().isBlank() || !c.getCorreo().matches("^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$"))
            throw new IllegalArgumentException("Ingrese nombre y correo válido.");
        if (clienteDao.buscar(c.getCodigo()) == null) clienteDao.insertar(c);
    }
    public void guardar(OrdenImpresion o) throws SQLException {
        validar(o);
        if (ordenDao.existe(o.getCodigo())) throw new IllegalArgumentException("El código ya existe.");
        ordenDao.insertar(o);
    }
    public void editar(OrdenImpresion o) throws SQLException { validar(o); ordenDao.actualizar(o); }
    public void eliminar(OrdenImpresion o) throws SQLException {
        if (o.getEstado().equals("Finalizada")) throw new IllegalArgumentException("Una orden finalizada no se puede eliminar.");
        ordenDao.eliminar(o.getCodigo());
    }
    public String nuevoCodigo() throws SQLException { return ordenDao.siguienteCodigo(); }

    public void avanzarEstado(OrdenImpresion o) throws SQLException {
        if (o.getEstado().equals("Pendiente")) o.setEstado("En proceso");
        else if (o.getEstado().equals("En proceso")) o.setEstado("Finalizada");
        else throw new IllegalArgumentException("La orden ya está finalizada.");
        ordenDao.actualizar(o);
    }

    private void validar(OrdenImpresion o) {
        if (o.getDescripcion().isBlank()) throw new IllegalArgumentException("La descripción es obligatoria.");
        if (o.getCopias()<1 || o.getCopias()>100) throw new IllegalArgumentException("Las copias deben estar entre 1 y 100.");
        if (o.getCliente()==null) throw new IllegalArgumentException("Seleccione un cliente.");
        if (!o.getCodigo().matches("IMP-[0-9]{4}")) throw new IllegalArgumentException("Código inválido. Ejemplo: IMP-0001.");
        if (o instanceof Documento d && (d.getPaginas()<1 || d.getPaginas()>500 ||
                !(d.getModalidad().equals("Color") || d.getModalidad().equals("Blanco y negro"))))
            throw new IllegalArgumentException("Revise páginas y modalidad del documento.");
        if (o instanceof Afiche a && (!(a.getTamano().equals("A3") || a.getTamano().equals("A2")) ||
                !(a.getAcabado().equals("Mate") || a.getAcabado().equals("Brillante"))))
            throw new IllegalArgumentException("Revise tamaño y acabado del afiche.");
    }
}
