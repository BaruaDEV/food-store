package com.tp.jpa.repository;

import com.tp.jpa.model.Pedido;
import com.tp.jpa.model.Usuario;
import com.tp.jpa.utils.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class UsuarioRepository extends BaseRepository<Usuario>{

    public UsuarioRepository() { super(Usuario.class); }

    public Optional<Usuario>buscarPorMail(String mail){

        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            String jpql = "SELECT u FROM Usuario u"
                    + " WHERE u.mail = :email AND u.eliminado = false";
            return em.createQuery(jpql, Usuario.class)
                    .setParameter("email", mail)
                    .getResultStream()
                    .findFirst();
        }finally {
            em.close();
        }
    }

    public List<Pedido> buscarPedidosPorUsuario(Long usuarioId){
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();

        try {
            String jpql = "SELECT p FROM Usuario u JOIN u.pedidos p"
                    + " WHERE u.id = :uid AND p.eliminado = false";
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("uid", usuarioId)
                    .getResultList();
        }finally {
            em.close();
        }
    }
}
