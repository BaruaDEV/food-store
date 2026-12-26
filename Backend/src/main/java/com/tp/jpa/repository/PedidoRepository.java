package com.tp.jpa.repository;

import com.tp.jpa.model.DetallePedido;
import com.tp.jpa.model.Usuario;
import com.tp.jpa.model.Producto;
import com.tp.jpa.model.enums.FormaPago;
import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.enums.Estado;
import com.tp.jpa.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.Map;
import java.util.List;

public class PedidoRepository extends BaseRepository<Pedido> {

    public PedidoRepository() { super(Pedido.class); }

    public List<Pedido> buscarPorEstado(Estado estado) {

        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT p FROM Pedido p"
                + " WHERE p.estado = :estado AND p.eliminado = false";
            return  em.createQuery(jpql, Pedido.class)
                    .setParameter("estado", estado)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Pedido crearPedido(Long usuarioId, FormaPago formaPago, Map<Long, Integer> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El pedido debe tener al menos un producto");
        }
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();

            Usuario usuario = em.find(Usuario.class, usuarioId);
            if(usuario == null || usuario.isEliminado()){
                throw new IllegalArgumentException("El usuario no encontrado");
            }

            Pedido pedido = Pedido.builder()
                    .fecha(LocalDate.now())
                    .formaPago(formaPago)
                    .build();

            for(Map.Entry<Long, Integer> item : items.entrySet()){
                Producto producto = em.find(Producto.class, item.getKey());
                int cantidad = item.getValue();

                if (producto == null || producto.isEliminado()) {
                    throw new IllegalArgumentException("El producto" + item.getKey() + " no encontrado");
                }
                if (!producto.isDisponible()) {
                    throw new IllegalArgumentException("El producto" + producto.getNombre() + " no esta disponible");
                }
                if (cantidad <= 0) {
                    throw new IllegalArgumentException("El cantidad debe ser mayor que 0");
                }
                if (producto.getStock() < cantidad) {
                    throw new IllegalArgumentException("Stock insuficiente de " + producto.getNombre()
                    + " (disponible: " + producto.getStock() + ").");
                }

                pedido.addDetallePedido(cantidad, producto);
                producto.setStock(producto.getStock() - cantidad);
            }
            pedido.calcularTotal();
            em.persist(pedido);
            usuario.getPedidos().add(pedido);
            em.getTransaction().commit();
            return pedido;
        }catch (RuntimeException e){
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }finally {
            em.close();
        }
    }

    public List<Pedido> listarConDetalle() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.detalles"
                    + " WHERE p.eliminado = false";
            return em.createQuery(jpql, Pedido.class).getResultList();
        }finally {
            em.close();
        }
    }

    public boolean cambiarEstado(Long pedidoId ,Estado nuevoEstado) {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            Pedido pedido = em.find(Pedido.class, pedidoId);
            if(pedido == null || pedido.isEliminado()) {
                em.getTransaction().rollback();
                return false;
            }
            pedido.setEstado(nuevoEstado);
            em.getTransaction().commit();
            return true;
        }catch (RuntimeException e){
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }finally {
            em.close();
        }
    }

    public double totalFacturado() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT COALESCE(SUM(p.total), 0.0) FROM Pedido p"
                    + " WHERE p.estado = :estado AND p.eliminado = false";
            return em.createQuery(jpql, Double.class)
                    .setParameter("estado", Estado.TERMINADO)
                    .getSingleResult();
        }finally {
            em.close();
        }
    }
}
