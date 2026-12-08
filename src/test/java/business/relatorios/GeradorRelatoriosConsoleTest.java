package business.relatorios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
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

@DisplayName("GeradorRelatorios - saída no console e exportação")
class GeradorRelatoriosConsoleTest {

    private static final Path PASTA = Path.of("relatorios");
    private final PrintStream saidaOriginal = System.out;
    private ByteArrayOutputStream saida;
    private PrintStream captura;
    private FakeItemRepositorio itens;
    private FakeContratoRepositorio contratos;
    private GeradorRelatorios relatorios;
    private Categoria categoria;
    private Fornecedor fornecedor;
    private Cliente ana;

    @BeforeEach
    void setUp() throws IOException {
        saida = new ByteArrayOutputStream();
        captura = new PrintStream(saida, true, StandardCharsets.UTF_8);
        System.setOut(captura);
        itens = new FakeItemRepositorio();
        contratos = new FakeContratoRepositorio();
        FakeUsuarioRepositorio usuarios = new FakeUsuarioRepositorio();
        GerenciamentoItens gerenciamentoItens = new GerenciamentoItens(itens);
        GerenciamentoContratos gerenciamentoContratos = new GerenciamentoContratos(contratos);
        GerenciamentoUsuarios gerenciamentoUsuarios = new GerenciamentoUsuarios(usuarios, gerenciamentoContratos);
        relatorios = new GeradorRelatorios(gerenciamentoItens, gerenciamentoContratos, gerenciamentoUsuarios);
        categoria = new Categoria(new Categoria.Infos("Ferramentas", "Ferramentas em geral"));
        fornecedor = new Fornecedor(new Fornecedor.Infos("Fornecedor XPTO", "00.000.000/0001-00", "contato@xpto.com", "8199999999"));
        ana = new Cliente(new Cliente.Infos("Ana Souza", "ana@loja.com", "333.333.333-33", "123456"));
        usuarios.adicionar(ana);
        limparRelatorios();
    }

    @AfterEach
    void restauraSaida() throws IOException {
        System.setOut(saidaOriginal);
        if (captura != null) {
            captura.close();
        }
        limparRelatorios();
    }

    private void limparRelatorios() throws IOException {
        for (String nome : List.of("faturamento.csv", "historico_cliente.csv",
                "itens_alugados.csv", "itens_disponiveis.csv")) {
            Files.deleteIfExists(PASTA.resolve(nome));
        }
    }

    private String console() {
        return saida.toString(StandardCharsets.UTF_8);
    }

    private Item novoItem(Long id, Categoria cat) {
        Item item = Item.builder()
                .nome("Item " + id).descricao("descrição").estadoConservacao("BOM")
                .taxaDiaria(20.0).valorReposicao(500.0)
                .categoria(cat).fornecedor(fornecedor)
                .build();
        IdsDeTeste.atribuir(item, id);
        itens.adicionar(item);
        return item;
    }

    private ContratoAluguel novoContrato(Long id, LocalDate retirada, LocalDate prevista) {
        ContratoAluguel contrato = new ContratoAluguel(ana, novoItem(100 + id, categoria),
                new ContratoAluguel.Datas(retirada.toString(), prevista.toString()), 100.0);
        IdsDeTeste.atribuir(contrato, id);
        contratos.adicionar(contrato);
        return contrato;
    }

    @Test
    @DisplayName("itens disponíveis: imprime a tabela e gera o CSV")
    void itensDisponiveis() {
        novoItem(1L, categoria);
        novoItem(2L, null);
        relatorios.gerarRelatorioItensDisponiveis();
        String texto = console();
        assertTrue(texto.contains("RELATÓRIO DE ITENS DISPONÍVEIS"));
        assertTrue(texto.contains("Ferramentas"));
        assertTrue(texto.contains("Sem categoria"));
        assertTrue(Files.exists(PASTA.resolve("itens_disponiveis.csv")));
    }

    @Test
    @DisplayName("histórico: avisa quando o cliente não existe")
    void historicoClienteInexistente() {
        relatorios.gerarHistoricoCliente(999L);
        assertTrue(console().contains("Cliente não encontrado"));
    }

