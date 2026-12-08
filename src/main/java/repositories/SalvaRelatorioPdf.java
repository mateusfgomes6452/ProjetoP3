package repositories;
 
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import entidades.ContratoAluguel;
import entidades.Item;
import repositories.pdf.DocumentoRelatorio;
import repositories.pdf.OpenPdfAdapter;
 
/**
 * Gera os relatórios em PDF (pasta "relatorios", relativa ao diretório de execução).
 * Usa as mesmas listas que as telas e o CSV já recebem, sem reler arquivos.
 * Em caso de falha lança exceção de runtime, para a tela poder avisar o usuário.
 */
public class SalvaRelatorioPdf {
	
	private static final String RETIRADA = "Retirada";
    private static final String PASTA = "relatorios";
    private static final ZoneId FUSO = ZoneId.of("America/Recife");
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_HORA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    private final Supplier<DocumentoRelatorio> novoDocumento;
 
    // ------------------------------------------------------------------
    // Os quatro relatórios
    // ------------------------------------------------------------------
 
    public void salvarItensDisponiveis(List<Item> itens) {
        List<Item> ordenados = new ArrayList<>(itens);
        ordenados.sort(Comparator.comparing(this::nomeCategoria, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Item::getNome, String.CASE_INSENSITIVE_ORDER));
 
        List<String[]> linhas = new ArrayList<>();
        double somaTaxas = 0;
        for (Item item : ordenados) {
            somaTaxas += item.getTaxaDiaria();
            linhas.add(new String[] {
                nomeCategoria(item),
                "#" + item.getId(),
                item.getNome(),
                moeda(item.getTaxaDiaria()) + "/dia" });
        }
        double media = ordenados.isEmpty() ? 0 : somaTaxas / ordenados.size();
 
        List<String[]> resumo = new ArrayList<>();
        resumo.add(new String[] { "Itens disponíveis", String.valueOf(ordenados.size()) });
        resumo.add(new String[] { "Taxa média por dia", moeda(media) });
 
        gerar(new InfosIniciais("itens_disponiveis.pdf", "Relatório de itens disponíveis", null),
                new String[] { "Categoria", "Nº", "Item", "Taxa por dia" },
                new float[] { 30, 10, 38, 22 },
                new boolean[] { false, false, false, true },
                linhas, resumo);
    }
 
    public void salvarHistoricoCliente(List<ContratoAluguel> contratos) {
        String cliente = contratos.isEmpty() ? "-" : contratos.get(0).getCliente().getNome();
 
        List<String[]> linhas = new ArrayList<>();
        double totalAlugueis = 0;
        double totalMultas = 0;
        for (ContratoAluguel contrato : contratos) {
            totalAlugueis += contrato.getValorTotal();
            totalMultas += contrato.getValorMulta();
            linhas.add(new String[] {
                "#" + contrato.getId(),
                contrato.getItem().getNome(),
                data(contrato.getDataRetirada()),
                data(contrato.getDataDevolucaoPrevista()),
                contrato.getStatus(),
                moeda(contrato.getValorTotal()),
                moeda(contrato.getValorMulta()) });
        }
 
        List<String[]> resumo = new ArrayList<>();
        resumo.add(new String[] { "Contratos", String.valueOf(contratos.size()) });
        resumo.add(new String[] { "Total em aluguéis", moeda(totalAlugueis) });
        resumo.add(new String[] { "Total em multas", moeda(totalMultas) });
 
        gerar(new InfosIniciais("historico_cliente.pdf", "Histórico de aluguéis do cliente", "Cliente: " + cliente),
                new String[] { "Nº", "Item", RETIRADA, "Devolução prevista", "Status", "Valor", "Multa" },
                new float[] { 8, 26, 13, 15, 13, 13, 12 },
                new boolean[] { false, false, false, false, false, true, true },
                linhas, resumo);
    }
 
