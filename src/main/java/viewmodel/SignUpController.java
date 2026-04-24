package viewmodel;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UserSession;

import java.util.regex.Pattern;

/**
 * Controller for the Sign Up screen.
 * Validates input and persists new accounts via the Preferences API.
 *
 * @author Charles Gonzalez Jr
 */
public class SignUpController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label statusLabel;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z]{2,50}$");
    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$");

    @FXML
    public void createNewAccount(ActionEvent actionEvent) {
        String firstName = firstNameField.getText().trim();
        String lastName  = lastNameField.getText().trim();
        String email     = emailField.getText().trim();
        String password  = passwordField.getText();
        String confirm   = confirmPasswordField.getText();

        if (!NAME_PATTERN.matcher(firstName).matches()) {
            showStatus("First name must be 2–50 letters only.", true);
            return;
        }
        if (!NAME_PATTERN.matcher(lastName).matches()) {
            showStatus("Last name must be 2–50 letters only.", true);
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showStatus("Please enter a valid email address.", true);
            return;
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            showStatus("Password must be at least 8 characters with uppercase, lowercase, and a digit.", true);
            return;
        }
        if (!password.equals(confirm)) {
            showStatus("Passwords do not match.", true);
            return;
        }

        if (UserSession.validateCredentials(email, password)) {
            showStatus("An account with that email already exists.", true);
            return;
        }

        UserSession.saveAccount(email, password);
        showStatus("Account created! You may now log in.", false);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Account Created");
        alert.setHeaderText(null);
        alert.setContentText("Welcome, " + firstName + "! Your account has been created successfully.");
        alert.showAndWait();

        goBack(actionEvent);
    }

    @FXML
    public void goBack(ActionEvent actionEvent) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/login.fxml"));
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource("/css/lightTheme.css").toExternalForm());
            Stage window = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            window.setScene(scene);
            window.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showStatus(String message, boolean isError) {
        if (statusLabel != null) {
            statusLabel.setText(message);
            statusLabel.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        }
    }
}
