package org.nacionaltripas.service;

import org.nacionaltripas.dao.MovimentacaoDao;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.MovimentacaoEstoque;
import org.nacionaltripas.model.Produto;
import org.nacionaltripas.model.TipoMovimentacao;

import java.util.List;

public class MovimentacaoService {

    private final MovimentacaoDao dao = new MovimentacaoDao();

    public void registrar(Produto produto, TipoMovimentacao tipo, int quantidade, String observacao) {
        if (produto == null) {
            throw new NegocioException("Selecione o produto.");
        }
        if (tipo == null) {
            throw new NegocioException("Selecione o tipo da movimentação.");
        }
        if (quantidade <= 0) {
            throw new NegocioException("A quantidade deve ser maior que zero.");
        }
        String obs = observacao == null ? "" : observacao.trim();
        dao.registrar(produto.getId(), tipo, quantidade, obs);
    }

    public List<MovimentacaoEstoque> listarRecentes() {
        return dao.listarRecentes(200);
    }
}
