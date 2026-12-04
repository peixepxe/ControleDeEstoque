package org.nacionaltripas.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.BorderPane;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.service.BackupService;
import org.nacionaltripas.util.Alertas;

import java.io.IOException;

public class MainController {

    @FXML
    private BorderPane raiz;

    @FXML
    private void initialize() {
        // Abre a tela de produtos assim que a janela aparece
        Platform.runLater(this::abrirProdutos);
    }

    @FXML
    private void abrirProdutos() {
        carregar("produto-view.fxml");
    }

    @FXML
    private void abrirMovimentacoes() {
        carregar("movimentacao-view.fxml");
    }

    @FXML
    private void abrirCategorias() {
        carregar("categoria-view.fxml");
    }

    @FXML
    private void abrirFornecedores() {
        carregar("fornecedor-view.fxml");
    }

    @FXML
    private void abrirRelatorios() {
        carregar("relatorio-view.fxml");
    }

    @FXML
    private void fazerBackup() {
        try {
            String caminho = new BackupService().fazerBackup();
            Alertas.info("Backup criado com sucesso em: " + caminho);
        } catch (NegocioException e) {
            Alertas.aviso(e.getMessage());
        }
    }

    private void carregar(String arquivo) {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/view/" + arquivo));
            raiz.setCenter(tela);
        } catch (IOException | RuntimeException e) {
            Alertas.erro("Não foi possível abrir a tela " + arquivo + ": " + e.getMessage());
        }
    }
}