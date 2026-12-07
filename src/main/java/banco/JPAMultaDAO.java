package banco;

import java.util.List;
import entidades.Multa;
import repositories.IMultaRepositorio;
import jakarta.persistence.*;

public class JPAMultaDAO extends JPABaseDAO<Multa> implements IMultaRepositorio{

	protected JPAMultaDAO() {
		super(Multa.class);
	}

	@Override
	public List<Multa> buscarPorContrato(Long idContrato) {
		EntityManager em = JPAUtil.getEntityManager();

		try {
			return em.createQuery(
					"SELECT m FROM Multa m WHERE m.idContrato = :idContrato",
					Multa.class)
					.setParameter("idContrato", idContrato)
					.getResultList();
		} finally {
			em.close();
		}
	}

	@Override
	public List<Multa> buscarPendentes() {
		EntityManager em = JPAUtil.getEntityManager();
		
		try {
			return em
					.createQuery("SELECT m FROM Multa m WHERE m.paga = false", Multa.class)
	                .getResultList();
		} finally {
			em.close();
		}
	}
}
