package apresentacao.controllers;

import apresentacao.base.*;
import apresentacao.util.Validador;
import entidades.Categoria;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Objects;

public class CategoriasController extends BaseControllers<Categoria> {

    @FXML private TableColumn<Categoria, Long> colId;
    @FXML private TableColumn<Categoria, String> colNome;
    @FXML private TableColumn<Categoria, String> colDescricao;
    @FXML private TableColumn<Categoria, String> colStatus;

    @FXML private TextField campoNome;
    @FXML private TextField campoDescricao;
    private static final String ENTIDADE_CATEGORIA = "categoria";

    @FXML
    private void initialize() {
    	colId.setCellValueFactory(x -> new ReadOnlyObjectWrapper<>(x.getValue().getId()));
        colNome.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getNome()));
        colDescricao.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getDescricao()));
        colStatus.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().isAtiva() ? "Ativo" : "Inativo"));

        iniciarBase();
    }

    @Override protected List<Categoria> listarRegistros() { return sistema.listarCategorias(); }
    @Override protected boolean estaAtivo(Categoria c) { return c.isAtiva(); }
    @Override protected Long idDe(Categoria c) { return c.getId(); }
    @Override protected String nomeDe(Categoria c) { return c.getNome(); }
    @Override protected String descricaoDe(Categoria c) { return c.getDescricao(); }
    @Override protected boolean desativarRegistro(Categoria c) {
        return sistema.desativarCategoria(c.getId());
    }
    @Override protected String nomeEntidade() { return ENTIDADE_CATEGORIA; }

    @FXML
    private void novo() {
        iniciarNovo(ENTIDADE_CATEGORIA, this::limparFormulario);
    }

    @FXML
    private void editar() {
        iniciarEdicao(ENTIDADE_CATEGORIA, c -> {
            campoNome.setText(c.getNome());
            campoDescricao.setText(c.getDescricao());
        });
    }

    @FXML
    private void salvar() {
        executar("salvar categoria", () -> {
            exigirSessao();
            String nome = Validador.texto(campoNome.getText(), "Nome");
            String descricao = Validador.texto(campoDescricao.getText(), "Descrição", Validador.TAMANHO_MAXIMO_DESCRICAO);
            if (sistema.listarCategorias().stream()
                    .anyMatch(c -> c.getNome().equalsIgnoreCase(nome) && !Objects.equals(c.getId(), idEmEdicao))) {
                throw new IllegalArgumentException("Já existe uma categoria com este nome.");
            }

            boolean ok;
            if (idEmEdicao == null) {
                ok = sistema.cadastrarCategoria(new Categoria(new Categoria.Infos(nome, descricao)));
            } else {
                Categoria categoria = sistema.buscarCategoria(idEmEdicao);
                if (categoria == null) throw new IllegalArgumentException("Categoria não encontrada.");
                categoria.setNome(nome);
                categoria.setDescricao(descricao);
                ok = sistema.atualizarCategoria(categoria);
            }
            concluirSalvamento(ok, "Categoria salva com sucesso.");
        });
    }

    private void limparFormulario() {
        campoNome.clear();
        campoDescricao.clear();
    }

}