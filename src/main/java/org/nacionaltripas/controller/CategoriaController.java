package org.nacionaltripas.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.Categoria;
import org.nacionaltripas.service.CategoriaService;
import org.nacionaltripas.util.Alertas;

public class CategoriaController {

    @FXML
    private TextField txtNome;
    @FXML
    private TableView<Categoria> tabela;
    @FXML
    private TableColumn<Categoria, String> colNome;

    private final CategoriaService service = new CategoriaService();
    private Categoria emEdicao;

    @FXML
    private void initialize() {
        colNome.setCellValueFactory(dados -> new ReadOnlyStringWrapper(dados.getValue().getNome()));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antiga, nova) -> {
            if (nova != null) {
                emEdicao = nova;
                txtNome.setText(nova.getNome());
            }
        });

        atualizarTabela();
    }

    @FXML
    private void salvar() {
        try {
            // Cria um objeto novo com o id da linha selecionada (se houver): assim, se a
            // validação falhar, o item mostrado na tabela não é alterado
            Categoria categoria = new Categoria();
            categoria.setId(emEdicao == null ? null : emEdicao.getId());
            categoria.setNome(txtNome.getText());

            service.salvar(categoria);
            Alertas.info("Categoria salva com sucesso!");
            novo();
            atualizarTabela();
        } catch (NegocioException e) {
            Alertas.aviso(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.erro("Erro inesperado ao salvar: " + e.getMessage());
        }
    }

    @FXML
    private void novo() {
        emEdicao = null;
        txtNome.clear();
        tabela.getSelectionModel().clearSelection();
    }

    @FXML
    private void excluir() {
        Categoria selecionada = tabela.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            Alertas.aviso("Selecione uma categoria na tabela.");
            return;
        }
        if (!Alertas.confirmar("Excluir a categoria '" + selecionada.getNome() + "'?")) {
            return;
        }
        try {
            service.excluir(selecionada);
            novo();
            atualizarTabela();
        } catch (NegocioException e) {
            Alertas.aviso(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.erro("Erro inesperado ao excluir: " + e.getMessage());
        }
    }

    private void atualizarTabela() {
        tabela.setItems(FXCollections.observableArrayList(service.listar()));
    }
}