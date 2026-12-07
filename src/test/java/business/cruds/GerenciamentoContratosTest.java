
package business.cruds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import entidades.Categoria;
import entidades.Cliente;
import entidades.ContratoAluguel;
import entidades.Fornecedor;
import entidades.Item;

import support.FakeContratoRepositorio;
import support.IdsDeTeste;

@DisplayName("GerenciamentoContratos")
class GerenciamentoContratosTest {

    private FakeContratoRepositorio repositorio;
    private GerenciamentoContratos gerenciamentoContratos;

    private Cliente cliente;
    private Item item;

    @BeforeEach
    void setUp() {

        repositorio = new FakeContratoRepositorio();

        gerenciamentoContratos =
                new GerenciamentoContratos(repositorio);

        Categoria categoria = new Categoria(
                new Categoria.Infos(
                        "Ferramentas",
                        "Ferramentas em geral"));

        Fornecedor fornecedor = new Fornecedor(
                new Fornecedor.Infos(
                        "Fornecedor XPTO",
                        "00.000.000/0001-00",
                        "contato@xpto.com",
                        "8199999999"));

        cliente = new Cliente(
                new Cliente.Infos(
                        "Maria Silva",
                        "maria@email.com",
                        "111.111.111-11",
                        "senha123"));

        item = new Item(
                new Item.Infos(
                        "Furadeira",
                        "Furadeira de impacto",
                        "BOM"),
                new Item.ValoresItem(20.0, 500.0),
                categoria,
                fornecedor);

        cliente.setId(1L);
        IdsDeTeste.atribuir(item, 1L);
    }

    private ContratoAluguel novoContrato() {

        return new ContratoAluguel(
                cliente,
                item,
                new ContratoAluguel.Datas(
                        "2026-01-01",
                        "2026-01-10"),
                100.0);
    }

    @Test
    @DisplayName("cadastrarContrato deve cadastrar um contrato válido")
    void deveCadastrarContratoValido() {

        ContratoAluguel contrato = novoContrato();

        boolean resultado =
                gerenciamentoContratos.cadastrarContrato(contrato);

        assertTrue(resultado);
        assertNotNull(contrato.getId());

        assertEquals(
                1,
                gerenciamentoContratos.listarContratos().size());
    }

    @Test
    @DisplayName("o ID deve ser atribuído durante a persistência")
    void deveGerarIdAutomaticamente() {

        ContratoAluguel contrato = novoContrato();

        assertNull(contrato.getId());

        gerenciamentoContratos.cadastrarContrato(contrato);

        assertNotNull(contrato.getId());
    }

    @Test
    @DisplayName("cadastrarContrato deve rejeitar IDs duplicados")
    void deveRejeitarContratoComIdDuplicado() {

        ContratoAluguel primeiro = novoContrato();

        gerenciamentoContratos.cadastrarContrato(primeiro);
        gerenciamentoContratos.finalizarContrato(primeiro.getId());

        ContratoAluguel segundo = novoContrato();

        IdsDeTeste.atribuir(segundo, primeiro.getId());

        boolean resultado =
                gerenciamentoContratos.cadastrarContrato(segundo);

        assertFalse(resultado);

        assertEquals(
                1,
                gerenciamentoContratos.listarContratos().size());
    }

    @Test
    @DisplayName("cadastrarContrato deve rejeitar item já alugado")
    void deveRejeitarItemJaAlugado() {

        gerenciamentoContratos.cadastrarContrato(novoContrato());

        boolean resultado =
                gerenciamentoContratos.cadastrarContrato(novoContrato());

        assertFalse(resultado);

        assertEquals(
                1,
                gerenciamentoContratos.listarContratos().size());
    }

    @Test
    @DisplayName("deve permitir novo contrato após a finalização do anterior")
    void devePermitirQuandoContratoAnteriorFoiFinalizado() {

        ContratoAluguel contratoAntigo = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contratoAntigo);

