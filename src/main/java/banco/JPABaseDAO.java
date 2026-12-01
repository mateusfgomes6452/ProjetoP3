package banco;

import java.util.function.Consumer;
import jakarta.persistence.EntityManager;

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
	
	public C buscarPorId(Long id) {
		EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(classe, id);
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
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
	}
}
