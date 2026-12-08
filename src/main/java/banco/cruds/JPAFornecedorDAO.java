package banco.cruds;

import entidades.Fornecedor;
import banco.interfaces.IFornecedorDAO;

public class JPAFornecedorDAO extends JPABaseDAO<Fornecedor> implements IFornecedorDAO {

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
        if (cnpj == null) {
            return null;
        }
        return buscarUnico("SELECT f FROM Fornecedor f WHERE f.cnpj = :cnpj",
                query -> query.setParameter("cnpj", cnpj));
    }
}