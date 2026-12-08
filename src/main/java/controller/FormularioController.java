package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.*;
import repository.OrdenRepository;

public class FormularioController {
    @FXML private TextField txtCodigo, txtDescripcion, txtCopias, txtNombre, txtCorreo, txtPaginas;
    @FXML private ComboBox<String> cmbTipo, cmbCliente, cmbModalidad, cmbTamano, cmbAcabado;
    private OrdenRepository repo;
    private OrdenImpresion editando;

    public void configurar(OrdenRepository repo, OrdenImpresion orden) throws Exception {
        this.repo=repo; this.editando=orden;
        cmbTipo.setItems(FXCollections.observableArrayList("Documento","Afiche"));
        cmbModalidad.setItems(FXCollections.observableArrayList("Blanco y negro","Color"));
        cmbTamano.setItems(FXCollections.observableArrayList("A3","A2"));
        cmbAcabado.setItems(FXCollections.observableArrayList("Mate","Brillante"));
        cmbCliente.setItems(FXCollections.observableArrayList());
        for(Cliente c:repo.listarClientes()) cmbCliente.getItems().add(c.getCodigo()+" - "+c.getNombre());
        cmbTipo.valueProperty().addListener((a,b,v)->camposTipo());
        if(orden==null) {
            txtCodigo.setText(repo.nuevoCodigo()); cmbTipo.setValue("Documento");
        } else {
            txtCodigo.setText(orden.getCodigo()); txtCodigo.setDisable(true);
            txtDescripcion.setText(orden.getDescripcion()); txtCopias.setText(""+orden.getCopias());
            cmbCliente.setValue(orden.getCliente().getCodigo()+" - "+orden.getCliente().getNombre());
            if(orden instanceof Documento d) {
                cmbTipo.setValue("Documento"); txtPaginas.setText(""+d.getPaginas()); cmbModalidad.setValue(d.getModalidad());
            } else {
                Afiche a=(Afiche)orden; cmbTipo.setValue("Afiche"); cmbTamano.setValue(a.getTamano()); cmbAcabado.setValue(a.getAcabado());
            }
        }
        camposTipo();
    }

    private void camposTipo() {
        boolean doc="Documento".equals(cmbTipo.getValue());
        txtPaginas.setDisable(!doc); cmbModalidad.setDisable(!doc);
        cmbTamano.setDisable(doc); cmbAcabado.setDisable(doc);
    }

    @FXML private void guardar() {
        try {
            if(txtNombre.getText().isBlank() || txtCorreo.getText().isBlank()) {
                // Si no se escribe un cliente nuevo, se usa uno seleccionado.
                if(cmbCliente.getValue()==null) throw new IllegalArgumentException("Seleccione un cliente o ingrese sus datos.");
            }
            Cliente cliente;
            if(!txtNombre.getText().isBlank() || !txtCorreo.getText().isBlank()) {
                String cod="CLI-"+String.format("%04d",repo.listarClientes().size()+1);
                cliente=new Cliente(cod,txtNombre.getText().trim(),txtCorreo.getText().trim());
                repo.guardarCliente(cliente);
            } else {
                String codigo=cmbCliente.getValue().split(" - ")[0];
                cliente=repo.buscarCliente(codigo);
            }
            int copias=Integer.parseInt(txtCopias.getText());
            String estado=editando==null?"Pendiente":editando.getEstado();
            OrdenImpresion o;
            if("Documento".equals(cmbTipo.getValue())) {
                o=new Documento(txtCodigo.getText(),txtDescripcion.getText(),copias,estado,cliente,
                        Integer.parseInt(txtPaginas.getText()),cmbModalidad.getValue());
            } else {
                o=new Afiche(txtCodigo.getText(),txtDescripcion.getText(),copias,estado,cliente,cmbTamano.getValue(),cmbAcabado.getValue());
            }
            if(editando==null) repo.guardar(o); else repo.editar(o);
            ((Stage)txtCodigo.getScene().getWindow()).close();
        } catch(Exception e) { new Alert(Alert.AlertType.ERROR,e.getMessage()).showAndWait(); }
    }
    @FXML private void cancelar(){ ((Stage)txtCodigo.getScene().getWindow()).close(); }
}
