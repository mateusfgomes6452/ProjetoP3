
package business.cruds;

import java.util.List;

import business.interfaces.IGerenciamentoItens;
import entidades.Item;
import repositories.IItemRepositorio;

public class GerenciamentoItens implements IGerenciamentoItens {

    private final IItemRepositorio repositorio;

    public GerenciamentoItens(IItemRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean cadastrarItem(Item item) {

        if (item.getId() != null
                && repositorio.buscarPorId(item.getId()) != null) {
            return false;
        }

        repositorio.adicionar(item);

        return true;
    }

    @Override
    public Item buscarItem(Long id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public List<Item> listarItens() {
        return repositorio.listarTodos();
    }

    @Override
    public boolean atualizarItem(Item itemNovo) {

        if (itemNovo == null || itemNovo.getId() == null) {
            return false;
        }

        if (repositorio.buscarPorId(itemNovo.getId()) == null) {
            return false;
        }

        repositorio.atualizar(itemNovo);

        return true;
    }

    @Override
    public boolean excluirItem(Long id) {

        Item item = repositorio.buscarPorId(id);

        if (item == null
                || !item.isAtivo()
                || item.estaAlugado()) {
            return false;
        }

        item.desativar();

        repositorio.atualizar(item);

        return true;
    }
}