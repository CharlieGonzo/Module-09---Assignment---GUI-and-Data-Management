package viewmodel;

import dao.DbConnectivityClass;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Major;
import model.Person;
import service.UserSession;

import java.io.File;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

/**
 * Main CRUD controller for the Farmingdale Student Portal.
 * Handles UI state management, form validation, CSV import/export,
 * status bar feedback, and search filtering.
 *
 * @author Charles Gonzalez Jr
 */
public class DB_GUI_Controller implements Initializable {

    // ── Form fields ──────────────────────────────────────────────────────────
    @FXML private TextField first_name, last_name, department, email, imageURL;
    @FXML private ComboBox<Major> major;

    // ── Buttons ───────────────────────────────────────────────────────────────
    @FXML private Button addBtn, editBtn, deleteBtn;

    // ── Table ─────────────────────────────────────────────────────────────────
    @FXML private TableView<Person> tv;
    @FXML private TableColumn<Person, Integer> tv_id;
    @FXML private TableColumn<Person, String> tv_fn, tv_ln, tv_department, tv_major, tv_email;

    // ── Other UI ──────────────────────────────────────────────────────────────
    @FXML private ImageView img_view;
    @FXML private MenuBar menuBar;
    @FXML private MenuItem editMenuItem, deleteMenuItem;
    @FXML private Label statusLabel;
    @FXML private TextField searchField;

    // ── Data / State ──────────────────────────────────────────────────────────
    private final DbConnectivityClass cnUtil = new DbConnectivityClass();
    private final ObservableList<Person> data = cnUtil.getData();
    private FilteredList<Person> filteredData;
    private final BooleanProperty isRowSelected = new SimpleBooleanProperty(false);

    // ── Validation patterns ───────────────────────────────────────────────────
    private static final Pattern NAME_PATTERN  = Pattern.compile("^[A-Za-z]{2,50}$");
    private static final Pattern DEPT_PATTERN  = Pattern.compile("^[A-Za-z\\s&]{2,100}$");
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern URL_PATTERN   =
            Pattern.compile("^(https?://[^\\s]+)?$");

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Populate Major ComboBox
        major.setItems(FXCollections.observableArrayList(Major.values()));
        major.getSelectionModel().selectFirst();

        // Table columns
        tv_id.setCellValueFactory(new PropertyValueFactory<>("id"));
        tv_fn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        tv_ln.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        tv_department.setCellValueFactory(new PropertyValueFactory<>("department"));
        tv_major.setCellValueFactory(new PropertyValueFactory<>("major"));
        tv_email.setCellValueFactory(new PropertyValueFactory<>("email"));

