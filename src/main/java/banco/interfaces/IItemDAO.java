package banco.interfaces;

import java.util.List;

import entidades.Item;

public interface IItemDAO {

    public abstract void adicionar(Item item);

    public abstract List<Item> listarTodos();

    public abstract Item buscarPorId(Long id);

    public abstract void remover(Long id);

    public abstract void atualizar(Item item);
}