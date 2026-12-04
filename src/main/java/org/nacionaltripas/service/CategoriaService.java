package org.nacionaltripas.service;

import org.nacionaltripas.dao.CategoriaDao;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.Categoria;

import java.util.List;

public class CategoriaService {

    private static final String[] CATEGORIAS_PADRAO = {
            "Tripa", "Acessório", "Faca", "Condimento", "Caixa", "Uniforme"
    };

    private final CategoriaDao dao = new CategoriaDao();

    public List<Categoria> listar() {
        return dao.listarTodos();
    }

    public Categoria salvar(Categoria categoria) {
        String nome = categoria.getNome() == null ? "" : categoria.getNome().trim();
        if (nome.length() < 3) {
            throw new NegocioException("O nome da categoria deve ter ao menos 3 caracteres.");
        }
        if (dao.existePorNome(nome, categoria.getId())) {
            throw new NegocioException("Já existe uma categoria com esse nome.");
        }
        categoria.setNome(nome);
        return dao.salvar(categoria);
    }

    public void excluir(Categoria categoria) {
        if (dao.contarProdutos(categoria.getId()) > 0) {
            throw new NegocioException("Não é possível excluir: existem produtos nesta categoria.");
        }
        dao.remover(categoria.getId());
    }

    // Chamado na inicialização: cria as categorias iniciais se o banco estiver vazio
    public void cadastrarPadroes() {
        if (dao.listarTodos().isEmpty()) {
            for (String nome : CATEGORIAS_PADRAO) {
                dao.salvar(new Categoria(nome));
            }
        }
    }
}