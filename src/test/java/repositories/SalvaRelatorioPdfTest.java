package repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entidades.Categoria;
import entidades.Fornecedor;
import entidades.Item;
import repositories.pdf.DocumentoRelatorio;

@DisplayName("SalvaRelatorioPdf - padrão Adapter")
class SalvaRelatorioPdfTest {

    private List<Item> itens;

    @BeforeEach
    void setUp() {
        Categoria ferramentas = new Categoria(new Categoria.Infos("Ferramentas", "Ferramentas em geral"));
        Fornecedor fornecedor = new Fornecedor(new Fornecedor.Infos(
                "Fornecedor XPTO", "00.000.000/0001-00", "contato@xpto.com", "8199999999"));
        itens = List.of(
        		Item.builder()
                .nome("Furadeira").descricao("Furadeira 500w").estadoConservacao("Bom")
                .taxaDiaria(20.0).valorReposicao(500.0)
                .categoria(ferramentas).fornecedor(fornecedor)
                .build(),
        		Item.builder()
                .nome("Escada").descricao("Escada 6 degraus").estadoConservacao("Bom")
                .taxaDiaria(10).valorReposicao(200)
                .categoria(ferramentas).fornecedor(fornecedor)
                .build());
    }

    /** Documento "falso": implementa a interface, mas não gera PDF, só anota o que recebeu. */
    private static final class DocumentoFalso implements DocumentoRelatorio {
        final List<String> chamadas = new ArrayList<>();
        List<String[]> linhasDaTabela;
        List<String[]> resumo;

        @Override public void titulo(String texto) { chamadas.add("titulo:" + texto); }
        @Override public void subtitulo(String texto) { chamadas.add("subtitulo:" + texto); }
        @Override public void observacao(String texto) { chamadas.add("observacao"); }
        @Override public void tabela(String[] cabecalhos, float[] larguras, boolean[] alinhadoDireita,
                List<String[]> linhas) {
            chamadas.add("tabela");
            linhasDaTabela = linhas;
        }
        @Override public void resumo(List<String[]> pares) { chamadas.add("resumo"); resumo = pares; }
        @Override public void salvar(File arquivo) { chamadas.add("salvar:" + arquivo.getName()); }
    }

    @Test
    @DisplayName("monta o relatório só pela interface, sem depender do OpenPDF")
    void montaPelaInterface() {
        DocumentoFalso falso = new DocumentoFalso();

        // usa o construtor que recebe o documento: aqui entra o falso no lugar do OpenPdfAdapter
        new SalvaRelatorioPdf(() -> falso).salvarItensDisponiveis(itens);

        assertEquals(List.of("titulo:Relatório de itens disponíveis", "observacao", "tabela", "resumo",
                "salvar:itens_disponiveis.pdf"), falso.chamadas);
        assertEquals("Escada", falso.linhasDaTabela.get(0)[2]);   // ordenado por nome
        assertEquals("2", falso.resumo.get(0)[1]);                // quantidade de itens
        assertEquals("R$ 15,00", falso.resumo.get(1)[1]);         // taxa média: (20 + 10) / 2
    }

    @Test
    @DisplayName("com o adaptador real, gera um PDF que abre e contém os dados")
    void geraPdfDeVerdade() throws IOException {
        new SalvaRelatorioPdf().salvarItensDisponiveis(itens);

        File arquivo = new File("relatorios", "itens_disponiveis.pdf");
        assertTrue(arquivo.exists());
        try (PDDocument pdf = Loader.loadPDF(arquivo)) {
            String texto = new PDFTextStripper().getText(pdf);
            assertTrue(texto.contains("Furadeira"));
            assertTrue(texto.contains("Taxa média por dia"));
        }
    }
}