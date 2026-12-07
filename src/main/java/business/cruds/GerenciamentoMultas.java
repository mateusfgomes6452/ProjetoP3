
package business.cruds;

import java.util.List;

import business.interfaces.IGerenciamentoMultas;
import entidades.Multa;
import repositories.IMultaRepositorio;

public class GerenciamentoMultas implements IGerenciamentoMultas {

    private final IMultaRepositorio repositorio;

    public GerenciamentoMultas(IMultaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean registrarMulta(Multa multa) {

        if (multa.getId() != null
                && repositorio.buscarPorId(multa.getId()) != null) {
            return false;
        }

        repositorio.adicionar(multa);

        return true;
    }

    @Override
    public Multa buscarMulta(Long id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public List<Multa> listarMultas() {
        return repositorio.listarTodos();
    }

    @Override
    public List<Multa> listarMultasPorContrato(Long idContrato) {
        return repositorio.buscarPorContrato(idContrato);
    }

    @Override
    public List<Multa> listarMultasPendentes() {
        return repositorio.buscarPendentes();
    }

    @Override
    public boolean quitarMulta(Long id) {

        Multa multa = repositorio.buscarPorId(id);

        if (multa == null || multa.isPaga()) {
            return false;
        }

        multa.pagar();

        repositorio.atualizar(multa);

        return true;
    }
}