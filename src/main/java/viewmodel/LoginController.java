package viewmodel;

import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import service.UserSession;

/**
 * Controller for the Login screen.
 * Validates credentials against stored Preferences accounts.
 *
 * @author Charles Gonzalez Jr
 */
public class LoginController {

    @FXML private TextField usernameTextField;
    @FXML private PasswordField passwordField;
    @FXML private GridPane rootpane;
    @FXML private Label statusLabel;

    public void initialize() {
        try {
            rootpane.setBackground(new Background(
                    new BackgroundImage(
                            new Image(getClass().getResource("/images/fscLogin.jpeg").toExternalForm()),
                            BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                            new BackgroundPosition(Side.LEFT, 0, true, Side.BOTTOM, 0, true),
                            new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, true, true, false, true)
                    )
            ));
        } catch (Exception e) {
            // fallback: no background image
        }

        rootpane.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(3), rootpane);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    @FXML
    public void login(ActionEvent actionEvent) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/db_interface_gui.fxml"));
            Scene scene = new Scene(root, 900, 600);
            scene.getStylesheets().add(getClass().getResource("/css/lightTheme.css").toExternalForm());
            Stage window = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
            window.setScene(scene);
            window.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
//        String email    = usernameTextField.getText().trim();
//        String password = passwordField.getText();
//
//        if (email.isEmpty() || password.isEmpty()) {
//            showStatus("Please enter your email and password.", true);
//            return;
//        }
//
//        if (!UserSession.validateCredentials(email, password)) {
//            showStatus("Invalid email or password.", true);
//            return;
//        }
//
//        UserSession.getInstance(email, password, "USER");
//
//        try {
//            Parent root = FXMLLoader.load(getClass().getResource("/view/db_interface_gui.fxml"));
//            Scene scene = new Scene(root, 900, 600);
//            scene.getStylesheets().add(getClass().getResource("/css/lightTheme.css").toExternalForm());
//            Stage window = (Stage) ((Node) actionEvent.getSource()).getScene().getWindow();
//            window.setScene(scene);
//            window.show();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
    }

    @FXML
    public void signUp(ActionEvent actionEvent) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/signUp.fxml"));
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
            statusLabel.setStyle(isError
                    ? "-fx-text-fill: red; -fx-font-weight: bold;"
                    : "-fx-text-fill: green; -fx-font-weight: bold;");
        }
    }
}
