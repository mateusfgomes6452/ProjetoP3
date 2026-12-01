package banco;

import java.util.List;

import entidades.Item;
import repositories.IItemRepositorio;

public class JPAItemDAO extends JPABaseDAO<Item> implements IItemRepositorio {

	public JPAItemDAO() {
		super(Item.class);
	}

	@Override
	public List<Item> listarTodos() {
		return consultar(em -> em.createQuery("SELECT i FROM Item i", Item.class)
				.getResultList());
	}

	@Override
	public void remover(Long id) {
		executar(em -> {
			Item item = em.find(Item.class, id);
			if (item != null) {
				em.remove(item);
			}
		});
	}
}
