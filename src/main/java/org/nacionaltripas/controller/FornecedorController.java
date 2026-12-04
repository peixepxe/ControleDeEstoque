package org.nacionaltripas.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.Fornecedor;
import org.nacionaltripas.service.FornecedorService;
import org.nacionaltripas.util.Alertas;
import org.nacionaltripas.util.Formatos;

public class FornecedorController {

    @FXML
    private TextField txtRazaoSocial;
    @FXML
    private TextField txtCnpj;
    @FXML
    private TextField txtTelefone;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtCidade;
    @FXML
    private TextField txtEstado;
    @FXML
    private TextField txtBusca;

    @FXML
    private TableView<Fornecedor> tabela;
    @FXML
    private TableColumn<Fornecedor, String> colRazaoSocial;
    @FXML
    private TableColumn<Fornecedor, String> colCnpj;
    @FXML
    private TableColumn<Fornecedor, String> colTelefone;
    @FXML
    private TableColumn<Fornecedor, String> colEmail;
    @FXML
    private TableColumn<Fornecedor, String> colCidade;

    private final FornecedorService service = new FornecedorService();
    private final ObservableList<Fornecedor> dados = FXCollections.observableArrayList();
    private final FilteredList<Fornecedor> filtrados = new FilteredList<>(dados, f -> true);
    private Fornecedor emEdicao;

    @FXML
    private void initialize() {
        colRazaoSocial.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getRazaoSocial()));
        colCnpj.setCellValueFactory(d -> new ReadOnlyStringWrapper(Formatos.cnpj(d.getValue().getCnpj())));
        colTelefone.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTelefone()));
        colEmail.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getEmail()));
        colCidade.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getCidade() + "/" + d.getValue().getEstado()));

        // Filtro (busca) + ordenação pelo clique no cabeçalho
        SortedList<Fornecedor> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);

        txtBusca.textProperty().addListener((obs, antigo, novo) ->
                filtrados.setPredicate(f -> corresponde(f, novo)));

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                preencherFormulario(novo);
            }
        });

        atualizarTabela();
    }

    @FXML
    private void salvar() {
        try {
            Fornecedor f = new Fornecedor();
            f.setId(emEdicao == null ? null : emEdicao.getId());
            f.setRazaoSocial(txtRazaoSocial.getText());
            f.setCnpj(txtCnpj.getText());
            f.setTelefone(txtTelefone.getText());
            f.setEmail(txtEmail.getText());
            f.setCidade(txtCidade.getText());
            f.setEstado(txtEstado.getText());

            service.salvar(f);
            Alertas.info("Fornecedor salvo com sucesso!");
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
        txtRazaoSocial.clear();
        txtCnpj.clear();
        txtTelefone.clear();
        txtEmail.clear();
        txtCidade.clear();
        txtEstado.clear();
        tabela.getSelectionModel().clearSelection();
    }

    @FXML
    private void excluir() {
        Fornecedor selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alertas.aviso("Selecione um fornecedor na tabela.");
            return;
        }
        if (!Alertas.confirmar("Excluir o fornecedor '" + selecionado.getRazaoSocial() + "'?")) {
            return;
        }
        try {
            service.excluir(selecionado);
            novo();
            atualizarTabela();
        } catch (NegocioException e) {
            Alertas.aviso(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.erro("Erro inesperado ao excluir: " + e.getMessage());
        }
    }

    private void preencherFormulario(Fornecedor f) {
        emEdicao = f;
        txtRazaoSocial.setText(f.getRazaoSocial());
        txtCnpj.setText(Formatos.cnpj(f.getCnpj()));
        txtTelefone.setText(f.getTelefone());
        txtEmail.setText(f.getEmail());
        txtCidade.setText(f.getCidade());
        txtEstado.setText(f.getEstado());
    }

    private boolean corresponde(Fornecedor f, String busca) {
        if (busca == null || busca.isBlank()) {
            return true;
        }
        String termo = busca.trim().toLowerCase();
        return f.getRazaoSocial().toLowerCase().contains(termo)
                || f.getCnpj().contains(termo.replaceAll("[^0-9]", "") + "")
                && !termo.replaceAll("[^0-9]", "").isEmpty()
                || f.getCidade().toLowerCase().contains(termo);
    }

    private void atualizarTabela() {
        dados.setAll(service.listar());
    }
}