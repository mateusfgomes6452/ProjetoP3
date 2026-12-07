package banco.interfaces;

import java.util.List;

import entidades.Categoria;

public interface ICategoriaDAO {

    public abstract void adicionar(Categoria categoria);

    public abstract List<Categoria> listarTodos();

    public abstract Categoria buscarPorId(Long id);

    public abstract Categoria buscarPorNome(String nome);

    public abstract void atualizar(Categoria categoria);
}
