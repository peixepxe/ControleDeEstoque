package org.nacionaltripas.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.Produto;
import org.nacionaltripas.model.ProdutoPerecivel;
import org.nacionaltripas.service.ProdutoService;
import org.nacionaltripas.util.Alertas;
import org.nacionaltripas.util.Formatos;

public class RelatorioController {

    @FXML
    private Label lblValorTotal;

    @FXML
    private Spinner<Integer> spnDiasValidade;

    // Tabela 1: Estoque baixo
    @FXML
    private TableView<Produto> tblEstoqueBaixo;
    @FXML
    private TableColumn<Produto, String> colBaixoCodigo, colBaixoNome, colBaixoUnidade;
    @FXML
    private TableColumn<Produto, Integer> colBaixoAtual, colBaixoMinimo;

    // Tabela 2: Perecíveis vencidos ou vencendo
    @FXML
    private TableView<ProdutoPerecivel> tblValidade;
    @FXML
    private TableColumn<ProdutoPerecivel, String> colValCodigo, colValNome, colValSituacao;
    @FXML
    private TableColumn<ProdutoPerecivel, Integer> colValEstoque;

    // Tabela 3: Total por categoria
    @FXML
    private TableView<Object[]> tblCategoria;
    @FXML
    private TableColumn<Object[], String> colCatNome;
    @FXML
    private TableColumn<Object[], Long> colCatTotal;

    private final ProdutoService produtoService = new ProdutoService();

    @FXML
    private void initialize() {
        spnDiasValidade.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 365, 15));
        spnDiasValidade.valueProperty().addListener((obs, antigo, novo) -> atualizarValidade());

        configurarTabelas();
        atualizarTudo();
    }

    private void configurarTabelas() {
        colBaixoCodigo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCodigo()));
        colBaixoNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colBaixoAtual.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getQuantidadeEstoque()));
        colBaixoMinimo.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getEstoqueMinimo()));
        colBaixoUnidade.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getUnidade()));

        colValCodigo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCodigo()));
        colValNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colValEstoque.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getQuantidadeEstoque()));
        colValSituacao.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getSituacaoValidade()));

        colCatNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(String.valueOf(d.getValue()[0])));
        colCatTotal.setCellValueFactory(d -> {
            Object soma = d.getValue()[1];
            long valor = soma instanceof Number n ? n.longValue() : 0L;
            return new ReadOnlyObjectWrapper<>(valor);
        });
    }

    @FXML
    private void atualizarTudo() {
        try {
            lblValorTotal.setText(Formatos.moeda(produtoService.valorTotalEstoque()));
            tblEstoqueBaixo.setItems(FXCollections.observableArrayList(produtoService.listarEstoqueBaixo()));
            tblCategoria.setItems(FXCollections.observableArrayList(produtoService.totalPorCategoria()));
            atualizarValidade();
        } catch (NegocioException e) {
            Alertas.aviso(e.getMessage());
        } catch (RuntimeException e) {
            Alertas.erro("Erro ao carregar relatórios: " + e.getMessage());
        }
    }

    private void atualizarValidade() {
        int dias = spnDiasValidade.getValue() == null ? 0 : spnDiasValidade.getValue();
        tblValidade.setItems(FXCollections.observableArrayList(produtoService.listarPereciveisVencendo(dias)));
    }
}