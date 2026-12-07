package repositories.pdf;

import java.io.File;
import java.util.List;

//Quem for montar o relatório só conhece essa interface
public interface DocumentoRelatorio{
	void titulo(String texto);
	void subtitulo(String texto);
	void observacao(String texto);
	void tabela(String[] cabecalhos, float[] larguras, boolean[] alinhadoDireita, List<String[]> linhas);
	void resumo(List<String[]> pares);
	void salvar(File arquivo);
}