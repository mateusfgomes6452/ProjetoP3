package banco.cruds;

import entidades.Usuario;
import banco.interfaces.IUsuarioDAO;

public class JPAUsuarioDAO extends JPABaseDAO<Usuario> implements IUsuarioDAO {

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
    public Usuario buscarPorCpf(String cpf) {
        if (cpf == null) {
            return null;
        }
        return buscarUnico("SELECT u FROM Usuario u WHERE u.cpf = :valor",
                query -> query.setParameter("valor", cpf));
    }

    // Usada no login: o e-mail é comparado sem diferenciar maiúsculas de minúsculas.
    @Override
    public Usuario buscarPorEmail(String email) {
        if (email == null) {
            return null;
        }
        return buscarUnico("SELECT u FROM Usuario u WHERE LOWER(u.email) = LOWER(:valor)",
                query -> query.setParameter("valor", email));
    }
}