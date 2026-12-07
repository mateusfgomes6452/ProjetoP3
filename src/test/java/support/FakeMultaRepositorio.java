package support;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import entidades.Multa;
import repositories.IMultaRepositorio;

public class FakeMultaRepositorio implements IMultaRepositorio {

    private final List<Multa> multas = new ArrayList<>();
    private long proximoId = 1L;
    private int chamadasSalvar = 0;

    @Override
    public void adicionar(Multa multa) {
        if (multa.getId() == null) {
            IdsDeTeste.atribuir(multa, proximoId++);
        } else {
            proximoId = Math.max(proximoId, multa.getId() + 1);
        }
        multas.add(multa);
    }

    @Override
    public List<Multa> listarTodos() {
        return multas;
    }

    @Override
    public Multa buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        for (Multa multa : multas) {
            if (Objects.equals(multa.getId(), id)) {
                return multa;
            }
        }
        return null;
    }

    @Override
    public List<Multa> buscarPorContrato(Long idContrato) {
        List<Multa> resultado = new ArrayList<>();
        if (idContrato == null) {
            return resultado;
        }
        for (Multa multa : multas) {
            if (Objects.equals(multa.getIdContrato(), idContrato)) {
                resultado.add(multa);
            }
        }
        return resultado;
    }

    @Override
    public List<Multa> buscarPendentes() {
        List<Multa> resultado = new ArrayList<>();
        for (Multa multa : multas) {
            if (!multa.isPaga()) {
                resultado.add(multa);
            }
        }
        return resultado;
    }

    public void salvar() {
        chamadasSalvar++;
    }

    public int getChamadasSalvar() {
        return chamadasSalvar;
    }

    @Override
    public void atualizar(Multa multa) {
        if (multa.getId() == null) {
            return;
        }
        for (int i = 0; i < multas.size(); i++) {
            if (Objects.equals(multas.get(i).getId(), multa.getId())) {
                multas.set(i, multa);
                chamadasSalvar++;
                return;
            }
        }
    }
}