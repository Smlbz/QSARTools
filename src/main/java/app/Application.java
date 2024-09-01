package app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class Application extends javafx.application.Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(Application.class.getResource("App-View.fxml"));
        File file = new File("src/main/resources/images/logo.jpg");
        Image image = new Image(file.toURI().toString());
        stage.getIcons().add(image);
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("QSARTools");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}