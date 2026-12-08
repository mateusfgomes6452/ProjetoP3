package banco.cruds;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public abstract class JPABaseDAO<C> {

    private final Class<C> classe;

    protected JPABaseDAO(Class<C> classe) {
        this.classe = classe;
    }

    public void adicionar(C entidade) {
        executar(em -> em.persist(entidade));
    }

    public void atualizar(C entidade) {
        executar(em -> em.merge(entidade));
    }

    @SuppressWarnings("java:S2077")
    public List<C> listarTodos() {
        return consultar(em -> em.createQuery(
                "SELECT c FROM " + classe.getSimpleName() + " c ORDER BY c.id",
                classe).getResultList());
    }

    public C buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        return consultar(em -> em.find(classe, id));
    }

    protected C buscarUnico(String jpql, Consumer<TypedQuery<C>> configurar) {
        return consultar(em -> {
            TypedQuery<C> query = em.createQuery(jpql, classe);
            configurar.accept(query);
            return query.setMaxResults(1).getResultList().stream()
                    .findFirst().orElse(null);
        });
    }

    protected List<C> buscarLista(String jpql, Consumer<TypedQuery<C>> configurar) {
        return consultar(em -> {
            TypedQuery<C> query = em.createQuery(jpql, classe);
            configurar.accept(query);
            return query.getResultList();
        });
    }

    protected List<C> buscarLista(String jpql) {
        return consultar(em -> em.createQuery(jpql, classe).getResultList());
    }

    protected void removerPorId(Long id) {
        if (id == null) {
            return;
        }
        executar(em -> {
            C existente = em.find(classe, id);
            if (existente != null) {
                em.remove(existente);
            }
        });
    }

    protected <R> R consultar(Function<EntityManager, R> consulta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return consulta.apply(em);
        } finally {
            em.close();
        }
    }

    protected void executar(Consumer<EntityManager> acao) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            acao.accept(em);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}