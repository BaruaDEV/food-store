package com.tp.jpa.utils;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {
    private static final String PERSISTENCE_UNIT_NAME = "miUnidad";
    private static EntityManagerFactory emf;

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            try {
                emf = Persistence.createEntityManagerFactory(PERSISTENCE_UNIT_NAME);
            }catch (Exception e){
                e.printStackTrace();
                throw new RuntimeException("Error al crear el persistence unit", e);
            }
        }
        return emf;
    }
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
