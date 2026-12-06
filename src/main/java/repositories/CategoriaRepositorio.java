package repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import entidades.Categoria;

public class CategoriaRepositorio implements ICategoriaRepositorio {

    private static final String ARQUIVO = "dados/categorias.csv";

    private final List<Categoria> categorias;
    private final ManipulaArquivo manipulaArquivo = new ManipulaArquivo(ARQUIVO);

    public CategoriaRepositorio() {
        categorias = carregar();
    }

    public List<Categoria> carregar() {
        List<Categoria> lista = new ArrayList<>();

        for (String[] campos : manipulaArquivo.carregar()) {
            if (campos.length >= 4) {
                String nome = campos[1].trim();
                String descricao = campos[2].trim();
                boolean ativa = Boolean.parseBoolean(campos[3].trim());

                Categoria categoria = new Categoria(new Categoria.Infos(nome, descricao));

                categoria.setAtiva(ativa);

                lista.add(categoria);
            }
        }
        return lista;
    }

    public void salvar() {
        List<String[]> linhas = new ArrayList<>();

        linhas.add(new String[]{"id", "nome", "descricao", "ativa"});

        for (Categoria categoria : categorias) {
            linhas.add(new String[]{String.valueOf(categoria.getId()),categoria.getNome(),categoria.getDescricao(),String.valueOf(categoria.isAtiva())});
        }
        manipulaArquivo.salvar(linhas);
    }

    @Override
    public void adicionar(Categoria categoria) {
        categorias.add(categoria);
        salvar();
    }

    @Override
    public List<Categoria> listarTodos() {
        return categorias;
    }

    @Override
    public Categoria buscarPorId(Long id) {
        for (Categoria categoria : categorias) {
            if (Objects.equals(categoria.getId(), id)) {
                return categoria;
            }
        }
        return null;
    }

    @Override
    public Categoria buscarPorNome(String nome) {
        for (Categoria categoria : categorias) {
            if (categoria.getNome().equalsIgnoreCase(nome)) {
                return categoria;
            }
        }
        return null;
    }

    @Override
    public void atualizar(Categoria categoria) {
        for (int i = 0; i < categorias.size(); i++) {
            if (Objects.equals(categorias.get(i).getId(), categoria.getId())) {
                categorias.set(i, categoria);
                salvar();
                return;
            }
        }
    }
}
