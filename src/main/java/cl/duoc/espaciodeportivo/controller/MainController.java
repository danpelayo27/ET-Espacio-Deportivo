package cl.duoc.espaciodeportivo.controller;

import cl.duoc.espaciodeportivo.dao.PersistenciaException;
import cl.duoc.espaciodeportivo.model.Reserva;
import cl.duoc.espaciodeportivo.repository.ReservaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Reserva> tblReservas;
    @FXML private TableColumn<Reserva, Integer> colId;
    @FXML private TableColumn<Reserva, String> colUsuario;
    @FXML private TableColumn<Reserva, String> colTipo;
    @FXML private TableColumn<Reserva, String> colFecha;
    @FXML private TableColumn<Reserva, Integer> colHora;
    @FXML private TableColumn<Reserva, Integer> colHoras;
    @FXML private TableColumn<Reserva, String> colDetalle;
    @FXML private TableColumn<Reserva, String> colTotal;
    @FXML private Label lblEstado;

    private ReservaRepository repository;
    private final ObservableList<Reserva> listaReservas = FXCollections.observableArrayList();
    private FilteredList<Reserva> filteredData;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idReserva"));
        colUsuario.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getUsuario().getNombre()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoCancha()));
        colFecha.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFecha().toString()));
        colHora.setCellValueFactory(new PropertyValueFactory<>("horaInicio"));
        colHoras.setCellValueFactory(new PropertyValueFactory<>("duracionHoras"));
        colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDetalleEspecifico()));
        colTotal.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("$%,.0f", cell.getValue().calcularMontoFinalConDescuento()))
        );

        filteredData = new FilteredList<>(listaReservas, p -> true);
        tblReservas.setItems(filteredData);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.toLowerCase().trim();
            filteredData.setPredicate(r -> {
                if (filtro.isEmpty()) return true;
                return r.getUsuario().getNombre().toLowerCase().contains(filtro)
                        || r.getUsuario().getRut().toLowerCase().contains(filtro)
                        || r.getTipoCancha().toLowerCase().contains(filtro);
            });
        });
    }

    public void setRepository(ReservaRepository repository) {
        this.repository = repository;
        cargarDatos();
    }

    private void cargarDatos() {
        if (repository == null) return;
        try {
            listaReservas.setAll(repository.obtenerTodas());
            lblEstado.setText("Reservas cargadas: " + listaReservas.size());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", e.getMessage());
        }
    }

    @FXML
    private void onNuevaReserva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarReserva() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona una reserva para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarReserva() {
        Reserva seleccionada = tblReservas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona una reserva para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la reserva #" + seleccionada.getIdReserva() + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            try {
                repository.eliminar(seleccionada.getIdReserva());
                cargarDatos();
                lblEstado.setText("Reserva eliminada correctamente.");
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(Reserva reservaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/espaciodeportivo/view/form-view.fxml"));
            Scene scene = new Scene(loader.load());

            ReservaFormController formCtrl = loader.getController();
            formCtrl.configurar(repository, reservaAEditar);

            Stage stage = new Stage();
            stage.setTitle(reservaAEditar == null ? "Nueva Reserva" : "Editar Reserva");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            if (formCtrl.isGuardado()) {
                cargarDatos();
                lblEstado.setText("Cambios guardados correctamente.");
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String msg) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