        // Filtered / searchable list
        filteredData = new FilteredList<>(data, p -> true);
        tv.setItems(filteredData);

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                String lower = newVal == null ? "" : newVal.toLowerCase();
                filteredData.setPredicate(p -> {
                    if (lower.isEmpty()) return true;
                    return p.getFirstName().toLowerCase().contains(lower)
                            || p.getLastName().toLowerCase().contains(lower)
                            || p.getEmail().toLowerCase().contains(lower)
                            || p.getMajor().toLowerCase().contains(lower)
                            || p.getDepartment().toLowerCase().contains(lower);
                });
            });
        }

        // Button state bindings
        editBtn.disableProperty().bind(isRowSelected.not());
        deleteBtn.disableProperty().bind(isRowSelected.not());

        BooleanBinding formValid = buildFormValidBinding();
        addBtn.disableProperty().bind(formValid.not());

        // Menu item state bindings
        if (editMenuItem != null)   editMenuItem.disableProperty().bind(isRowSelected.not());
        if (deleteMenuItem != null) deleteMenuItem.disableProperty().bind(isRowSelected.not());

        updateStatus("Ready. " + data.size() + " record(s) loaded.", false);
    }

    /** Builds a binding that is true only when all form fields pass validation. */
    private BooleanBinding buildFormValidBinding() {
        return new BooleanBinding() {
            {
                super.bind(
                        first_name.textProperty(),
                        last_name.textProperty(),
                        department.textProperty(),
                        email.textProperty(),
                        imageURL.textProperty(),
                        major.valueProperty()
                );
            }
            @Override
            protected boolean computeValue() {
                return NAME_PATTERN.matcher(first_name.getText()).matches()
                        && NAME_PATTERN.matcher(last_name.getText()).matches()
                        && DEPT_PATTERN.matcher(department.getText()).matches()
                        && EMAIL_PATTERN.matcher(email.getText()).matches()
                        && URL_PATTERN.matcher(imageURL.getText()).matches()
                        && major.getValue() != null;
            }
        };
    }


    @FXML
    protected void addNewRecord() {
        Person p = new Person(
                first_name.getText(), last_name.getText(), department.getText(),
                major.getValue().name(), email.getText(), imageURL.getText());
        cnUtil.insertUser(p);
        p.setId(cnUtil.retrieveId(p));
        data.add(p);
        clearForm();
        updateStatus("Record added: " + p.getFirstName() + " " + p.getLastName(), false);
    }

    @FXML
    protected void editRecord() {
        Person selected = tv.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        int index = data.indexOf(selected);
        Person updated = new Person(
                selected.getId(), first_name.getText(), last_name.getText(), department.getText(),
                major.getValue().name(), email.getText(), imageURL.getText());
        cnUtil.editUser(selected.getId(), updated);
        data.remove(selected);
        data.add(index, updated);
        tv.getSelectionModel().select(index);
        updateStatus("Record updated: " + updated.getFirstName() + " " + updated.getLastName(), false);
    }

    @FXML
    protected void deleteRecord() {
        Person selected = tv.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete record?");
        confirm.setContentText("Are you sure you want to delete "
                + selected.getFirstName() + " " + selected.getLastName() + "?");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        int index = data.indexOf(selected);
        cnUtil.deleteRecord(selected);
        data.remove(index);
        isRowSelected.set(false);
        clearForm();
        updateStatus("Record deleted.", false);
    }

    @FXML
    protected void clearForm() {
        first_name.setText("");
        last_name.setText("");
        department.setText("");
        major.getSelectionModel().selectFirst();
        email.setText("");
        imageURL.setText("");
        isRowSelected.set(false);
        tv.getSelectionModel().clearSelection();
    }

    @FXML
    protected void selectedItemTV(MouseEvent mouseEvent) {
        Person p = tv.getSelectionModel().getSelectedItem();
        if (p == null) {
            isRowSelected.set(false);
            return;
        }
        isRowSelected.set(true);
        first_name.setText(p.getFirstName());
        last_name.setText(p.getLastName());
        department.setText(p.getDepartment());
        email.setText(p.getEmail());
        imageURL.setText(p.getImageURL() != null ? p.getImageURL() : "");

        // Match enum value to the stored string
        try {
            major.setValue(Major.valueOf(p.getMajor()));
        } catch (IllegalArgumentException e) {
            major.getSelectionModel().selectFirst();
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    @FXML
    protected void logOut(ActionEvent actionEvent) {
        UserSession session = UserSession.getInstance();
        if (session != null) session.cleanUserSession();
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource("/css/lightTheme.css").toExternalForm());
            Stage window = (Stage) menuBar.getScene().getWindow();
            window.setScene(scene);
            window.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void closeApplication() {
        System.exit(0);
    }

    @FXML
    protected void displayAbout() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/about.fxml"));
            Stage stage = new Stage();
            Scene scene = new Scene(root, 600, 500);
            stage.setScene(scene);
            stage.setTitle("About");
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ── Image ─────────────────────────────────────────────────────────────────

    @FXML
    protected void showImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Profile Image");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File file = chooser.showOpenDialog(img_view.getScene().getWindow());
        if (file != null) {
            img_view.setImage(new Image(file.toURI().toString()));
            imageURL.setText(file.toURI().toString());
        }
    }

    // ── Theme ─────────────────────────────────────────────────────────────────

    @FXML
    public void lightTheme(ActionEvent actionEvent) {
        Scene scene = menuBar.getScene();
        scene.getStylesheets().clear();
        scene.getStylesheets().add(getClass().getResource("/css/lightTheme.css").toExternalForm());
        updateStatus("Light theme applied.", false);
    }

    @FXML
    public void darkTheme(ActionEvent actionEvent) {
        Scene scene = menuBar.getScene();
        scene.getStylesheets().clear();
        scene.getStylesheets().add(getClass().getResource("/css/darkTheme.css").toExternalForm());
        updateStatus("Dark theme applied.", false);
    }

    // ── CSV Import / Export ───────────────────────────────────────────────────

    @FXML
    public void importCSV(ActionEvent actionEvent) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = chooser.showOpenDialog(menuBar.getScene().getWindow());
        if (file == null) return;
        try {
            int count = cnUtil.importFromCSV(file);
            data.setAll(cnUtil.getData());
            updateStatus("Imported " + count + " record(s) from CSV.", false);
        } catch (Exception e) {
            updateStatus("Import failed: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    @FXML
    public void exportCSV(ActionEvent actionEvent) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export CSV");
        chooser.setInitialFileName("students.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = chooser.showSaveDialog(menuBar.getScene().getWindow());
        if (file == null) return;
        try {
            int count = cnUtil.exportToCSV(file);
            updateStatus("Exported " + count + " record(s) to CSV.", false);
        } catch (Exception e) {
            updateStatus("Export failed: " + e.getMessage(), true);
            e.printStackTrace();
        }
    }

    // ── Menu item wired actions ───────────────────────────────────────────────

    @FXML
    protected void addRecord() {
        clearForm();
        first_name.requestFocus();
    }

    @FXML
    protected void editRecordMenu(ActionEvent actionEvent) {
        editRecord();
    }

    @FXML
    protected void deleteRecordMenu(ActionEvent actionEvent) {
        deleteRecord();
    }

    @FXML
    protected void clearFormMenu(ActionEvent actionEvent) {
        clearForm();
    }

    // ── Status bar ────────────────────────────────────────────────────────────

    private void updateStatus(String message, boolean isError) {
        if (statusLabel != null) {
            statusLabel.setText(message);
            statusLabel.setStyle(isError
                    ? "-fx-text-fill: #cc0000; -fx-font-weight: bold;"
                    : "-fx-text-fill: #003300; -fx-font-weight: bold;");
        }
    }
}
