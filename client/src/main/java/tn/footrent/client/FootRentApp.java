package tn.footrent.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class FootRentApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        var chargeur = new FXMLLoader(getClass().getResource("/footrent.fxml"));
        stage.setScene(new Scene(chargeur.load(), 1200, 780));
        stage.setMinWidth(940);
        stage.setMinHeight(600);
        stage.setTitle("FootRent");
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}