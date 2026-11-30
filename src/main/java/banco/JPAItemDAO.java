package banco;

import java.util.*;
import java.util.function.Consumer;
import jakarta.persistence.*;
import entidades.Item;
import repositories.IItemRepositorio;

public class JPAItemDAO implements IItemRepositorio{

	@Override
    public void adicionar(Item item) {
		executar(em -> em.persist(item));
    }
	
	@Override
	public void atualizar(Item item) {
		executar(em -> em.merge(item));
	}

	@Override
	public List<Item> listarTodos() {
		EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("select f from Item i", Item.class)
                     .getResultList();
        } finally {
        	fechar();
        }
	}

	@Override
	public void remover(Long id) {
		EntityManager em = JPAUtil.getEntityManager();
		EntityTransaction tx = em.getTransaction();
		
		Item item = em.getReference(Item.class, id);
		
		tx.begin();
		em.remove(item);
		tx.commit();
	}

	@Override
	public Item buscarPorId(Long id) {
		EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Item.class, id);
        } finally {
        	fechar();
        }
	}
	
	private void executar(Consumer<EntityManager> acao) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            acao.accept(em);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            fechar();
        }
	}
	
	private void fechar() {
		EntityManager em = JPAUtil.getEntityManager();
		em.close();
	}
}