    public void salvarItensAlugados(List<ContratoAluguel> contratos) {
        LocalDate hoje = LocalDate.now(FUSO);
 
        List<String[]> linhas = new ArrayList<>();
        int atrasados = 0;
        for (ContratoAluguel contrato : contratos) {
            String situacao = "EM DIA";
            String atraso = "-";
            try {
                LocalDate prevista = LocalDate.parse(contrato.getDataDevolucaoPrevista());
                if (hoje.isAfter(prevista)) {
                    situacao = "ATRASADO";
                    long dias = ChronoUnit.DAYS.between(prevista, hoje);
                    atraso = dias == 1 ? "1 dia" : dias + " dias";
                    atrasados++;
                }
            } catch (DateTimeParseException e) {
                situacao = "-";
            }
            linhas.add(new String[] {
                "#" + contrato.getId(),
                contrato.getCliente().getNome(),
                contrato.getItem().getNome(),
                data(contrato.getDataRetirada()),
                data(contrato.getDataDevolucaoPrevista()),
                situacao,
                atraso });
        }
 
        List<String[]> resumo = new ArrayList<>();
        resumo.add(new String[] { "Itens alugados", String.valueOf(contratos.size()) });
        resumo.add(new String[] { "Em dia", String.valueOf(contratos.size() - atrasados) });
        resumo.add(new String[] { "Devoluções atrasadas", String.valueOf(atrasados) });
 
        gerar(new InfosIniciais("itens_alugados.pdf", "Relatório de itens alugados", null),
                new String[] { "Nº", "Cliente", "Item", RETIRADA, "Devolução prevista", "Situação", "Atraso" },
                new float[] { 7, 20, 22, 13, 15, 13, 10 },
                new boolean[] { false, false, false, false, false, false, false },
                linhas, resumo);
    }
 
    public void salvarFaturamento(List<ContratoAluguel> contratos, String dataInicial, String dataFinal) {
        List<String[]> linhas = new ArrayList<>();
        double totalAlugueis = 0;
        double totalMultas = 0;
        for (ContratoAluguel contrato : contratos) {
            totalAlugueis += contrato.getValorTotal();
            totalMultas += contrato.getValorMulta();
            linhas.add(new String[] {
                "#" + contrato.getId(),
                contrato.getCliente().getNome(),
                contrato.getItem().getNome(),
                data(contrato.getDataRetirada()),
                moeda(contrato.getValorTotal()),
                moeda(contrato.getValorMulta()),
                moeda(contrato.getValorTotal() + contrato.getValorMulta()) });
        }
 
        List<String[]> resumo = new ArrayList<>();
        resumo.add(new String[] { "Contratos no período", String.valueOf(contratos.size()) });
        resumo.add(new String[] { "Total de aluguéis", moeda(totalAlugueis) });
        resumo.add(new String[] { "Total de multas", moeda(totalMultas) });
        resumo.add(new String[] { "Total geral", moeda(totalAlugueis + totalMultas) });
 
        gerar(new InfosIniciais("faturamento.pdf", "Relatório de faturamento",
                "Período: " + data(dataInicial) + " a " + data(dataFinal)),
                new String[] { "Nº", "Cliente", "Item", RETIRADA, "Aluguel", "Multa", "Total" },
                new float[] { 7, 20, 22, 13, 14, 12, 14 },
                new boolean[] { false, false, false, false, true, true, true },
                linhas, resumo);
    }
 
    // ------------------------------------------------------------------
    // Montagem do documento (igual para todos os relatórios)
    // ------------------------------------------------------------------
    
    private record InfosIniciais(String nomeArquivo, String titulo, String subtitulo) {}
    
    private void gerar(InfosIniciais infos,  String[] cabecalhos, float[] larguras, boolean[] alinhadoDireita, List<String[]> linhas, List<String[]> resumo) {
 
    	File pasta = new File(PASTA);
    	if (!pasta.exists() && !pasta.mkdirs()) {
    	    throw new UncheckedIOException(new IOException("Não foi possível criar a pasta " + PASTA));
    	}

    	DocumentoRelatorio documento = novoDocumento.get();
    	documento.titulo(infos.titulo);
    	if (infos.subtitulo != null) {
    	    documento.subtitulo(infos.subtitulo);
    	}
    	documento.observacao("Gerado em " + LocalDateTime.now(FUSO).format(DATA_HORA_BR));
    	documento.tabela(cabecalhos, larguras, alinhadoDireita, linhas);
    	documento.resumo(resumo);
    	documento.salvar(new File(pasta, infos.nomeArquivo));
    }
    // ------------------------------------------------------------------
    // Formatação (padrão brasileiro; não depende das classes de apresentação)
    // ------------------------------------------------------------------
 
    private String nomeCategoria(Item item) {
        return item.getCategoria() == null ? "Sem categoria" : item.getCategoria().getNome();
    }
 
    private String moeda(double valor) {
        return "R$ " + String.format(PT_BR, "%,.2f", valor);
    }
 
    /** "2026-06-02" -> "02/06/2026". Vazio ou inválido vira "-" (ou o próprio texto, se não for data). */
    private String data(String dataIso) {
        if (dataIso == null || dataIso.isBlank()) {
            return "-";
        }
        try {
            return LocalDate.parse(dataIso).format(DATA_BR);
        } catch (DateTimeParseException e) {
            return dataIso;
        }
    }
    public SalvaRelatorioPdf() {
    	this(OpenPdfAdapter::new);
    }
    public SalvaRelatorioPdf(Supplier<DocumentoRelatorio> novoDocumento) {
        this.novoDocumento = novoDocumento;
    }
}