package banco;

import java.util.List;
import entidades.Categoria;
import jakarta.persistence.*;
import repositories.ICategoriaRepositorio;

public class JPACategoriaDAO extends JPABaseDAO<Categoria> implements ICategoriaRepositorio {

	public JPACategoriaDAO() {
		super(Categoria.class);
	}
	
	@Override 
	public Categoria buscarPorNome(String nome) {
		EntityManager em = JPAUtil.getEntityManager();
		try {
			List<Categoria> resultado = em.createQuery("SELECT c FROM Categoria c WHERE LOWER(c.nome) = LOWER(:nome)", Categoria.class).setParameter("nome",nome).getResultList();
			return resultado.isEmpty() ? null : resultado.get(0);
		} finally {
			em.close();
		}
	}
}
