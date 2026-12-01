package banco;

import java.util.List;

import entidades.Fornecedor;
import repositories.IFornecedorRepositorio;

public class JPAFornecedorDAO extends JPABaseDAO<Fornecedor> implements IFornecedorRepositorio {

	public JPAFornecedorDAO() {
		super(Fornecedor.class);
	}

	@Override
	public List<Fornecedor> listarTodos() {
		return consultar(em -> em.createQuery("SELECT f FROM Fornecedor f", Fornecedor.class)
				.getResultList());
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
		return consultar(em -> em
				.createQuery("SELECT f FROM Fornecedor f WHERE f.cnpj = :cnpj", Fornecedor.class)
				.setParameter("cnpj", cnpj)
				.setMaxResults(1)
				.getResultStream()
				.findFirst()
				.orElse(null));
	}
}
