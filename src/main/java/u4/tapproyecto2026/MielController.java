package u4.tapproyecto2026;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.service.ExcelService;
import u4.tapproyecto2026.service.PdfService;
import u4.tapproyecto2026.service.ProductoService;
import u4.tapproyecto2026.util.WindowManager;

import java.sql.SQLException;

public class MielController {

    @FXML
    private TextField idTextField, txtNombre, txtPrecio, txtStock;
    @FXML
    private ComboBox<String> cmbCategoria;

    @FXML
    private Button btnInsertar, btnModificar, btnEliminar;
    @FXML
    private MenuItem exportPdfItem, salirMenuItem;

    @FXML
    private Menu archivoMenu;

    @FXML
    private Menu aboutMenu;

    @FXML
    private Menu ventasMenu;

    @FXML
    private Label catLabel;

    @FXML
    private TableView<Producto> tablaProductos;
    @FXML
    private TableColumn<Producto, Integer> colID;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, String> colCategoria;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Integer> colStock;

    @FXML
    private Label labelNombre;

    @FXML
    private Label labelPrecio;

    @FXML
    private Label labelStock;

    @FXML
    private Label label_titleGestion;

    @FXML
    private BorderPane mainPanel;

    @FXML
    private MenuBar menuBar;

    @FXML
    private Menu menuReportes;

    @FXML
    private VBox vboxProductos;

    private final ObservableList<Producto> listaMiel = FXCollections.observableArrayList();
    private final ProductoService service = new ProductoService();
    private final PdfService pdfService = new PdfService();
    private final ExcelService excelService = new ExcelService();

    public void cargarTabla() {
        try {
            listaMiel.setAll(service.listar());
        } catch (SQLException e) {
            mostrarError("No se pudo cargar el inventario: " + e.getMessage());
        }
    }

    @FXML
    public void initialize() {
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tablaProductos.setItems(listaMiel);

        cmbCategoria.setItems(FXCollections.observableArrayList(
                "Miel de Azahar", "Miel de Mezquite", "Propóleo", "Polen", "Jalea Real"
        ));

        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        cargarTabla();
    }

    // --- Métodos de Acción (Eventos de los botones) ---

    @FXML
    private void onInsertarClick() {
        try {
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            service.insertar(
                    txtNombre.getText(),
                    cmbCategoria.getValue(),
                    precio,
                    stock
            );

            limpiarCampos();
            cargarTabla();

        } catch (NumberFormatException e) {
            mostrarError("El precio y el stock deben ser valores numéricos válidos.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onModificarClick() {
        if (idTextField.getText() == null || idTextField.getText().isBlank()) {
            mostrarError("Selecciona un producto de la tabla para modificar.");
            return;
        }

        try {
            int id = Integer.parseInt(idTextField.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());

            service.actualizar(
                    id,
                    txtNombre.getText(),
                    cmbCategoria.getValue(),
                    precio,
                    stock
            );

            cargarTabla();

        } catch (NumberFormatException e) {
            mostrarError("El precio y el stock deben ser valores numéricos válidos.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarClick() {
        if (idTextField.getText() == null || idTextField.getText().isBlank()) {
            mostrarError("Selecciona un producto de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar producto?");
        confirm.setContentText("Esta acción no se puede deshacer.");

        if (confirm.showAndWait().filter(btn -> btn == ButtonType.OK).isEmpty()) {
            return;
        }

        try {
            int id = Integer.parseInt(idTextField.getText().trim());
            service.eliminar(id);

            limpiarCampos();
            cargarTabla();

        } catch (Exception e) {
            mostrarError("No se pudo eliminar el producto: " + e.getMessage());
        }
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        idTextField.clear();
        cmbCategoria.getSelectionModel().clearSelection();
    }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    private void onTableClick() {
        Producto p = tablaProductos.getSelectionModel().getSelectedItem();
        if (p != null) {
            idTextField.setText(String.valueOf(p.getId()));
            txtNombre.setText(p.getNombre());
            txtPrecio.setText(String.valueOf(p.getPrecio()));
            txtStock.setText(String.valueOf(p.getStock()));
            cmbCategoria.setValue(p.getCategoria());
        }
    }

    @FXML
    private void onSalirClick() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir");
        alert.setHeaderText("¿Estás seguro de que deseas salir?");
        alert.setContentText("Cualquier dato no registrado se perderá.");

        if (alert.showAndWait().filter(btn -> btn == ButtonType.OK).isPresent()) {
            Stage stage = (Stage) mainPanel.getScene().getWindow();
            stage.close();
        }
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    @FXML
    private void onExportarPdfClick() {
        try {
            String archivo = pdfService.generarReporteProductos(listaMiel);
            mostrarAlerta("Éxito", "El reporte PDF de productos ha sido generado correctamente:\n" + archivo);
        } catch (Exception e) {
            mostrarError("No se pudo generar el reporte PDF: " + e.getMessage());
        }
    }

    @FXML
    private void onExportarExcelClick() {
        try {
            String archivo = excelService.exportarProductos(listaMiel);
            mostrarAlerta("Éxito", "El reporte Excel de productos ha sido generado correctamente:\n" + archivo);
        } catch (Exception e) {
            mostrarError("No se pudo generar el reporte Excel: " + e.getMessage());
        }
    }

    @FXML
    private void onClickAboutUs() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sobre Nosotros");
        alert.setHeaderText(null);
        alert.setContentText("Sistema de Gestión para Inventario y Ventas de Productos Apícolas");
        alert.showAndWait();
    }

    @FXML
    private void onClickGotoVentas() {
        try {
            WindowManager.switchWindow(
                    mainPanel,
                    "ventas-view.fxml",
                    "Ventas"
            );
        } catch (Exception e) {
            mostrarError("No se pudo abrir la ventana de ventas: " + e.getMessage());
        }
    }
}
