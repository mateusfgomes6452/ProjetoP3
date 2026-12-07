package banco.cruds;

import banco.interfaces.IItemDAO;
import entidades.Item;

public class JPAItemDAO extends JPABaseDAO<Item> implements IItemDAO {

	public JPAItemDAO() {
		super(Item.class);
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
