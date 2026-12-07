package banco.cruds;

import java.util.List;

import entidades.ContratoAluguel;
import banco.interfaces.IContratoDAO;

public class JPAContratoDAO extends JPABaseDAO<ContratoAluguel> implements IContratoDAO {

    public JPAContratoDAO() {
        super(ContratoAluguel.class);
    }

    @Override
    public List<ContratoAluguel> buscarPorCliente(Long idCliente) {
        if (idCliente == null) {
            return List.of();
        }
        return buscarLista("SELECT c FROM ContratoAluguel c WHERE c.cliente.id = :idCliente",
                query -> query.setParameter("idCliente", idCliente));
    }

    @Override
    public ContratoAluguel buscarContratoAtivoPorItem(Long idItem) {
        if (idItem == null) {
            return null;
        }
        return buscarUnico(
                "SELECT c FROM ContratoAluguel c WHERE c.item.id = :idItem AND c.status = :status",
                query -> query.setParameter("idItem", idItem).setParameter("status", "ATIVO"));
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