package org.nacionaltripas.dao;

import jakarta.persistence.EntityManager;
import org.nacionaltripas.model.Produto;
import org.nacionaltripas.model.ProdutoPerecivel;
import org.nacionaltripas.util.JpaUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProdutoDao extends GenericDao<Produto> {

    public ProdutoDao() {
        super(Produto.class);
    }

    @Override
    public List<Produto> listarTodos() {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery("SELECT p FROM Produto p ORDER BY p.nome", Produto.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public boolean existePorCodigo(String codigo, Long idIgnorado) {
        long id = idIgnorado == null ? -1L : idIgnorado;
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(p) FROM Produto p WHERE LOWER(p.codigo) = LOWER(:codigo) AND p.id <> :id",
                            Long.class)
                    .setParameter("codigo", codigo)
                    .setParameter("id", id)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public long contarMovimentacoes(Long produtoId) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(m) FROM MovimentacaoEstoque m WHERE m.produto.id = :id", Long.class)
                    .setParameter("id", produtoId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    // JPQL 1: produtos com estoque abaixo do mínimo
    public List<Produto> listarEstoqueBaixo() {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Produto p WHERE p.quantidadeEstoque < p.estoqueMinimo ORDER BY p.nome",
                            Produto.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // JPQL 2: perecíveis vencidos ou que vencem até a data limite
    public List<ProdutoPerecivel> listarPereciveisAteData(LocalDate limite) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM ProdutoPerecivel p "
                                    + "WHERE p.dataValidade IS NOT NULL AND p.dataValidade <= :limite "
                                    + "ORDER BY p.dataValidade",
                            ProdutoPerecivel.class)
                    .setParameter("limite", limite)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // JPQL 3: total de itens em estoque por categoria (JOIN + GROUP BY)
    // Cada linha: [0] = nome da categoria, [1] = soma das quantidades
    public List<Object[]> totalPorCategoria() {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery(
                            "SELECT c.nome, SUM(p.quantidadeEstoque) FROM Produto p "
                                    + "JOIN p.categoria c GROUP BY c.nome ORDER BY c.nome",
                            Object[].class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // JPQL 4: valor total do estoque (quantidade x preço de todos os produtos)
    public BigDecimal valorTotalEstoque() {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            BigDecimal total = em.createQuery(
                            "SELECT SUM(p.quantidadeEstoque * p.preco) FROM Produto p", BigDecimal.class)
                    .getSingleResult();
            return total == null ? BigDecimal.ZERO : total;
        } finally {
            em.close();
        }
    }
}