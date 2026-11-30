package banco;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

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
		return consultar(em -> em.createQuery("select i from Item i", Item.class)
                     .getResultList());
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

	@Override
	public Item buscarPorId(Long id) {
		return consultar(em -> em.find(Item.class, id));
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
	
	private <I> I consultar(Function<EntityManager, I> consulta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return consulta.apply(em);
        } finally {
            em.close();
        }
    }
}
