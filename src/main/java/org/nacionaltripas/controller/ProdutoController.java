package org.nacionaltripas.controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.Categoria;
import org.nacionaltripas.model.Fornecedor;
import org.nacionaltripas.model.Produto;
import org.nacionaltripas.model.ProdutoNaoPerecivel;
import org.nacionaltripas.model.ProdutoPerecivel;
import org.nacionaltripas.service.CategoriaService;
import org.nacionaltripas.service.FornecedorService;
import org.nacionaltripas.service.ProdutoService;
import org.nacionaltripas.util.Alertas;
import org.nacionaltripas.util.Formatos;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;

public class ProdutoController {

    private static final String TIPO_PERECIVEL = "Perecível";
    private static final String TIPO_NAO_PERECIVEL = "Não perecível";

    // ----- Formulário -----
    @FXML
    private TextField txtCodigo, txtNome, txtDescricao, txtPreco, txtEstoqueMinimo;
    @FXML
    private ComboBox<String> cmbTipo, cmbUnidade;
    @FXML
    private ComboBox<Categoria> cmbCategoria;
    @FXML
    private DatePicker dpValidade;
    @FXML
    private ListView<Fornecedor> lstFornecedores;

    // ----- Filtros -----
    @FXML
    private TextField txtBusca;
    @FXML
    private ComboBox<Categoria> cmbFiltroCategoria;
    @FXML
    private CheckBox chkEstoqueBaixo;

    // ----- Tabela -----
    @FXML
    private TableView<Produto> tabela;
    @FXML
    private TableColumn<Produto, String> colCodigo, colNome, colCategoria, colTipo, colUnidade, colValidade;
    @FXML
    private TableColumn<Produto, Integer> colQuantidade;
    @FXML
    private TableColumn<Produto, BigDecimal> colPreco;

    private final ProdutoService service = new ProdutoService();
    private final CategoriaService categoriaService = new CategoriaService();
    private final FornecedorService fornecedorService = new FornecedorService();

