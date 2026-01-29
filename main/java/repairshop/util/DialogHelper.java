package repairshop.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;

public class DialogHelper {

    public static void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showErrorAlert(String message) {
        showAlert("Ошибка", message, Alert.AlertType.ERROR);
    }

    public static void showInfoAlert(String message) {
        showAlert("Информация", message, Alert.AlertType.INFORMATION);
    }

    public static void showWarningAlert(String message) {
        showAlert("Внимание", message, Alert.AlertType.WARNING);
    }

    public static boolean showConfirmationAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        return alert.showAndWait().get() == javafx.scene.control.ButtonType.OK;
    }

    public static <T> T showDialog(String fxmlPath, String title, Window owner,
                                   DialogInitializer<T> initializer) throws IOException {
        FXMLLoader loader = new FXMLLoader(DialogHelper.class.getResource(fxmlPath));
        Stage dialogStage = new Stage();
        dialogStage.setTitle(title);
        dialogStage.initModality(Modality.WINDOW_MODAL);
        dialogStage.initOwner(owner);

        Scene scene = new Scene(loader.load());
        dialogStage.setScene(scene);

        T controller = loader.getController();
        if (initializer != null) {
            initializer.initialize(controller, dialogStage);
        }

        dialogStage.showAndWait();

        return controller;
    }

    @FunctionalInterface
    public interface DialogInitializer<T> {
        void initialize(T controller, Stage dialogStage);
    }
}