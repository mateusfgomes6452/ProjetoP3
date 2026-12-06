package banco;

import entidades.Fornecedor;
import jakarta.persistence.EntityManager;
import repositories.IFornecedorRepositorio;

public class JPAFornecedorDAO extends JPABaseDAO<Fornecedor> implements IFornecedorRepositorio {

	public JPAFornecedorDAO() {
		super(Fornecedor.class);
	}

	@Override
	public void desativar(Long id) {
		executar(em -> {
			Fornecedor f = em.find(Fornecedor.class, id);
			if (f != null) {
				f.desativar();
			}
		});
	}

	@Override
	public Fornecedor buscarPorCnpj(String cnpj) {
		EntityManager em = JPAUtil.getEntityManager();
		
		try {
			return em
					.createQuery("SELECT f FROM Fornecedor f WHERE f.cnpj = :cnpj", Fornecedor.class)
					.setParameter("cnpj", cnpj)
					.setMaxResults(1)
					.getResultStream()
					.findFirst()
					.orElse(null);
		} finally {
			em.close();
		}
	}
}
