package org.nacionaltripas.dao;

import jakarta.persistence.EntityManager;
import org.nacionaltripas.model.Fornecedor;
import org.nacionaltripas.util.JpaUtil;

import java.util.List;

public class FornecedorDao extends GenericDao<Fornecedor> {

    public FornecedorDao() {
        super(Fornecedor.class);
    }

    @Override
    public List<Fornecedor> listarTodos() {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery("SELECT f FROM Fornecedor f ORDER BY f.razaoSocial", Fornecedor.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public boolean existePorCnpj(String cnpj, Long idIgnorado) {
        long id = idIgnorado == null ? -1L : idIgnorado;
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(f) FROM Fornecedor f WHERE f.cnpj = :cnpj AND f.id <> :id", Long.class)
                    .setParameter("cnpj", cnpj)
                    .setParameter("id", id)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    // Quantos produtos usam este fornecedor (relacionamento N:N)
    public long contarProdutos(Long fornecedorId) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery(
                            "SELECT COUNT(p) FROM Produto p JOIN p.fornecedores f WHERE f.id = :id", Long.class)
                    .setParameter("id", fornecedorId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}