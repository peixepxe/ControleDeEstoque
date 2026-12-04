package org.nacionaltripas.dao;

import jakarta.persistence.EntityManager;
import org.nacionaltripas.exception.NegocioException;
import org.nacionaltripas.model.MovimentacaoEstoque;
import org.nacionaltripas.model.Produto;
import org.nacionaltripas.model.TipoMovimentacao;
import org.nacionaltripas.util.JpaUtil;

import java.util.List;

public class MovimentacaoDao {

    public void registrar(Long produtoId, TipoMovimentacao tipo, int quantidade, String observacao) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            em.getTransaction().begin();

            Produto produto = em.find(Produto.class, produtoId);
            if (produto == null) {
                throw new NegocioException("Produto não encontrado.");
            }

            if (tipo == TipoMovimentacao.ENTRADA) {
                produto.entrada(quantidade);
            } else {
                produto.saida(quantidade);
            }

            em.persist(new MovimentacaoEstoque(produto, tipo, quantidade, observacao));
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    // JPQL 5: últimas movimentações, da mais recente para a mais antiga
    public List<MovimentacaoEstoque> listarRecentes(int limite) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery("SELECT m FROM MovimentacaoEstoque m ORDER BY m.dataHora DESC",
                            MovimentacaoEstoque.class)
                    .setMaxResults(limite)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}