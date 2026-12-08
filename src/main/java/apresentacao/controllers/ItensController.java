package apresentacao.controllers;

import apresentacao.base.*;
import apresentacao.util.Validador;
import entidades.Categoria;
import entidades.Fornecedor;
import entidades.Item;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

public class ItensController extends BaseControllers<Item> {

    @FXML private TableColumn<Item, Number> colId;
    @FXML private TableColumn<Item, String> colNome;
    @FXML private TableColumn<Item, String> colDescricao;
    @FXML private TableColumn<Item, String> colTaxa;
    @FXML private TableColumn<Item, String> colEstado;
    @FXML private TableColumn<Item, String> colValorRep;
    @FXML private TableColumn<Item, String> colStatus;

    @FXML private TextField campoNome;
    @FXML private TextField campoTaxa;
    @FXML private TextField campoDescricao;
    @FXML private TextField campoReposicao;
    @FXML private ComboBox<String> comboEstado;
    @FXML private ComboBox<Categoria> comboCategoria;
    @FXML private ComboBox<Fornecedor> comboFornecedor;

    @FXML
    private void initialize() {
       	colId.setCellValueFactory(x -> new ReadOnlyObjectWrapper<>(x.getValue().getId()));
        colNome.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getNome()));
        colDescricao.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getDescricao()));
        colTaxa.setCellValueFactory(x -> new ReadOnlyStringWrapper(String.format("R$ %.2f", x.getValue().getTaxaDiaria())));
        colEstado.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getEstadoConservacao()));
        colValorRep.setCellValueFactory(x -> new ReadOnlyStringWrapper(String.format("R$ %.2f", x.getValue().getValorReposicao())));
        colStatus.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().isAtivo() ? "Ativo" : "Inativo"));

        comboEstado.setItems(FXCollections.observableArrayList("Novo", "Bom", "Regular", "Ruim"));
        comboCategoria.setConverter(new StringConverter<>() {
            @Override public String toString(Categoria c) { return c == null ? "" : c.getNome(); }
            @Override public Categoria fromString(String s) { return null; }
        });
        comboFornecedor.setConverter(new StringConverter<>() {
            @Override public String toString(Fornecedor f) { return f == null ? "" : f.getRazaoSocial(); }
            @Override public Fornecedor fromString(String s) { return null; }
        });
        iniciarBase();
    }

    @Override protected List<Item> listarRegistros() { return sistema.listarItens(); }
    @Override protected boolean estaAtivo(Item i) { return i.isAtivo(); }
    @Override protected Long idDe(Item i) { return i.getId(); }
    @Override protected String nomeDe(Item i) { return i.getNome(); }
    @Override protected String descricaoDe(Item i) { return i.getDescricao(); }
    @Override protected boolean desativarRegistro(Item i) { return sistema.excluirItem(i.getId()); }
    @Override protected String nomeEntidade() { return "item"; }

    @FXML
    private void novo() {
        executar("abrir cadastro de item", () -> {
            exigirSessao();
            idEmEdicao = null;
            tituloFormulario.setText("Cadastrar item");
            limparFormulario();
            carregarCombos();
            btnSalvar.setText("Cadastrar item");
            exibirFormulario(true);
        });
    }

    @FXML
    private void editar() {
        executar("editar item", () -> {
            exigirSessao();
            Item f = selecionado();
            idEmEdicao = f.getId();
            tituloFormulario.setText("Editar item #" + f.getId());
            carregarCombos();
            campoNome.setText(f.getNome());
            campoDescricao.setText(f.getDescricao());
            campoTaxa.setText(paraCampo(f.getTaxaDiaria()));
            campoReposicao.setText(paraCampo(f.getValorReposicao()));
            comboEstado.setValue(f.getEstadoConservacao());
            comboCategoria.setValue(f.getCategoria());
            comboFornecedor.setValue(f.getFornecedor());
            btnSalvar.setText("Salvar alterações");
            exibirFormulario(true);
        });
    }

    @FXML
    private void salvar() {
        executar("salvar item", () -> {
            exigirSessao();
            String nome = Validador.texto(campoNome.getText(), "Nome");
            String descricao = Validador.texto(campoDescricao.getText(), "Descrição", Validador.TAMANHO_MAXIMO_DESCRICAO);
            double taxa = Validador.valorMonetario(campoTaxa.getText(), "Taxa diária");
            double reposicao = Validador.valorMonetario(campoReposicao.getText(), "Valor de reposição");
            String estado = Validador.selecao(comboEstado.getValue(), "Estado de conservação");
            Categoria categoria = Validador.selecao(comboCategoria.getValue(), "Categoria");
            Fornecedor fornecedor = Validador.selecao(comboFornecedor.getValue(), "Fornecedor");

            Item item = (idEmEdicao == null)
                    ? Item.builder()
                    		.nome(nome)
                    		.descricao(descricao)
                            .estadoConservacao(estado)
                            .taxaDiaria(taxa)
                            .valorReposicao(reposicao)
                            .categoria(categoria)
                            .fornecedor(fornecedor)
                            .build()
                    : sistema.buscarItem(idEmEdicao);
            if (item == null) throw new IllegalArgumentException("Item não encontrado.");

            if (idEmEdicao != null) {
                item.setNome(nome);
                item.setDescricao(descricao);
                item.setTaxaDiaria(taxa);
                item.setEstadoConservacao(estado);
                item.setValorReposicao(reposicao);
                item.setCategoria(categoria);
                item.setFornecedor(fornecedor);
            }

            boolean ok = (idEmEdicao == null) ? sistema.cadastrarItem(item) : sistema.atualizarItem(item);
            if (!ok) throw new IllegalArgumentException("Operação não realizada. Verifique dados duplicados.");

            cancelar();
            atualizar();
            alerta(Alert.AlertType.INFORMATION, "Sucesso", "Item salvo com sucesso.");
        });
    }

    /** 45.9 -> "45,90" (mesmo formato que o usuário digita e que o Validador aceita). */
    private static String paraCampo(double valor) {
        return String.format(Locale.forLanguageTag("pt-BR"), "%.2f", valor);
    }

    private void carregarCombos() {
        comboCategoria.setItems(FXCollections.observableArrayList(sistema.listarCategorias()));
        comboFornecedor.setItems(FXCollections.observableArrayList(sistema.listarFornecedores()));
    }

    private void limparFormulario() {
        campoNome.clear();
        campoDescricao.clear();
        campoTaxa.clear();
        campoReposicao.clear();
        comboEstado.setValue(null);
        comboCategoria.setValue(null);
        comboFornecedor.setValue(null);
    }
}