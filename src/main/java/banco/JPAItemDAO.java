package banco;

import java.util.*;
import java.util.function.Consumer;
import jakarta.persistence.*;
import entidades.Item;
import repositories.IItemRepositorio;

public class JPAItemDAO extends JPABaseDAO<Item> implements IItemRepositorio{

	public JPAItemDAO() {
		super(Item.class);
	}

	@Override
	public List<Item> listarTodos() {
		EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("select i from Item i", Item.class)
                     .getResultList();
        } finally {
            em.close();
        }
	}

	@Override
	public void remover(Long id) {
		executar(em -> {
			Item item = em.find(Item.class, id);
			if(item != null) {
				em.remove(item);
			}
		}
		);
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
            em.close();
        }
	}
}
