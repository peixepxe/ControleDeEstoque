package org.nacionaltripas.service;

import org.nacionaltripas.dao.ProdutoDao;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.Produto;
import org.nacionaltripas.model.ProdutoPerecivel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProdutoService {

    private final ProdutoDao dao = new ProdutoDao();

    public List<Produto> listar() {
        return dao.listarTodos();
    }

    public Produto salvar(Produto produto) {
        validar(produto);
        if (dao.existePorCodigo(produto.getCodigo(), produto.getId())) {
            throw new NegocioException("Já existe um produto com o código " + produto.getCodigo() + ".");
        }
        return dao.salvar(produto);
    }

    public void excluir(Produto produto) {
        if (dao.contarMovimentacoes(produto.getId()) > 0) {
            throw new NegocioException("Não é possível excluir: o produto já possui movimentações de estoque.");
        }
        dao.remover(produto.getId());
    }

    // ----- Relatórios (usam as consultas JPQL do DAO) -----

    public List<Produto> listarEstoqueBaixo() {
        return dao.listarEstoqueBaixo();
    }

    public List<ProdutoPerecivel> listarPereciveisVencendo(int dias) {
        return dao.listarPereciveisAteData(LocalDate.now().plusDays(dias));
    }

    public List<Object[]> totalPorCategoria() {
        return dao.totalPorCategoria();
    }

    public BigDecimal valorTotalEstoque() {
        return dao.valorTotalEstoque();
    }

    private void validar(Produto p) {
        p.setCodigo(p.getCodigo() == null ? "" : p.getCodigo().trim().toUpperCase());
        p.setNome(p.getNome() == null ? "" : p.getNome().trim());
        p.setDescricao(p.getDescricao() == null ? "" : p.getDescricao().trim());

        if (!p.getCodigo().matches("[A-Z0-9-]{3,20}")) {
            throw new NegocioException("O código deve ter de 3 a 20 caracteres (letras, números ou hífen).");
        }
        if (p.getNome().length() < 3) {
            throw new NegocioException("O nome deve ter ao menos 3 caracteres.");
        }
        if (p.getUnidade() == null || p.getUnidade().isBlank()) {
            throw new NegocioException("Selecione a unidade de medida.");
        }
        if (p.getCategoria() == null) {
            throw new NegocioException("Selecione a categoria do produto.");
        }
        if (p.getPreco() == null || p.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new NegocioException("O preço deve ser maior que zero.");
        }
        if (p.getEstoqueMinimo() < 0) {
            throw new NegocioException("O estoque mínimo não pode ser negativo.");
        }
        if (p instanceof ProdutoPerecivel perecivel && perecivel.getDataValidade() == null) {
            throw new NegocioException("Produto perecível precisa de data de validade.");
        }
    }
}