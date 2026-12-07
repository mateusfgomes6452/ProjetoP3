package banco.cruds;

import entidades.Categoria;
import banco.interfaces.ICategoriaDAO;

public class JPACategoriaDAO extends JPABaseDAO<Categoria> implements ICategoriaDAO {

    public JPACategoriaDAO() {
        super(Categoria.class);
    }

    @Override
    public Categoria buscarPorNome(String nome) {
        if (nome == null) {
            return null;
        }
        return buscarUnico("SELECT c FROM Categoria c WHERE LOWER(c.nome) = LOWER(:nome)",
                query -> query.setParameter("nome", nome));
    }
}