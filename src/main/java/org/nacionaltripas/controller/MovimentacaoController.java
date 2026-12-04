package org.nacionaltripas.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.MovimentacaoEstoque;
import org.nacionaltripas.model.Produto;
import org.nacionaltripas.model.TipoMovimentacao;
import org.nacionaltripas.service.MovimentacaoService;
import org.nacionaltripas.service.ProdutoService;
import org.nacionaltripas.util.Alertas;
import org.nacionaltripas.util.Formatos;

public class MovimentacaoController {

    @FXML
    private ComboBox<Produto> cmbProduto;
    @FXML
    private ComboBox<TipoMovimentacao> cmbTipo;
    @FXML
    private TextField txtQuantidade, txtObservacao;
    @FXML
    private Label lblEstoqueAtual;

    @FXML
    private TableView<MovimentacaoEstoque> tabela;
    @FXML
    private TableColumn<MovimentacaoEstoque, String> colData, colProduto, colTipo, colObservacao;
    @FXML
    private TableColumn<MovimentacaoEstoque, Integer> colQuantidade;

    private final MovimentacaoService service = new MovimentacaoService();
    private final ProdutoService produtoService = new ProdutoService();

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoMovimentacao.values()));
        cmbProduto.valueProperty().addListener((obs, antigo, novo) -> atualizarEstoqueAtual(novo));

        colData.setCellValueFactory(d -> new ReadOnlyStringWrapper(Formatos.dataHora(d.getValue().getDataHora())));
        colProduto.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getProduto().toString()));
        colTipo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTipo().getDescricao()));
        colQuantidade.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getQuantidade()));
        colObservacao.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getObservacao()));

        carregarDados();
    }

    @FXML
    private void registrar() {
        try {
            service.registrar(cmbProduto.getValue(), cmbTipo.getValue(), lerQuantidade(), txtObservacao.getText());
            Alertas.info("Movimentação registrada com sucesso!");
            limpar();
            carregarDados();
        } catch (NegocioException e) {
            Alertas.aviso(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.erro("Erro inesperado ao registrar: " + e.getMessage());
        }
    }

    private int lerQuantidade() {
        try {
            return Integer.parseInt(txtQuantidade.getText().trim());
        } catch (NumberFormatException e) {
            throw new NegocioException("Quantidade inválida. Use um número inteiro.");
        }
    }

    private void limpar() {
        cmbProduto.setValue(null);
        cmbTipo.setValue(null);
        txtQuantidade.clear();
        txtObservacao.clear();
        lblEstoqueAtual.setText("");
    }

    private void atualizarEstoqueAtual(Produto produto) {
        if (produto == null) {
            lblEstoqueAtual.setText("");
            return;
        }
        lblEstoqueAtual.setText("Estoque atual: " + produto.getQuantidadeEstoque() + " " + produto.getUnidade()
                + " (mínimo: " + produto.getEstoqueMinimo() + ")");
    }

    // Recarrega os produtos (com o estoque atualizado) e o histórico
    private void carregarDados() {
        cmbProduto.setItems(FXCollections.observableArrayList(produtoService.listar()));
        tabela.setItems(FXCollections.observableArrayList(service.listarRecentes()));
    }
}