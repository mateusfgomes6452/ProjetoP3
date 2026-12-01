
package banco;

import jakarta.persistence.*;
import repositories.IContratoRepositorio;
import java.util.List;
import entidades.ContratoAluguel;

public class JPAContratoDAO extends JPABaseDAO<ContratoAluguel> implements IContratoRepositorio {

    public JPAContratoDAO() {
		super(ContratoAluguel.class);
	}

    @Override
    public List<ContratoAluguel> buscarPorCliente(Long idCliente) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM ContratoAluguel c WHERE c.cliente.id = :idCliente",
                    ContratoAluguel.class).setParameter("idCliente", idCliente).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public ContratoAluguel buscarContratoAtivoPorItem(Long idItem) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT c FROM ContratoAluguel c WHERE c.item.id = :idItem AND c.status = :status",
                    ContratoAluguel.class)
                    .setParameter("idItem", idItem)
                    .setParameter("status", "ATIVO")
                    .setMaxResults(1)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            em.close();
        }
    }

    @Override
    public void remover(ContratoAluguel contrato) {
        executar(em -> {
            ContratoAluguel existente =
                    em.find(ContratoAluguel.class, contrato.getId());

            if (existente != null) {
                em.remove(existente);
            }
        });
    }
}