    private final ObservableList<Produto> dados = FXCollections.observableArrayList();
    private final FilteredList<Produto> filtrados = new FilteredList<>(dados, p -> true);
    private Produto emEdicao;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_PERECIVEL, TIPO_NAO_PERECIVEL));
        cmbUnidade.setItems(FXCollections.observableArrayList("kg", "un", "cx", "pct", "rolo", "par", "saco"));
        lstFornecedores.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        // Só perecíveis têm data de validade
        dpValidade.setDisable(true);
        cmbTipo.valueProperty().addListener((obs, antigo, novo) -> {
            boolean perecivel = TIPO_PERECIVEL.equals(novo);
            dpValidade.setDisable(!perecivel);
            if (!perecivel) {
                dpValidade.setValue(null);
            }
        });

        configurarColunas();

        // Filtro + ordenação pelo cabeçalho das colunas
        SortedList<Produto> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabela.comparatorProperty());
        tabela.setItems(ordenados);

        txtBusca.textProperty().addListener((obs, antigo, novo) -> aplicarFiltro());
        cmbFiltroCategoria.valueProperty().addListener((obs, antigo, novo) -> aplicarFiltro());

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                preencherFormulario(novo);
            }
        });

        carregarListas();
        atualizarTabela();
    }

    private void configurarColunas() {
        colCodigo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCodigo()));
        colNome.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getNome()));
        colCategoria.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCategoria().getNome()));
        colTipo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTipoDescricao()));
        colUnidade.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getUnidade()));
        colQuantidade.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getQuantidadeEstoque()));
        colPreco.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getPreco()));
        // Polimorfismo: cada subclasse responde de um jeito
        colValidade.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getSituacaoValidade()));

        colPreco.setCellFactory(coluna -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal valor, boolean vazio) {
                super.updateItem(valor, vazio);
                setText(vazio || valor == null ? null : Formatos.moeda(valor));
            }
        });

        // Linha vermelha quando o estoque está abaixo do mínimo
        tabela.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Produto produto, boolean vazio) {
                super.updateItem(produto, vazio);
                if (vazio || produto == null || !produto.isEstoqueBaixo()) {
                    setStyle("");
                } else {
                    setStyle("-fx-background-color: #fde2e2;");
                }
            }
        });
    }

    // Recarrega os itens dos combos e da lista de fornecedores
    private void carregarListas() {
        ObservableList<Categoria> categorias = FXCollections.observableArrayList(categoriaService.listar());
        cmbCategoria.setItems(categorias);
        cmbFiltroCategoria.setItems(FXCollections.observableArrayList(categorias));
        lstFornecedores.setItems(FXCollections.observableArrayList(fornecedorService.listar()));
    }

    @FXML
    private void salvar() {
        try {
            if (cmbTipo.getValue() == null) {
                throw new NegocioException("Selecione o tipo do produto (perecível ou não perecível).");
            }

            // O tipo escolhido decide qual subclasse será criada
            Produto produto;
            if (TIPO_PERECIVEL.equals(cmbTipo.getValue())) {
                ProdutoPerecivel perecivel = new ProdutoPerecivel();
                perecivel.setDataValidade(dpValidade.getValue());
                produto = perecivel;
            } else {
                produto = new ProdutoNaoPerecivel();
            }

            // O estoque nunca é digitado aqui: só muda pelas movimentações
            produto.setId(emEdicao == null ? null : emEdicao.getId());
            produto.setQuantidadeEstoque(emEdicao == null ? 0 : emEdicao.getQuantidadeEstoque());

            produto.setCodigo(txtCodigo.getText());
            produto.setNome(txtNome.getText());
            produto.setDescricao(txtDescricao.getText());
            produto.setUnidade(cmbUnidade.getValue());
            produto.setCategoria(cmbCategoria.getValue());
            produto.setPreco(lerPreco());
            produto.setEstoqueMinimo(lerEstoqueMinimo());
            produto.setFornecedores(new HashSet<>(lstFornecedores.getSelectionModel().getSelectedItems()));

            service.salvar(produto);
            Alertas.info("Produto salvo com sucesso!");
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
        txtCodigo.clear();
        txtNome.clear();
        txtDescricao.clear();
        txtPreco.clear();
        txtEstoqueMinimo.setText("0");
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        cmbCategoria.setValue(null);
        cmbUnidade.setValue(null);
        dpValidade.setValue(null);
        lstFornecedores.getSelectionModel().clearSelection();
        tabela.getSelectionModel().clearSelection();
    }

    @FXML
    private void excluir() {
        Produto selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alertas.aviso("Selecione um produto na tabela.");
            return;
        }
        if (!Alertas.confirmar("Excluir o produto '" + selecionado.getNome() + "'?")) {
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

    @FXML
    private void aplicarFiltro() {
        String termo = txtBusca.getText() == null ? "" : txtBusca.getText().trim().toLowerCase();
        Categoria categoria = cmbFiltroCategoria.getValue();
        boolean somenteBaixo = chkEstoqueBaixo.isSelected();

        filtrados.setPredicate(p -> {
            boolean textoOk = termo.isEmpty()
                    || p.getNome().toLowerCase().contains(termo)
                    || p.getCodigo().toLowerCase().contains(termo);
            boolean categoriaOk = categoria == null
                    || p.getCategoria().getId().equals(categoria.getId());
            boolean estoqueOk = !somenteBaixo || p.isEstoqueBaixo();
            return textoOk && categoriaOk && estoqueOk;
        });
    }

    @FXML
    private void limparFiltros() {
        txtBusca.clear();
        cmbFiltroCategoria.setValue(null);
        chkEstoqueBaixo.setSelected(false);
        aplicarFiltro();
    }

    private void preencherFormulario(Produto p) {
        emEdicao = p;
        txtCodigo.setText(p.getCodigo());
        txtNome.setText(p.getNome());
        txtDescricao.setText(p.getDescricao());
        cmbTipo.setValue(p.getTipoDescricao());
        cmbTipo.setDisable(true); // o tipo não pode mudar depois de criado
        cmbCategoria.setValue(p.getCategoria());
        cmbUnidade.setValue(p.getUnidade());
        txtPreco.setText(p.getPreco().toPlainString().replace(".", ","));
        txtEstoqueMinimo.setText(String.valueOf(p.getEstoqueMinimo()));
        dpValidade.setValue(p instanceof ProdutoPerecivel perecivel ? perecivel.getDataValidade() : null);

        lstFornecedores.getSelectionModel().clearSelection();
        for (Fornecedor f : p.getFornecedores()) {
            lstFornecedores.getSelectionModel().select(f);
        }
    }

    private BigDecimal lerPreco() {
        String texto = txtPreco.getText() == null ? "" : txtPreco.getText().trim().replace(",", ".");
        try {
            return new BigDecimal(texto).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new NegocioException("Preço inválido. Use apenas números (ex.: 12,50).");
        }
    }

    private int lerEstoqueMinimo() {
        try {
            return Integer.parseInt(txtEstoqueMinimo.getText().trim());
        } catch (NumberFormatException e) {
            throw new NegocioException("Estoque mínimo inválido. Use um número inteiro.");
        }
    }

    private void atualizarTabela() {
        dados.setAll(service.listar());
    }
}