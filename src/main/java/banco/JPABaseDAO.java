package banco;

import java.util.List;
import java.util.function.Consumer;
import jakarta.persistence.*;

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
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM " + classe.getSimpleName() + " c ORDER BY c.id", classe).getResultList();
        } finally { 
            em.close();
        }
    }
	
	public C buscarPorId(Long id) {
		if (id == null) {
            return null;
        }
		
		EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(classe, id);
        } finally {
            em.close();
        }
	}
	
	protected void executar(Consumer<EntityManager> acao) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            acao.accept(em);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
