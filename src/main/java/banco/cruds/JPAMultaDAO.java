package banco.cruds;

import java.util.List;

import entidades.Multa;
import banco.interfaces.IMultaDAO;

public class JPAMultaDAO extends JPABaseDAO<Multa> implements IMultaDAO {

    public JPAMultaDAO() {
        super(Multa.class);
    }

    @Override
    public List<Multa> buscarPorContrato(Long idContrato) {
        if (idContrato == null) {
            return List.of();
        }
        return buscarLista("SELECT m FROM Multa m WHERE m.idContrato = :idContrato",
                query -> query.setParameter("idContrato", idContrato));
    }

    @Override
    public List<Multa> buscarPendentes() {
        return buscarLista("SELECT m FROM Multa m WHERE m.paga = false");
    }
}