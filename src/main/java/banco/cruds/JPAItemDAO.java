package banco.cruds;

import entidades.Item;
import banco.interfaces.IItemDAO;

public class JPAItemDAO extends JPABaseDAO<Item> implements IItemDAO {

    public JPAItemDAO() {
        super(Item.class);
    }

    @Override
    public void remover(Long id) {
        removerPorId(id);
    }
}