package org.nacionaltripas;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.nacionaltripas.service.CategoriaService;
import org.nacionaltripas.util.Alertas;
import org.nacionaltripas.util.JpaUtil;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        try {
            // Também abre a conexão com o banco; se falhar, avisa e encerra
            new CategoriaService().cadastrarPadroes();
        } catch (Throwable e) {
            Alertas.erro("Não foi possível iniciar o banco de dados: " + e.getMessage());
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/view/main-view.fxml"));
        Scene cena = new Scene(loader.load(), 1200, 760);
        stage.setTitle("Nacional Tripas - Controle de Estoque");
        stage.setScene(cena);
        stage.show();
    }

    @Override
    public void stop() {
        try {
            JpaUtil.fechar();
        } catch (Throwable ignorado) {
            // banco nem chegou a abrir
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}