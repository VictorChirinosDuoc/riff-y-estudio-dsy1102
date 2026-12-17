package cl.duoc.riffestudio;

import cl.duoc.riffestudio.config.ConfiguracionVariantes;
import cl.duoc.riffestudio.controller.MainController;
import cl.duoc.riffestudio.dao.ClienteProductorDAO;
import cl.duoc.riffestudio.dao.ClienteProductorMySQLDAO;
import cl.duoc.riffestudio.dao.SesionEstudioDAO;
import cl.duoc.riffestudio.dao.SesionEstudioMySQLDAO;
import cl.duoc.riffestudio.repository.ClienteProductorRepository;
import cl.duoc.riffestudio.repository.SesionEstudioRepository;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        ConfiguracionVariantes variantes = new ConfiguracionVariantes();

        SesionEstudioDAO sesionDAO = new SesionEstudioMySQLDAO();
        ClienteProductorDAO clienteDAO = new ClienteProductorMySQLDAO();

        SesionEstudioRepository sesionRepository = new SesionEstudioRepository(sesionDAO, variantes);
        ClienteProductorRepository clienteRepository = new ClienteProductorRepository(clienteDAO);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/riffestudio/view/MainView.fxml"));
        Parent root = loader.load();

        MainController mainController = loader.getController();
        mainController.inicializarDependencias(sesionRepository, clienteRepository, variantes);

        Scene scene = new Scene(root, 1060, 660);
        scene.getStylesheets().add(getClass().getResource("/cl/duoc/riffestudio/css/main-studio.css").toExternalForm());

        primaryStage.setTitle("Riff & Estudio — Gestión de Sesiones (DSY1102)");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
