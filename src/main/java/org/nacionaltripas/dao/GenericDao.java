package org.nacionaltripas.dao;

import jakarta.persistence.EntityManager;
import org.nacionaltripas.util.JpaUtil;

import java.util.List;

public abstract class GenericDao<T> {

    private final Class<T> classe;

    protected GenericDao(Class<T> classe) {
        this.classe = classe;
    }

    // Serve para inserir (id nulo) e atualizar (id preenchido)
    public T salvar(T entidade) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            em.getTransaction().begin();
            T salvo = em.merge(entidade);
            em.getTransaction().commit();
            return salvo;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    public void remover(Long id) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            em.getTransaction().begin();
            T entidade = em.find(classe, id);
            if (entidade != null) {
                em.remove(entidade);
            }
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

    public T buscarPorId(Long id) {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.find(classe, id);
        } finally {
            em.close();
        }
    }

    public List<T> listarTodos() {
        EntityManager em = JpaUtil.criarEntityManager();
        try {
            return em.createQuery("SELECT e FROM " + classe.getSimpleName() + " e", classe).getResultList();
        } finally {
            em.close();
        }
    }
}