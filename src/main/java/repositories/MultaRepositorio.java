package repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import entidades.Multa;


public class MultaRepositorio implements IMultaRepositorio {

    private static final String ARQUIVO = "dados/multas.csv";

    private final List<Multa> multas;
    private final ManipulaArquivo manipulaArquivo = new ManipulaArquivo(ARQUIVO);

    public MultaRepositorio() {
        multas = carregar();
    }
    
    public List<Multa> carregar() {
        List<Multa> lista = new ArrayList<>();

        for (String[] campos : manipulaArquivo.carregar()) {

            if (campos.length >= 7) {
                Long idContrato = Long.parseLong(campos[1].trim());
                String tipo = campos[2].trim();
                String descricao = campos[3].trim();
                double valor = Double.parseDouble(campos[4].trim());
                boolean paga = Boolean.parseBoolean(campos[5].trim());
                String dataCriacao = campos[6].trim();

                Multa multa = Multa.builder()
                        .idContrato(idContrato)
                        .tipo(tipo)
                        .descricao(descricao)
                        .valor(valor)
                        .dataCriacao(dataCriacao)
                        .build();

                multa.setPaga(paga);

                lista.add(multa);
            }
        }
        return lista;
    }

    public void salvar() {
        List<String[]> linhas = new ArrayList<>();

        linhas.add(new String[]{"id","idContrato","tipo","descricao","valor","paga","dataCriacao"});

        for (Multa multa : multas) {

            linhas.add(new String[]{String.valueOf(multa.getId()),String.valueOf(multa.getIdContrato()),multa.getTipo(),multa.getDescricao().replace(",", ";"),String.valueOf(multa.getValor()),String.valueOf(multa.isPaga()),multa.getDataCriacao()});

        }

        manipulaArquivo.salvar(linhas);
    }

    @Override
    public void adicionar(Multa multa) {
        multas.add(multa);

        salvar();
    }

    @Override
    public List<Multa> listarTodos() {
        return multas;
    }

    @Override
    public Multa buscarPorId(Long id) {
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

	@Override
	public void atualizar(Multa multa) {
		//implementar?
		
	}

}
