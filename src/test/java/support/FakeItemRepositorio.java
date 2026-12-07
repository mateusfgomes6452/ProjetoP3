package support;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import entidades.Item;
import repositories.IItemRepositorio;

public class FakeItemRepositorio implements IItemRepositorio {

    private final List<Item> itens = new ArrayList<>();
    private long proximoId = 1L;
    private int chamadasSalvar = 0;

    @Override
    public void adicionar(Item item) {
        if (item.getId() == null) {
            IdsDeTeste.atribuir(item, proximoId++);
        } else {
            proximoId = Math.max(proximoId, item.getId() + 1);
        }
        itens.add(item);
    }

    @Override
    public List<Item> listarTodos() {
        return itens;
    }

    @Override
    public Item buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        for (Item item : itens) {
            if (Objects.equals(item.getId(), id)) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void remover(Long id) {
        if (id != null) {
            itens.removeIf(item -> Objects.equals(item.getId(), id));
        }
    }

    public void salvar() {
        chamadasSalvar++;
    }

    public int getChamadasSalvar() {
        return chamadasSalvar;
    }

    @Override
    public void atualizar(Item item) {
        if (item.getId() == null) {
            return;
        }
        for (int i = 0; i < itens.size(); i++) {
            if (Objects.equals(itens.get(i).getId(), item.getId())) {
                itens.set(i, item);
                chamadasSalvar++;
                return;
            }
        }
    }
}