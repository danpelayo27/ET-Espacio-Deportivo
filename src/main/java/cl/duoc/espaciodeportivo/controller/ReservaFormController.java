package cl.duoc.espaciodeportivo.controller;

import cl.duoc.espaciodeportivo.dao.PersistenciaException;
import cl.duoc.espaciodeportivo.model.CanchaFutbolito;
import cl.duoc.espaciodeportivo.model.CanchaPadel;
import cl.duoc.espaciodeportivo.model.Reserva;
import cl.duoc.espaciodeportivo.model.Usuario;
import cl.duoc.espaciodeportivo.repository.ReservaRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class ReservaFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<Usuario> cbUsuario;
    @FXML private ComboBox<String> cbTipoCancha;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHoraInicio;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtValorBase;

    @FXML private VBox paneFutbolito;
    @FXML private ComboBox<String> cbSuperficie;
    @FXML private CheckBox chkBalonPetos;

    @FXML private VBox panePadel;
    @FXML private CheckBox chkTechada;
    @FXML private TextField txtPaletas;

    private ReservaRepository repository;
    private Reserva reservaEditando;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cbTipoCancha.getItems().addAll("FUTBOLITO", "PADEL");
        cbSuperficie.getItems().addAll("SINTETICO", "NATURAL");
        cbSuperficie.setValue("SINTETICO");
        dpFecha.setValue(LocalDate.now());

        cbTipoCancha.valueProperty().addListener((obs, oldV, newV) -> actualizarPaneles(newV));
        cbTipoCancha.setValue("FUTBOLITO");
    }

    public void configurar(ReservaRepository repository, Reserva reserva) {
        this.repository = repository;
        this.reservaEditando = reserva;

        try {
            cbUsuario.getItems().setAll(repository.obtenerUsuarios());
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los usuarios: " + e.getMessage());
        }

        if (reserva != null) {
            lblTitulo.setText("Editar Reserva #" + reserva.getIdReserva());
            cbTipoCancha.setDisable(true);
            dpFecha.setValue(reserva.getFecha());
            txtHoraInicio.setText(String.valueOf(reserva.getHoraInicio()));
            txtDuracion.setText(String.valueOf(reserva.getDuracionHoras()));
            txtValorBase.setText(String.valueOf(reserva.getValorBase()));

            cbUsuario.getItems().stream()
                    .filter(u -> u.getRut().equals(reserva.getUsuario().getRut()))
                    .findFirst()
                    .ifPresent(cbUsuario::setValue);

            if (reserva instanceof CanchaFutbolito f) {
                cbTipoCancha.setValue("FUTBOLITO");
                cbSuperficie.setValue(f.getTipoSuperficie());
                chkBalonPetos.setSelected(f.isIncluyeBalonPetos());
            } else if (reserva instanceof CanchaPadel p) {
                cbTipoCancha.setValue("PADEL");
                chkTechada.setSelected(p.isEsTechada());
                txtPaletas.setText(String.valueOf(p.getCantidadPaletas()));
            }
        }
    }

    private void actualizarPaneles(String tipo) {
        boolean esFut = "FUTBOLITO".equals(tipo);
        paneFutbolito.setVisible(esFut);
        paneFutbolito.setManaged(esFut);
        panePadel.setVisible(!esFut);
        panePadel.setManaged(!esFut);
    }

    @FXML
    private void onGuardar() {
        try {
            Usuario usuario = cbUsuario.getValue();
            if (usuario == null) {
                mostrarError("Debes seleccionar un usuario.");
                return;
            }
            if (dpFecha.getValue() == null) {
                mostrarError("Debes seleccionar una fecha válida.");
                return;
            }

            int hora = Integer.parseInt(txtHoraInicio.getText().trim());
            int duracion = Integer.parseInt(txtDuracion.getText().trim());
            double valorBase = Double.parseDouble(txtValorBase.getText().trim());

            if (hora < 8 || hora > 22) {
                mostrarError("La hora de inicio debe estar entre 8 y 22.");
                return;
            }
            if (duracion <= 0 || valorBase <= 0) {
                mostrarError("La duración y el valor base deben ser mayores a cero.");
                return;
            }

            Reserva r;
            if ("FUTBOLITO".equals(cbTipoCancha.getValue())) {
                r = new CanchaFutbolito(
                        reservaEditando == null ? 0 : reservaEditando.getIdReserva(),
                        usuario, dpFecha.getValue(), hora, duracion, valorBase,
                        cbSuperficie.getValue(), chkBalonPetos.isSelected()
                );
            } else {
                int paletas = Integer.parseInt(txtPaletas.getText().trim());
                if (paletas < 0) {
                    mostrarError("La cantidad de paletas no puede ser negativa.");
                    return;
                }
                r = new CanchaPadel(
                        reservaEditando == null ? 0 : reservaEditando.getIdReserva(),
                        usuario, dpFecha.getValue(), hora, duracion, valorBase,
                        chkTechada.isSelected(), paletas
                );
            }

            if (reservaEditando == null) {
                repository.guardar(r);
            } else {
                repository.editar(r);
            }

            guardado = true;
            cerrar();
        } catch (NumberFormatException e) {
            mostrarError("Hora, duración, valor base y paletas deben ser valores numéricos.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) lblTitulo.getScene().getWindow()).close();
    }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public boolean isGuardado() {
        return guardado;
    }
}