package banco;

import entidades.Categoria;
import jakarta.persistence.EntityManager;
import repositories.ICategoriaRepositorio;

public class JPACategoriaDAO extends JPABaseDAO<Categoria> implements ICategoriaRepositorio {

	public JPACategoriaDAO() {
		super(Categoria.class);
	}

	@Override
	public Categoria buscarPorNome(String nome) {
		EntityManager em = JPAUtil.getEntityManager();
		
		try {
			return em
					.createQuery("SELECT c FROM Categoria c WHERE LOWER(c.nome) = LOWER(:nome)", Categoria.class)
					.setParameter("nome", nome)
					.setMaxResults(1)
					.getResultStream()
					.findFirst()
					.orElse(null);
		} finally {
			em.close();
		}
		
	}
}