        gerenciamentoContratos.finalizarContrato(
                contratoAntigo.getId());

        ContratoAluguel novoContrato = novoContrato();

        boolean resultado =
                gerenciamentoContratos.cadastrarContrato(novoContrato);

        assertTrue(resultado);

        assertNotEquals(
                contratoAntigo.getId(),
                novoContrato.getId());
    }

    @Test
    @DisplayName("buscarContrato deve retornar o contrato existente")
    void deveRetornarContratoExistente() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);

        assertNotNull(
                gerenciamentoContratos.buscarContrato(
                        contrato.getId()));
    }

    @Test
    @DisplayName("buscarContrato deve retornar null quando não existir")
    void deveRetornarNullAoBuscarContratoInexistente() {

        assertNull(gerenciamentoContratos.buscarContrato(999L));
    }

    @Test
    @DisplayName("finalizarContrato deve retornar false quando não existir")
    void deveRetornarFalseAoFinalizarContratoInexistente() {

        assertFalse(
                gerenciamentoContratos.finalizarContrato(999L));
    }

    @Test
    @DisplayName("finalizarContrato deve alterar o status para FINALIZADO")
    void deveFinalizarContrato() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);

        boolean resultado =
                gerenciamentoContratos.finalizarContrato(
                        contrato.getId());

        assertTrue(resultado);

        assertTrue(
                gerenciamentoContratos.buscarContrato(
                        contrato.getId()).estaFinalizado());

        assertFalse(contrato.isAtivo());

        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("finalizarContrato deve persistir a devolução e a multa")
    void deveFinalizarContratoComDadosDaDevolucao() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);

        ContratoAluguel dadosDevolucao = novoContrato();

        IdsDeTeste.atribuir(
                dadosDevolucao, contrato.getId());

        dadosDevolucao.setDataDevolucaoReal("2026-01-15");
        dadosDevolucao.setValorMulta(15.0);
        dadosDevolucao.setMultaPaga(false);

        boolean resultado =
                gerenciamentoContratos.finalizarContrato(
                        dadosDevolucao);

        ContratoAluguel atualizado =
                gerenciamentoContratos.buscarContrato(
                        contrato.getId());

        assertTrue(resultado);
        assertTrue(atualizado.estaFinalizado());
        assertFalse(atualizado.isAtivo());

        assertEquals(
                "2026-01-15",
                atualizado.getDataDevolucaoReal());

        assertEquals(
                15.0,
                atualizado.getValorMulta(),
                0.0001);

        assertFalse(atualizado.isMultaPaga());

        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("finalizarContrato deve rejeitar contrato nulo")
    void deveRejeitarContratoNulo() {

        assertFalse(
                gerenciamentoContratos.finalizarContrato(
                        (ContratoAluguel) null));
    }

    @Test
    @DisplayName("finalizarContrato deve rejeitar contrato sem ID")
    void deveRejeitarContratoSemId() {

        assertFalse(
                gerenciamentoContratos.finalizarContrato(
                        novoContrato()));
    }

    @Test
    @DisplayName("finalizarContrato deve rejeitar contrato não cadastrado")
    void deveRejeitarContratoNaoCadastrado() {

        ContratoAluguel contrato = novoContrato();

        IdsDeTeste.atribuir(contrato, 999L);

        assertFalse(
                gerenciamentoContratos.finalizarContrato(contrato));
    }

    @Test
    @DisplayName("finalizarContrato deve rejeitar contrato já finalizado")
    void deveRejeitarContratoJaFinalizado() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);

        gerenciamentoContratos.finalizarContrato(
                contrato.getId());

        assertFalse(
                gerenciamentoContratos.finalizarContrato(contrato));
    }

    @Test
    @DisplayName("cancelarContrato deve retornar false quando não existir")
    void deveRetornarFalseAoCancelarContratoInexistente() {

        assertFalse(
                gerenciamentoContratos.cancelarContrato(999L));
    }

    @Test
    @DisplayName("cancelarContrato deve alterar o status para CANCELADO")
    void deveCancelarContrato() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);

        boolean resultado =
                gerenciamentoContratos.cancelarContrato(
                        contrato.getId());

        assertTrue(resultado);

        assertTrue(
                gerenciamentoContratos.buscarContrato(
                        contrato.getId()).estaCancelado());

        assertFalse(contrato.isAtivo());

        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("quitarMultaContrato deve retornar false quando não existir")
    void deveRetornarFalseAoQuitarMultaDeContratoInexistente() {

        assertFalse(
                gerenciamentoContratos.quitarMultaContrato(999L));
    }

    @Test
    @DisplayName("quitarMultaContrato deve rejeitar contrato sem multa")
    void deveRetornarFalseQuandoContratoNaoTemMulta() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);

        assertFalse(
                gerenciamentoContratos.quitarMultaContrato(
                        contrato.getId()));
    }

    @Test
    @DisplayName("quitarMultaContrato deve rejeitar multa já paga")
    void deveRetornarFalseQuandoMultaDoContratoJaPaga() {

        ContratoAluguel contrato = novoContrato();

        contrato.setValorMulta(50.0);
        contrato.setMultaPaga(true);

        gerenciamentoContratos.cadastrarContrato(contrato);

        assertFalse(
                gerenciamentoContratos.quitarMultaContrato(
                        contrato.getId()));
    }

    @Test
    @DisplayName("quitarMultaContrato deve quitar multa pendente")
    void deveQuitarMultaPendenteDoContrato() {

        ContratoAluguel contrato = novoContrato();

        contrato.setValorMulta(50.0);
        contrato.setMultaPaga(false);

        gerenciamentoContratos.cadastrarContrato(contrato);

        boolean resultado =
                gerenciamentoContratos.quitarMultaContrato(
                        contrato.getId());

        assertTrue(resultado);

        assertTrue(
                gerenciamentoContratos.buscarContrato(
                        contrato.getId()).isMultaPaga());

        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("clientePossuiMultaPendente deve identificar multa pendente")
    void deveRetornarTrueQuandoHaMultaPendente() {

        ContratoAluguel contrato = novoContrato();

        contrato.setValorMulta(30.0);
        contrato.setMultaPaga(false);

        gerenciamentoContratos.cadastrarContrato(contrato);

        assertTrue(
                gerenciamentoContratos.clientePossuiMultaPendente(
                        cliente.getId()));
    }

    @Test
    @DisplayName("clientePossuiMultaPendente deve retornar false sem multa")
    void deveRetornarFalseQuandoNaoHaMulta() {

        gerenciamentoContratos.cadastrarContrato(novoContrato());

        assertFalse(
                gerenciamentoContratos.clientePossuiMultaPendente(
                        cliente.getId()));
    }

    @Test
    @DisplayName("clientePossuiMultaPendente deve ignorar multa paga")
    void deveRetornarFalseQuandoMultaDoClienteJaPaga() {

        ContratoAluguel contrato = novoContrato();

        contrato.setValorMulta(30.0);
        contrato.setMultaPaga(true);

        gerenciamentoContratos.cadastrarContrato(contrato);

        assertFalse(
                gerenciamentoContratos.clientePossuiMultaPendente(
                        cliente.getId()));
    }

    @Test
    @DisplayName("clientePossuiHistorico deve identificar contratos")
    void deveRetornarTrueQuandoHaContrato() {

        gerenciamentoContratos.cadastrarContrato(novoContrato());

        assertTrue(
                gerenciamentoContratos.clientePossuiHistorico(
                        cliente.getId()));
    }

    @Test
    @DisplayName("clientePossuiHistorico deve retornar false sem contratos")
    void deveRetornarFalseQuandoNaoHaContrato() {

        assertFalse(
                gerenciamentoContratos.clientePossuiHistorico(
                        cliente.getId()));
    }

    @ParameterizedTest(
            name = "{0} dia(s) de atraso, taxa R$ {1} -> multa R$ {2}")
    @DisplayName("calcularMulta deve aplicar multa fixa e percentual")
    @CsvSource({
            "1, 20.0, 11.0",
            "5, 50.0, 22.5",
            "10, 100.0, 60.0",
            "2, 0.0, 10.0"
    })
    void deveCalcularMultaComAtraso(
            long diasAtraso,
            double taxaDiaria,
            double multaEsperada) {

        double multa =
                gerenciamentoContratos.calcularMulta(
                        diasAtraso, taxaDiaria);

        assertEquals(multaEsperada, multa, 0.0001);
    }

    @Test
    @DisplayName("calcularMulta não deve gerar multa sem atraso")
    void naoDeveGerarMultaSemAtraso() {

        assertEquals(
                0.0,
                gerenciamentoContratos.calcularMulta(0, 20.0),
                0.0001);
    }

    @Test
    @DisplayName("calcularMulta não deve gerar multa com dias negativos")
    void naoDeveGerarMultaComDiasNegativos() {

        assertEquals(
                0.0,
                gerenciamentoContratos.calcularMulta(-3, 20.0),
                0.0001);
    }
    

        @Test
        @DisplayName("não deve finalizar contrato já finalizado pelo ID")
        void naoDeveFinalizarContratoJaFinalizadoPorId() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);
        gerenciamentoContratos.finalizarContrato(contrato.getId());

        assertFalse(
                gerenciamentoContratos.finalizarContrato(
                        contrato.getId()));

        assertTrue(contrato.estaFinalizado());
        assertEquals(1, repositorio.getChamadasSalvar());
        }

        @Test
        @DisplayName("não deve finalizar contrato cancelado")
        void naoDeveFinalizarContratoCancelado() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);
        gerenciamentoContratos.cancelarContrato(contrato.getId());

        assertFalse(
                gerenciamentoContratos.finalizarContrato(
                        contrato.getId()));

        assertTrue(contrato.estaCancelado());
        assertEquals(1, repositorio.getChamadasSalvar());
        }

        @Test
        @DisplayName("não deve cancelar contrato finalizado")
        void naoDeveCancelarContratoFinalizado() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);
        gerenciamentoContratos.finalizarContrato(contrato.getId());

        assertFalse(
                gerenciamentoContratos.cancelarContrato(
                        contrato.getId()));

        assertTrue(contrato.estaFinalizado());
        assertEquals(1, repositorio.getChamadasSalvar());
        }

        @Test
        @DisplayName("não deve cancelar contrato já cancelado")
        void naoDeveCancelarContratoJaCancelado() {

        ContratoAluguel contrato = novoContrato();

        gerenciamentoContratos.cadastrarContrato(contrato);
        gerenciamentoContratos.cancelarContrato(contrato.getId());

        assertFalse(
                gerenciamentoContratos.cancelarContrato(
                        contrato.getId()));

        assertTrue(contrato.estaCancelado());
        assertEquals(1, repositorio.getChamadasSalvar());
        }

        @Test
        @DisplayName("não deve cadastrar contrato para item desativado")
        void naoDeveCadastrarContratoComItemDesativado() {

        item.desativar();

        assertFalse(
                gerenciamentoContratos.cadastrarContrato(
                        novoContrato()));

        assertTrue(
                gerenciamentoContratos.listarContratos().isEmpty());
        }

        @Test
        @DisplayName("não deve cadastrar contrato para item em manutenção")
        void naoDeveCadastrarContratoComItemEmManutencao() {

        item.enviarParaManutencao();

        assertFalse(
                gerenciamentoContratos.cadastrarContrato(
                        novoContrato()));

        assertTrue(
                gerenciamentoContratos.listarContratos().isEmpty());
        }
}