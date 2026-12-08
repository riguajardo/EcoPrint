package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import model.*;
import repository.OrdenRepository;
import java.sql.SQLException;
import java.util.Optional;

public class PrincipalController {
    @FXML private TableView<OrdenImpresion> tabla;
    @FXML private TableColumn<OrdenImpresion,String> colCodigo, colTipo, colCliente, colEstado;
    @FXML private TableColumn<OrdenImpresion,Number> colValor;
    @FXML private TextField txtBuscar;
    @FXML private Label lblTotal, lblSuma;

    private final OrdenRepository repo = new OrdenRepository();
    private final ObservableList<OrdenImpresion> datos = FXCollections.observableArrayList();

    @FXML public void initialize() {
        colCodigo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue() instanceof Documento ? "Documento" : "Afiche"));
        colCliente.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().calcularValor()));
        FilteredList<OrdenImpresion> filtro = new FilteredList<>(datos, p -> true);
        txtBuscar.textProperty().addListener((obs, antes, ahora) -> filtro.setPredicate(o ->
                o.getCodigo().toLowerCase().contains(ahora.toLowerCase()) ||
                        o.getCliente().getNombre().toLowerCase().contains(ahora.toLowerCase())));
        tabla.setItems(filtro);
        cargar();
    }

    private void cargar() {
        try { datos.setAll(repo.listar()); actualizarResumen(); }
        catch (SQLException e) { alerta("No se pudo conectar con MySQL: " + e.getMessage()); }
    }
    private void actualizarResumen() {
        int suma=0; for (OrdenImpresion o:datos) suma+=o.calcularValor();
        lblTotal.setText("Órdenes: " + datos.size());
        lblSuma.setText("Total: $" + suma);
    }
    @FXML private void nuevo() { abrirFormulario(null); }
    @FXML private void editar() {
        OrdenImpresion o=tabla.getSelectionModel().getSelectedItem();
        if(o==null){ alerta("Seleccione una orden."); return; }
        if(o.getEstado().equals("Finalizada")){ alerta("Una orden finalizada no se puede editar."); return; }
        abrirFormulario(o);
    }
    @FXML private void eliminar() {
        OrdenImpresion o=tabla.getSelectionModel().getSelectedItem();
        if(o==null){ alerta("Seleccione una orden."); return; }
        Alert a=new Alert(Alert.AlertType.CONFIRMATION,"¿Eliminar " + o.getCodigo() + "?");
        Optional<ButtonType> r=a.showAndWait();
        if(r.isPresent() && r.get()==ButtonType.OK) {
            try { repo.eliminar(o); cargar(); } catch(Exception e){ alerta(e.getMessage()); }
        }
    }
    @FXML private void avanzar() {
        OrdenImpresion o=tabla.getSelectionModel().getSelectedItem();
        if(o==null){ alerta("Seleccione una orden."); return; }
        try { repo.avanzarEstado(o); cargar(); } catch(Exception e){ alerta(e.getMessage()); }
    }
    private void abrirFormulario(OrdenImpresion o) {
        try {
            javafx.fxml.FXMLLoader loader=new javafx.fxml.FXMLLoader(getClass().getResource("/formulario.fxml"));
            javafx.scene.Parent root=loader.load();
            FormularioController c=loader.getController();
            c.configurar(repo,o);
            javafx.stage.Stage s=new javafx.stage.Stage(); s.setTitle(o==null?"Nueva orden":"Editar orden");
            s.setScene(new javafx.scene.Scene(root)); s.initOwner(tabla.getScene().getWindow()); s.showAndWait();
            cargar();
        } catch(Exception e){ alerta("No se pudo abrir el formulario: " + e.getMessage()); }
    }
    private void alerta(String m){ new Alert(Alert.AlertType.INFORMATION,m).showAndWait(); }
}
