package org.nacionaltripas.dao;

import jakarta.persistence.EntityManager;
import org.nacionaltripas.model.Categoria;
import org.nacionaltripas.util.JpaUtil;

import java.util.List;

public class CategoriaDao extends GenericDao<Categoria> {

    public CategoriaDao() {
        super(Categoria.class);
    }

    @Override
    public List<Categoria> listarTodos() {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery("SELECT c FROM Categoria c ORDER BY c.nome", Categoria.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // idIgnorado: ao editar, a própria categoria não conta como duplicada (use null ao criar)
    public boolean existePorNome(String nome, Long idIgnorado) {
        long id = idIgnorado == null ? -1L : idIgnorado;
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            Long total = em.createQuery(
                            "SELECT COUNT(c) FROM Categoria c WHERE LOWER(c.nome) = LOWER(:nome) AND c.id <> :id",
                            Long.class)
                    .setParameter("nome", nome)
                    .setParameter("id", id)
                    .getSingleResult();
            return total > 0;
        } finally {
            em.close();
        }
    }

    public long contarProdutos(Long categoriaId) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery("SELECT COUNT(p) FROM Produto p WHERE p.categoria.id = :id", Long.class)
                    .setParameter("id", categoriaId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}