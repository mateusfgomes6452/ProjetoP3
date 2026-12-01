package banco;

import java.util.List;

import entidades.Usuario;
import repositories.IUsuarioRepositorio;

public class JPAUsuarioDAO extends JPABaseDAO<Usuario> implements IUsuarioRepositorio {

	public JPAUsuarioDAO() {
		super(Usuario.class);
	}

	@Override
	public void remover(Usuario usuario) {
		executar(em -> {
			Usuario existente = em.find(Usuario.class, usuario.getId());
			if (existente != null) {
				em.remove(existente);
			}
		});
	}

	@Override
	public List<Usuario> listarTodos() {
		return consultar(em -> em
				.createQuery("SELECT u FROM Usuario u ORDER BY u.id", Usuario.class)
				.getResultList());
	}

	@Override
	public Usuario buscarPorCpf(String cpf) {
		return buscarUnico("SELECT u FROM Usuario u WHERE u.cpf = :valor", cpf);
	}

	// Usada no login: o e-mail é comparado sem diferenciar maiúsculas de minúsculas
	@Override
	public Usuario buscarPorEmail(String email) {
		return buscarUnico("SELECT u FROM Usuario u WHERE LOWER(u.email) = LOWER(:valor)", email);
	}

	private Usuario buscarUnico(String jpql, Object valor) {
		return consultar(em -> em.createQuery(jpql, Usuario.class)
				.setParameter("valor", valor)
				.setMaxResults(1)
				.getResultStream()
				.findFirst()
				.orElse(null));
	}
}
