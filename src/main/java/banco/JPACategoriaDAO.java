package banco;

import entidades.Categoria;
import repositories.ICategoriaRepositorio;

public class JPACategoriaDAO extends JPABaseDAO<Categoria> implements ICategoriaRepositorio {

	public JPACategoriaDAO() {
		super(Categoria.class);
	}

	@Override
	public Categoria buscarPorNome(String nome) {
		return consultar(em -> em
				.createQuery("SELECT c FROM Categoria c WHERE LOWER(c.nome) = LOWER(:nome)", Categoria.class)
				.setParameter("nome", nome)
				.setMaxResults(1)
				.getResultStream()
				.findFirst()
				.orElse(null));
	}
}
