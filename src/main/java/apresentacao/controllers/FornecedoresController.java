package apresentacao.controllers;

import apresentacao.base.*;
import entidades.Fornecedor;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.beans.property.ReadOnlyObjectWrapper;
import apresentacao.util.Formatador;
import apresentacao.util.Validador;

import java.util.List;

public class FornecedoresController extends BaseControllers<Fornecedor> {
	

    @FXML private TableColumn<Fornecedor, Long> colId;
    @FXML private TableColumn<Fornecedor, String> colRazao;
    @FXML private TableColumn<Fornecedor, String> colCnpj;
    @FXML private TableColumn<Fornecedor, String> colEmail;
    @FXML private TableColumn<Fornecedor, String> colTelefone;
    @FXML private TableColumn<Fornecedor, String> colStatus;
    @FXML private TextField razao;
    @FXML private TextField cnpj;
    @FXML private TextField email;
    @FXML private TextField telefone;

    @FXML
    private void initialize() {
    	colId.setCellValueFactory(x -> new ReadOnlyObjectWrapper<>(x.getValue().getId()));
        colRazao.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getRazaoSocial()));
        colCnpj.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getCnpj()));
        colEmail.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getEmail()));
        colTelefone.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().getTelefone()));
        colStatus.setCellValueFactory(x -> new ReadOnlyStringWrapper(x.getValue().isAtivo() ? "Ativo" : "Inativo"));
        
        Formatador.aplicar(cnpj, Formatador.CNPJ);
        Formatador.aplicarTelefone(telefone);
        iniciarBase();
    }

    @Override protected List<Fornecedor> listarRegistros() { return sistema.listarFornecedores(); }
    @Override protected boolean estaAtivo(Fornecedor f) { return f.isAtivo(); }
    @Override protected Long idDe(Fornecedor f) { return f.getId(); }
    @Override protected String nomeDe(Fornecedor f) { return f.getRazaoSocial(); }
    @Override protected String descricaoDe(Fornecedor f) { return f.getCnpj() + " " + f.getEmail() + " " + f.getTelefone(); }
    @Override protected boolean desativarRegistro(Fornecedor f) { return sistema.desativarFornecedor(f.getId()); }
    @Override protected String nomeEntidade() { return "fornecedor"; }

    @FXML
    private void novo() {
        executar("abrir cadastro", () -> {
            exigirSessao();
            idEmEdicao = null;
            tituloFormulario.setText("Cadastrar fornecedor");
            razao.clear(); cnpj.clear(); email.clear(); telefone.clear();
            cnpj.setDisable(false);
            btnSalvar.setText("Cadastrar fornecedor");
            exibirFormulario(true);
            razao.requestFocus();
        });
    }

    @FXML
    private void editar() {
        executar("editar fornecedor", () -> {
            exigirSessao();
            Fornecedor f = selecionado();
            idEmEdicao = f.getId();
            tituloFormulario.setText("Editar fornecedor #" + f.getId());
            razao.setText(f.getRazaoSocial()); cnpj.setText(f.getCnpj());
            email.setText(f.getEmail()); telefone.setText(f.getTelefone());
            cnpj.setDisable(true);
            btnSalvar.setText("Salvar alterações");
            exibirFormulario(true);
            razao.requestFocus();
        });
    }

    @FXML
    private void salvar() {
        executar("salvar fornecedor", () -> {
            exigirSessao();
            String nome = Validador.texto(razao.getText(), "Razão social");
            String emailFor = Validador.emailLoja(email.getText());
            String telefoneFor = Validador.telefone(telefone.getText());

            final boolean sucesso;
            if (idEmEdicao == null) {
                String documento = Validador.cnpj(cnpj.getText());
                if (sistema.listarFornecedores().stream().anyMatch(f -> documento.equals(f.getCnpj())))
                    throw new IllegalArgumentException("Já existe um fornecedor cadastrado com este CNPJ.");
                sucesso = sistema.cadastrarFornecedor(
                        new Fornecedor(new Fornecedor.Infos(nome, documento, emailFor, telefoneFor)));
            } else {
                Fornecedor atual = sistema.buscarFornecedor(idEmEdicao);
                if (atual == null) throw new IllegalArgumentException("Fornecedor não encontrado.");
                
                atual.setRazaoSocial(nome);
                atual.setEmail(emailFor);
                atual.setTelefone(telefoneFor);
                
                sucesso = sistema.atualizarFornecedor(atual);
            }
            if (!sucesso) throw new IllegalArgumentException("Operação não realizada. Verifique ID/CNPJ duplicado.");
            cancelar();
            atualizar();
            alerta(Alert.AlertType.INFORMATION, "Sucesso", "Fornecedor salvo com sucesso.");
        });
    }
}
