package banco;

import java.util.List;

import entidades.ContratoAluguel;
import repositories.IContratoRepositorio;

public class JPAContratoDAO extends JPABaseDAO<ContratoAluguel> implements IContratoRepositorio {

	public JPAContratoDAO() {
		super(ContratoAluguel.class);
	}

	@Override
	public List<ContratoAluguel> listarTodos() {
		return consultar(em -> em
				.createQuery("SELECT c FROM ContratoAluguel c ORDER BY c.id", ContratoAluguel.class)
				.getResultList());
	}

	@Override
	public List<ContratoAluguel> buscarPorCliente(Long idCliente) {
		return consultar(em -> em
				.createQuery("SELECT c FROM ContratoAluguel c WHERE c.cliente.id = :idCliente",
						ContratoAluguel.class)
				.setParameter("idCliente", idCliente)
				.getResultList());
	}

	@Override
	public ContratoAluguel buscarContratoAtivoPorItem(Long idItem) {
		return consultar(em -> em
				.createQuery("SELECT c FROM ContratoAluguel c WHERE c.item.id = :idItem AND c.status = :status",
						ContratoAluguel.class)
				.setParameter("idItem", idItem)
				.setParameter("status", "ATIVO")
				.setMaxResults(1)
				.getResultStream()
				.findFirst()
				.orElse(null));
	}

	@Override
	public void remover(ContratoAluguel contrato) {
		executar(em -> {
			ContratoAluguel existente = em.find(ContratoAluguel.class, contrato.getId());
			if (existente != null) {
				em.remove(existente);
			}
		});
	}
}
