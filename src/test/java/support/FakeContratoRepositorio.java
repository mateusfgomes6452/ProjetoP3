
package support;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import entidades.ContratoAluguel;
import repositories.IContratoRepositorio;

public class FakeContratoRepositorio implements IContratoRepositorio {

    private final List<ContratoAluguel> contratos = new ArrayList<>();

    private long proximoId = 1L;
    private int chamadasSalvar = 0;

    @Override
    public void adicionar(ContratoAluguel contrato) {

        if (contrato.getId() == null) {
            IdsDeTeste.atribuir(contrato, proximoId++);
        } else {
            proximoId = Math.max(proximoId, contrato.getId() + 1);
        }

        contratos.add(contrato);
    }

    @Override
    public List<ContratoAluguel> listarTodos() {
        return new ArrayList<>(contratos);
    }

    @Override
    public ContratoAluguel buscarPorId(Long id) {

        if (id == null) {
            return null;
        }

        for (ContratoAluguel contrato : contratos) {
            if (Objects.equals(contrato.getId(), id)) {
                return contrato;
            }
        }

        return null;
    }

    @Override
    public List<ContratoAluguel> buscarPorCliente(Long idCliente) {

        List<ContratoAluguel> resultado = new ArrayList<>();

        if (idCliente == null) {
            return resultado;
        }

        for (ContratoAluguel contrato : contratos) {
            if (Objects.equals(
                    contrato.getCliente().getId(), idCliente)) {
                resultado.add(contrato);
            }
        }

        return resultado;
    }

    @Override
    public ContratoAluguel buscarContratoAtivoPorItem(Long idItem) {

        if (idItem == null) {
            return null;
        }

        for (ContratoAluguel contrato : contratos) {
            if (Objects.equals(contrato.getItem().getId(), idItem)
                    && contrato.estaAtivo()) {
                return contrato;
            }
        }

        return null;
    }

    @Override
    public void remover(ContratoAluguel contrato) {

        if (contrato.getId() != null) {
            contratos.removeIf(existente ->
                    Objects.equals(
                            existente.getId(), contrato.getId()));
        }
    }

    @Override
    public void atualizar(ContratoAluguel contrato) {

        if (contrato.getId() == null) {
            return;
        }

        for (int i = 0; i < contratos.size(); i++) {
            if (Objects.equals(
                    contratos.get(i).getId(), contrato.getId())) {

                contratos.set(i, contrato);
                chamadasSalvar++;
                return;
            }
        }
    }

    public int getChamadasSalvar() {
        return chamadasSalvar;
    }
}