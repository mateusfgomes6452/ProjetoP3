package business.relatorios;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import business.cruds.GerenciamentoContratos;
import business.cruds.GerenciamentoItens;
import business.cruds.GerenciamentoUsuarios;
import entidades.Categoria;
import entidades.Cliente;
import entidades.ContratoAluguel;
import entidades.Fornecedor;
import entidades.Item;
import support.FakeContratoRepositorio;
import support.FakeItemRepositorio;
import support.FakeUsuarioRepositorio;
import support.IdsDeTeste;

@DisplayName("GeradorRelatorios - dados dos relatórios")
class GeradorRelatoriosTest {

    private FakeItemRepositorio itens;
    private FakeContratoRepositorio contratos;
    private GeradorRelatorios relatorios;
    private Categoria categoria;
    private Fornecedor fornecedor;
    private Cliente ana;
    private Cliente carlos;

    @BeforeEach
    void setUp() {
        itens = new FakeItemRepositorio();
        contratos = new FakeContratoRepositorio();
        GerenciamentoItens gerenciamentoItens = new GerenciamentoItens(itens);
        GerenciamentoContratos gerenciamentoContratos = new GerenciamentoContratos(contratos);
        FakeUsuarioRepositorio usuarios = new FakeUsuarioRepositorio();
        GerenciamentoUsuarios gerenciamentoUsuarios = new GerenciamentoUsuarios(usuarios, gerenciamentoContratos);
        relatorios = new GeradorRelatorios(gerenciamentoItens, gerenciamentoContratos, gerenciamentoUsuarios);
        categoria = new Categoria(new Categoria.Infos("Ferramentas", "Ferramentas em geral"));
        fornecedor = new Fornecedor(new Fornecedor.Infos("Fornecedor XPTO", "00.000.000/0001-00", "contato@xpto.com", "8199999999"));
        ana = new Cliente(new Cliente.Infos("Ana Souza", "ana@loja.com", "333.333.333-33", "123456"));
        carlos = new Cliente(new Cliente.Infos("Carlos Lima", "carlos@loja.com", "111.111.111-55", "123456"));
        usuarios.adicionar(ana);
        usuarios.adicionar(carlos);
    }

    private Item novoItem(Long id) {
    	Item item = Item.builder()
        .nome("Item " + id).descricao("descrição").estadoConservacao("BOM")
        .taxaDiaria(20.0).valorReposicao(500.0)
        .categoria(categoria).fornecedor(fornecedor)
        .build();
        IdsDeTeste.atribuir(item, id);
        return item;
    }

    private ContratoAluguel novoContrato(Cliente cliente, Item item, LocalDate retirada, LocalDate prevista) {
        ContratoAluguel contrato = new ContratoAluguel(cliente, item,
                new ContratoAluguel.Datas(retirada.toString(), prevista.toString()), 100.0);
        contratos.adicionar(contrato);
        return contrato;
    }

    @Test
    @DisplayName("listarItensDisponiveis ignora itens alugados")
    void itensDisponiveisIgnoraAlugados() {
        Item livre = novoItem(1L);
        Item alugado = novoItem(2L);
        alugado.alugar();
        itens.adicionar(livre);
        itens.adicionar(alugado);
        List<Item> resultado = relatorios.listarItensDisponiveis();
        assertEquals(List.of(livre), resultado);
    }

    @Test
    @DisplayName("listarHistoricoCliente devolve só os contratos do cliente")
    void historicoSoDoCliente() {
        LocalDate hoje = LocalDate.now(ZoneId.systemDefault());
        ContratoAluguel primeiro = novoContrato(ana, novoItem(1L), hoje, hoje.plusDays(2));
        novoContrato(carlos, novoItem(2L), hoje, hoje.plusDays(2));
        ContratoAluguel segundo = novoContrato(ana, novoItem(3L), hoje, hoje.plusDays(2));
        List<ContratoAluguel> historico = relatorios.listarHistoricoCliente(ana.getId());
        assertEquals(List.of(primeiro, segundo), historico);
        assertTrue(historico.stream().allMatch(c -> Objects.equals(c.getCliente().getId(), ana.getId())));
    }

    @Test
    @DisplayName("listarHistoricoCliente devolve lista vazia quando não há contratos")
    void historicoVazio() {
        assertTrue(relatorios.listarHistoricoCliente(ana.getId()).isEmpty());
    }

    @Test
    @DisplayName("listarContratosAtivos ignora finalizados e cancelados")
    void contratosAtivos() {
        LocalDate hoje = LocalDate.now(ZoneId.systemDefault());
        ContratoAluguel ativo = novoContrato(ana, novoItem(1L), hoje, hoje.plusDays(2));
        novoContrato(ana, novoItem(2L), hoje, hoje.plusDays(2)).finalizarContrato();
        novoContrato(ana, novoItem(3L), hoje, hoje.plusDays(2)).cancelarContrato();
        assertEquals(List.of(ativo), relatorios.listarContratosAtivos());
    }

    @Test
    @DisplayName("listarContratosPorPeriodo inclui as datas limite e exclui o que está fora")
    void contratosPorPeriodo() {
        LocalDate inicio = LocalDate.of(2026, 10, 1);
        LocalDate fim = LocalDate.of(2026, 10, 10);
        novoContrato(ana, novoItem(1L), inicio.minusDays(1), inicio.plusDays(3));
        ContratoAluguel primeiro = novoContrato(ana, novoItem(2L), inicio, inicio.plusDays(3));
        ContratoAluguel ultimo = novoContrato(ana, novoItem(3L), fim, fim.plusDays(3));
        novoContrato(ana, novoItem(4L), fim.plusDays(1), fim.plusDays(5));
        assertEquals(List.of(primeiro, ultimo), relatorios.listarContratosPorPeriodo(inicio, fim));
    }

    @Test
    @DisplayName("estaAtrasado só vale para contrato ativo com devolução vencida")
    void estaAtrasado() {
        LocalDate hoje = LocalDate.now(ZoneId.systemDefault());
        ContratoAluguel vencido = novoContrato(ana, novoItem(1L), hoje.minusDays(10), hoje.minusDays(1));
        ContratoAluguel emDia = novoContrato(ana, novoItem(2L), hoje, hoje.plusDays(1));
        ContratoAluguel venceHoje = novoContrato(ana, novoItem(3L), hoje, hoje);
        ContratoAluguel finalizado = novoContrato(ana, novoItem(4L), hoje.minusDays(10), hoje.minusDays(1));
        finalizado.finalizarContrato();
        assertTrue(relatorios.estaAtrasado(vencido));
        assertFalse(relatorios.estaAtrasado(emDia));
        assertFalse(relatorios.estaAtrasado(venceHoje));
        assertFalse(relatorios.estaAtrasado(finalizado));
    }
}