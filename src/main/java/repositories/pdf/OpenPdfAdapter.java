package repositories.pdf;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

//Implementa a interface e traduz cada camada para o OpenPDF

public class OpenPdfAdapter implements DocumentoRelatorio {

	private static final Color AZUL = new Color(0x07, 0x3C, 0x80);
	private static final Color FUNDO_LINHA = new Color(0xF2, 0xF5, 0xFB);
	private static final Color BORDA = new Color(0xD5, 0xE0, 0xEF);
	private static final Color CINZA = new Color(0x78, 0x89, 0xA3);

	private static final Font FONTE_TITULO = FontFactory.getFont(FontFactory.HELVETICA, 18, Font.BOLD, AZUL);
	private static final Font FONTE_SUBTITULO = FontFactory.getFont(FontFactory.HELVETICA, 11, Font.NORMAL,
			Color.DARK_GRAY);
	private static final Font FONTE_OBSERVACAO = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, CINZA);
	private static final Font FONTE_CABECALHO = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.BOLD, Color.WHITE);
	private static final Font FONTE_CELULA = FontFactory.getFont(FontFactory.HELVETICA, 9, Font.NORMAL, Color.BLACK);
	private static final Font FONTE_RESUMO = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL, Color.BLACK);
	private static final Font FONTE_RESUMO_NEGRITO = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.BOLD, AZUL);

	private final List<Element> elementos = new ArrayList<>();

	@Override
	public void titulo(String texto) {
		paragrafo(texto, FONTE_TITULO, 4);
	}

	@Override
	public void subtitulo(String texto) {
		paragrafo(texto, FONTE_SUBTITULO, 2);
	}

	@Override
	public void observacao(String texto) {
		paragrafo(texto, FONTE_OBSERVACAO, 14);
	}

	@Override
	public void tabela(String[] cabecalhos, float[] larguras, boolean[] alinhadoDireita, List<String[]> linhas) {
		PdfPTable tabela = new PdfPTable(cabecalhos.length);
		tabela.setWidthPercentage(100);
		tabela.setSpacingAfter(16);
		tabela.setHeaderRows(1);
		try {
			tabela.setWidths(larguras);
		} catch (DocumentException e) {
			throw new IllegalStateException("Larguras de coluna inválidas", e);
		}

		for (int i = 0; i < cabecalhos.length; i++) {
			tabela.addCell(celula(cabecalhos[i], FONTE_CABECALHO, alinhamento(alinhadoDireita[i]), AZUL));
		}

		for (int linha = 0; linha < linhas.size(); linha++) {
			Color fundo = linha % 2 == 1 ? FUNDO_LINHA : null;
			String[] valores = linhas.get(linha);
			for (int coluna = 0; coluna < valores.length; coluna++) {
				tabela.addCell(celula(valores[coluna], FONTE_CELULA, alinhamento(alinhadoDireita[coluna]), fundo));
			}
		}
		elementos.add(tabela);
	}

	@Override
	public void resumo(List<String[]> pares) {
		PdfPTable tabela = new PdfPTable(2);
		tabela.setWidthPercentage(48);
		tabela.setHorizontalAlignment(Element.ALIGN_RIGHT);

		for (int i = 0; i < pares.size(); i++) {
			boolean ultima = i == pares.size() - 1;
			Font fonte = ultima ? FONTE_RESUMO_NEGRITO : FONTE_RESUMO;
			tabela.addCell(celula(pares.get(i)[0], fonte, Element.ALIGN_LEFT, null));
			tabela.addCell(celula(pares.get(i)[1], fonte, Element.ALIGN_RIGHT, null));
		}
		elementos.add(tabela);

	}

	@Override
	public void salvar(File arquivo) {
		Document documento = new Document(PageSize.A4, 36, 36, 40, 40);
		try (FileOutputStream saida = new FileOutputStream(arquivo)) {
			PdfWriter.getInstance(documento, saida);
			documento.open();
			for (Element elemento : elementos) {
				documento.add(elemento);
			}
			documento.close();
		} catch (IOException e) {
			throw new UncheckedIOException("Erro ao gravar o PDF " + arquivo.getPath(), e);
		} catch (DocumentException e) {
			throw new IllegalStateException("Erro ao montar o PDF " + arquivo.getName(), e);
		}

	}

	private void paragrafo(String texto, Font fonte, float espacoDepois) {
		Paragraph paragrafo = new Paragraph(texto, fonte);
		paragrafo.setSpacingAfter(espacoDepois);
		elementos.add(paragrafo);
	}

	private PdfPCell celula(String texto, Font fonte, int alinhamento, Color fundo) {
		PdfPCell celula = new PdfPCell(new Phrase(texto == null ? "" : texto, fonte));
		celula.setHorizontalAlignment(alinhamento);
		celula.setPadding(5);
		celula.setBorderColor(BORDA);
		if (fundo != null) {
			celula.setBackgroundColor(fundo);
		}
		return celula;
	}

	private int alinhamento(boolean direita) {
		return direita ? Element.ALIGN_RIGHT : Element.ALIGN_LEFT;
	}

}
