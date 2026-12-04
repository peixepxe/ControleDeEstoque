package org.nacionaltripas.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public final class JpaUtil {

    private static final EntityManagerFactory FABRICA =
            Persistence.createEntityManagerFactory("nacionaltripas");

    private JpaUtil() {
    }

    public static EntityManager criarEntityManager() {
        return FABRICA.createEntityManager();
    }

    public static void fechar() {
        if (FABRICA.isOpen()) {
            FABRICA.close();
        }
    }
}