package model;

public class Documento extends OrdenImpresion {
    private int paginas;
    private String modalidad;

    public Documento(String codigo, String descripcion, int copias, String estado, Cliente cliente,
                     int paginas, String modalidad) {
        super(codigo, descripcion, copias, estado, cliente);
        this.paginas = paginas;
        this.modalidad = modalidad;
    }

    public int getPaginas() { return paginas; }
    public void setPaginas(int paginas) { this.paginas = paginas; }
    public String getModalidad() { return modalidad; }
    public void setModalidad(String modalidad) { this.modalidad = modalidad; }

    @Override
    public int calcularValor() {
        int tarifa = modalidad.equalsIgnoreCase("Color") ? 150 : 50;
        return getCopias() * paginas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Documento: " + paginas + " páginas, " + modalidad;
    }
}
