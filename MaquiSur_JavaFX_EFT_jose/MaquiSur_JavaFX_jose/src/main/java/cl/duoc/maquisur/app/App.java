package cl.duoc.maquisur.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/maquisur/view/main-view.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1140, 680);
        scene.getStylesheets().add(getClass().getResource("/cl/duoc/maquisur/css/styles.css").toExternalForm());

        stage.setTitle("MaquiSur Arriendos — DSY1102 EFT");
        stage.setMinWidth(980);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
