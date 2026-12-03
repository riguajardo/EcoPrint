package model;

public class Afiche extends OrdenImpresion {
    private String tamano;
    private String acabado;

    public Afiche(String codigo, String descripcion, int copias, String estado, Cliente cliente,
                  String tamano, String acabado) {
        super(codigo, descripcion, copias, estado, cliente);
        this.tamano = tamano;
        this.acabado = acabado;
    }

    public String getTamano() { return tamano; }
    public void setTamano(String tamano) { this.tamano = tamano; }
    public String getAcabado() { return acabado; }
    public void setAcabado(String acabado) { this.acabado = acabado; }

    @Override
    public int calcularValor() {
        int tarifa = tamano.equalsIgnoreCase("A2") ? 3500 : 2000;
        int extra = acabado.equalsIgnoreCase("Brillante") ? 500 : 0;
        return getCopias() * (tarifa + extra);
    }

    @Override
    public String obtenerResumen() {
        return "Afiche: tamaño " + tamano + ", acabado " + acabado;
    }
}
