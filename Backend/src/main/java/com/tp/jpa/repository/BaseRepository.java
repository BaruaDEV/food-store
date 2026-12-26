package com.tp.jpa.repository;

import com.tp.jpa.model.Base;
import com.tp.jpa.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public abstract class BaseRepository<T extends Base> {
    private final Class<T> entityClass;

    public BaseRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public Class<T> getEntityClass() {
        return entityClass;
    }

    public T guardar(T entidad) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T gestionada;
            if (entidad.getId() == null) {
                em.persist(entidad);             // alta: el ID lo asigna la base y queda en la propia instancia
                gestionada = entidad;
            }else {
                gestionada = em.merge(entidad);  // actualización: el ID está en la copia devuelta
            }
            tx.commit();
            return gestionada;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
                em.close();
        }
    }

    public Optional<T> buscarPorId(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            return Optional.ofNullable(em.find(entityClass, id));
        }finally {
                em.close();
        }
    }
    public List<T> listarActivos() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            // Consulta JPQL: retorna las entidades que no están dadas de baja (eliminado = false).
            // El nombre se arma con getSimpleName() para que funcione con cualquier subclase de Base.
            String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e WHERE e.eliminado = false";
            TypedQuery<T> query = em.createQuery(jpql, entityClass);
            return query.getResultList();
        }finally {
                em.close();
        }
    }
    public boolean eliminarLogico(Long id) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            T entidad = em.find(entityClass, id);
            if (entidad == null || entidad.isEliminado()) {
                return false;
            }
            tx.begin();
            entidad.setEliminado(true);
            em.merge(entidad);
            tx.commit();
            return true;
        }catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }finally {
                em.close();
        }
    }
}