    @Test
    @DisplayName("histórico: avisa quando o cliente não tem contratos")
    void historicoSemContratos() {
        relatorios.gerarHistoricoCliente(ana.getId());
        assertTrue(console().contains("O cliente não possui contratos"));
    }

    @Test
    @DisplayName("histórico: imprime os contratos e gera o CSV")
    void historicoComContratos() {
        LocalDate hoje = LocalDate.now(ZoneId.systemDefault());
        novoContrato(1L, hoje, hoje.plusDays(2));
        relatorios.gerarHistoricoCliente(ana.getId());
        String texto = console();
        assertTrue(texto.contains("HISTÓRICO DE ALUGUÉIS"));
        assertTrue(texto.contains("Cliente: Ana Souza"));
        assertTrue(Files.exists(PASTA.resolve("historico_cliente.csv")));
    }

    @Test
    @DisplayName("itens alugados: avisa quando não há contratos ativos")
    void itensAlugadosSemContratos() {
        relatorios.gerarRelatorioItensAlugados();
        assertTrue(console().contains("Não existem contratos ativos."));
    }

    @Test
    @DisplayName("itens alugados: mostra ATRASADO e EM DIA e gera o CSV")
    void itensAlugadosComContratos() {
        LocalDate hoje = LocalDate.now(ZoneId.systemDefault());
        novoContrato(1L, hoje.minusDays(10), hoje.minusDays(3));
        novoContrato(2L, hoje, hoje.plusDays(10));
        relatorios.gerarRelatorioItensAlugados();
        String texto = console();
        assertTrue(texto.contains("ITENS ALUGADOS ATUALMENTE"));
        assertTrue(texto.contains("ATRASADO"));
        assertTrue(texto.contains("EM DIA"));
        assertTrue(Files.exists(PASTA.resolve("itens_alugados.csv")));
    }

    @Test
    @DisplayName("faturamento: rejeita datas em formato inválido")
    void faturamentoDataInvalida() {
        relatorios.gerarRelatorioFaturamento("01/10/2026", "31/10/2026");
        assertTrue(console().contains("Formato de data inválido."));
    }

    @Test
    @DisplayName("faturamento: avisa quando não há contratos no período")
    void faturamentoSemContratos() {
        relatorios.gerarRelatorioFaturamento("2026-01-01", "2026-01-31");
        assertTrue(console().contains("Nenhum contrato encontrado no período."));
    }

    @Test
    @DisplayName("faturamento: imprime totais e gera o CSV")
    void faturamentoComContratos() {
        LocalDate dia = LocalDate.of(2026, 10, 5);
        ContratoAluguel contrato = novoContrato(1L, dia, dia.plusDays(2));
        contrato.setValorMulta(10.0);
        relatorios.gerarRelatorioFaturamento("2026-10-01", "2026-10-31");
        String texto = console();
        assertTrue(texto.contains("RELATÓRIO DE FATURAMENTO"));
        assertTrue(texto.contains("Quantidade de contratos: 1"));
        assertTrue(Files.exists(PASTA.resolve("faturamento.csv")));
    }

    @Test
    @DisplayName("exportar* grava os arquivos sem passar pelo console")
    void exportacoesDiretas() {
        LocalDate hoje = LocalDate.now(ZoneId.systemDefault());
        ContratoAluguel contrato = novoContrato(1L, hoje, hoje.plusDays(2));
        Item item = novoItem(50L, categoria);
        relatorios.exportarItensDisponiveis(new ArrayList<>(List.of(item)));
        relatorios.exportarHistoricoCliente(List.of(contrato));
        relatorios.exportarItensAlugados(List.of(contrato));
        relatorios.exportarFaturamento(List.of(contrato), hoje.toString(), hoje.toString());
        assertEquals("", console());
        assertTrue(Files.exists(PASTA.resolve("itens_disponiveis.csv")));
        assertTrue(Files.exists(PASTA.resolve("historico_cliente.csv")));
        assertTrue(Files.exists(PASTA.resolve("itens_alugados.csv")));
        assertTrue(Files.exists(PASTA.resolve("faturamento.csv")));
    }
}