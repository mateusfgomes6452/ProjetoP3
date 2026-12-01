
package banco;

import jakarta.persistence.*;
import repositories.IContratoRepositorio;

import java.util.List;
import java.util.function.Consumer;

import entidades.ContratoAluguel;

public class JPAContratoDAO implements IContratoRepositorio {

    @Override
    public void adicionar(ContratoAluguel contrato) {
        executar(em -> em.persist(contrato));
    }

    @Override
    public List<ContratoAluguel> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM ContratoAluguel c ORDER BY c.id",
                    ContratoAluguel.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public ContratoAluguel buscarPorId(Long id) {
        if (id == null) {
            return null;
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.find(ContratoAluguel.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public List<ContratoAluguel> buscarPorCliente(Long idCliente) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM ContratoAluguel c WHERE c.cliente.id = :idCliente",
                    ContratoAluguel.class).setParameter("idCliente", idCliente).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public ContratoAluguel buscarContratoAtivoPorItem(Long idItem) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM ContratoAluguel c WHERE c.item.id = :idItem AND c.status = :status",
                    ContratoAluguel.class)
                    .setParameter("idItem", idItem)
                    .setParameter("status", "ATIVO")
                    .setMaxResults(1)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            em.close();
        }
    }

    @Override
    public void remover(ContratoAluguel contrato) {
        executar(em -> {
            ContratoAluguel existente =
                    em.find(ContratoAluguel.class, contrato.getId());

            if (existente != null) {
                em.remove(existente);
            }
        });
    }

    @Override
    public void atualizar(ContratoAluguel contrato) {
        executar(em -> em.merge(contrato));
    }

    private void executar(Consumer<EntityManager> acao) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            acao.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}