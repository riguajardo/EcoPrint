package model;

public abstract class OrdenImpresion implements Resumible {
    private String codigo;
    private String descripcion;
    private int copias;
    private String estado;
    private Cliente cliente;

    public OrdenImpresion(String codigo, String descripcion, int copias, String estado, Cliente cliente) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.copias = copias;
        this.estado = estado;
        this.cliente = cliente;
    }

    public abstract int calcularValor();
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getCopias() { return copias; }
    public void setCopias(int copias) { this.copias = copias; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
}
