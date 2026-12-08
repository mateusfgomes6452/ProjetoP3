package business.cruds;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import entidades.Administrador;
import entidades.Categoria;
import entidades.Cliente;
import entidades.ContratoAluguel;
import entidades.Fornecedor;
import entidades.Item;
import entidades.Usuario;
import support.FakeContratoRepositorio;
import support.FakeUsuarioRepositorio;
import support.IdsDeTeste;

@DisplayName("GerenciamentoUsuarios")
class GerenciamentoUsuariosTest {

    private FakeUsuarioRepositorio repositorio;
    private GerenciamentoContratos gerenciamentoContratos;
    private GerenciamentoUsuarios gerenciamentoUsuarios;

    @BeforeEach
    void setUp() {
        repositorio = new FakeUsuarioRepositorio();
        gerenciamentoContratos = new GerenciamentoContratos(new FakeContratoRepositorio());
        gerenciamentoUsuarios = new GerenciamentoUsuarios(repositorio, gerenciamentoContratos);
    }

    private Cliente novoCliente(String email, String cpf) {
        return new Cliente(new Cliente.Infos("Maria Silva", email, cpf, "senha123"));
    }

    @Test
    @DisplayName("cadastrarUsuario deve cadastrar um usuário novo")
    void deveCadastrarUsuarioNovo() {
        Cliente cliente = novoCliente("maria@email.com", "111.111.111-11");
        assertNull(cliente.getId());
        assertTrue(gerenciamentoUsuarios.cadastrarUsuario(cliente));
        assertNotNull(cliente.getId());
        assertSame(cliente, gerenciamentoUsuarios.buscarUsuario(cliente.getId()));
    }

    @Test
    @DisplayName("cadastrarUsuario deve rejeitar quando já existe usuário com o mesmo id")
    void deveRejeitarUsuarioComIdDuplicado() {
        Cliente primeiro = novoCliente("maria@email.com", "111.111.111-11");
        gerenciamentoUsuarios.cadastrarUsuario(primeiro);
        Cliente segundo = novoCliente("outra@email.com", "222.222.222-22");
        segundo.setId(primeiro.getId());
        assertFalse(gerenciamentoUsuarios.cadastrarUsuario(segundo));
        assertEquals(1, gerenciamentoUsuarios.listarUsuarios().size());
    }

    @ParameterizedTest(name = "rejeita usuário com {0}")
    @CsvSource({
        "mesmo CPF, maria@email.com, 111.111.111-11, outra@email.com, 111.111.111-11",
        "mesmo e-mail, maria@email.com, 111.111.111-11, maria@email.com, 222.222.222-22",
        "mesmo e-mail em maiúsculas, maria@email.com, 111.111.111-11, MARIA@EMAIL.COM, 222.222.222-22"
    })
    @DisplayName("cadastrarUsuario deve rejeitar usuário duplicado")
    void deveRejeitarUsuarioDuplicado(String motivo, String email1, String cpf1,
                                      String email2, String cpf2) {
        gerenciamentoUsuarios.cadastrarUsuario(novoCliente(email1, cpf1));
        assertFalse(gerenciamentoUsuarios.cadastrarUsuario(novoCliente(email2, cpf2)));
    }

    @Test
    @DisplayName("atualizarUsuario deve retornar false quando o usuário não existe")
    void deveRetornarFalseAoAtualizarUsuarioInexistente() {
        assertFalse(gerenciamentoUsuarios.atualizarUsuario(999L, "Novo nome", "novo@email.com", "novaSenha"));
    }

    @Test
    @DisplayName("atualizarUsuario deve atualizar nome, e-mail e senha")
    void deveAtualizarDadosDoUsuario() {
        Cliente cliente = novoCliente("maria@email.com", "111.111.111-11");
        gerenciamentoUsuarios.cadastrarUsuario(cliente);
        assertTrue(gerenciamentoUsuarios.atualizarUsuario(cliente.getId(), "Maria Souza", "maria.souza@email.com", "novaSenha"));
        Usuario usuario = gerenciamentoUsuarios.buscarUsuario(cliente.getId());
        assertEquals("Maria Souza", usuario.getNome());
        assertEquals("maria.souza@email.com", usuario.getEmail());
        assertEquals("novaSenha", usuario.getSenha());
        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("desativaUsuario deve retornar false quando o usuário não existe")
    void deveRetornarFalseAoDesativarUsuarioInexistente() {
        assertFalse(gerenciamentoUsuarios.desativaUsuario(999L));
    }

    @Test
    @DisplayName("desativaUsuario deve desativar usuário sem multa pendente")
    void deveDesativarUsuarioSemMultaPendente() {
        Cliente cliente = novoCliente("maria@email.com", "111.111.111-11");
        gerenciamentoUsuarios.cadastrarUsuario(cliente);
        assertTrue(gerenciamentoUsuarios.desativaUsuario(cliente.getId()));
        assertFalse(gerenciamentoUsuarios.buscarUsuario(cliente.getId()).isAtivo());
    }

    @Test
    @DisplayName("desativaUsuario deve rejeitar usuário com multa pendente")
    void naoDeveDesativarUsuarioComMultaPendente() {
        Cliente cliente = novoCliente("maria@email.com", "111.111.111-11");
        gerenciamentoUsuarios.cadastrarUsuario(cliente);
        Categoria categoria = new Categoria(new Categoria.Infos("Ferramentas", "Descrição"));
        Fornecedor fornecedor = new Fornecedor(new Fornecedor.Infos("XPTO", "00.000.000/0001-00", "contato@xpto.com", "8199999999"));
        Item item = Item.builder()
                .nome("Furadeira").descricao("Descrição").estadoConservacao("BOM")
                .taxaDiaria(20.0).valorReposicao(500.0)
                .categoria(categoria).fornecedor(fornecedor)
                .build();
        IdsDeTeste.atribuir(item, 1L);
        ContratoAluguel contrato = new ContratoAluguel(cliente, item,
                new ContratoAluguel.Datas("2026-01-01", "2026-01-10"), 100.0);
        assertTrue(gerenciamentoContratos.cadastrarContrato(contrato));
        contrato.setDataDevolucaoReal("2026-01-15");
        contrato.setValorMulta(50.0);
        contrato.setMultaPaga(false);
        assertTrue(gerenciamentoContratos.finalizarContrato(contrato));
        assertFalse(gerenciamentoUsuarios.desativaUsuario(cliente.getId()));
        assertTrue(gerenciamentoUsuarios.buscarUsuario(cliente.getId()).isAtivo());
        assertEquals(0, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("realizarLogin deve autenticar credenciais corretas")
    void deveAutenticarComCredenciaisCorretas() {
        gerenciamentoUsuarios.cadastrarUsuario(novoCliente("maria@email.com", "111.111.111-11"));
        Usuario usuario = gerenciamentoUsuarios.realizarLogin("maria@email.com", "senha123");
        assertNotNull(usuario);
        assertEquals("CLIENTE", usuario.getTipo());
    }

    @Test
    @DisplayName("realizarLogin deve ignorar maiúsculas e minúsculas no e-mail")
    void deveAutenticarEmailSemDiferenciarMaiusculas() {
        gerenciamentoUsuarios.cadastrarUsuario(novoCliente("maria@email.com", "111.111.111-11"));
        assertNotNull(gerenciamentoUsuarios.realizarLogin("MARIA@EMAIL.COM", "senha123"));
    }

    @Test
    @DisplayName("realizarLogin deve negar acesso quando o e-mail não existe")
    void deveNegarAcessoEmailInexistente() {
        assertNull(gerenciamentoUsuarios.realizarLogin("naoexiste@email.com", "qualquer"));
    }

    @Test
    @DisplayName("realizarLogin deve negar acesso quando a senha está incorreta")
    void deveNegarAcessoSenhaIncorreta() {
        gerenciamentoUsuarios.cadastrarUsuario(novoCliente("maria@email.com", "111.111.111-11"));
        assertNull(gerenciamentoUsuarios.realizarLogin("maria@email.com", "senhaErrada"));
    }

    @Test
    @DisplayName("realizarLogin deve negar acesso ao usuário inativo")
    void deveNegarAcessoUsuarioInativo() {
        Cliente cliente = novoCliente("maria@email.com", "111.111.111-11");
        gerenciamentoUsuarios.cadastrarUsuario(cliente);
        gerenciamentoUsuarios.desativaUsuario(cliente.getId());
        assertNull(gerenciamentoUsuarios.realizarLogin("maria@email.com", "senha123"));
    }

    @Test
    @DisplayName("realizarLogin deve reconhecer usuário administrador")
    void deveAutenticarAdministrador() {
        Administrador admin = new Administrador(new Administrador.Infos("Jackson", "admin@loja.com", "000.000.000-00", "admin123"));
        gerenciamentoUsuarios.cadastrarUsuario(admin);
        Usuario usuario = gerenciamentoUsuarios.realizarLogin("admin@loja.com", "admin123");
        assertNotNull(usuario);
        assertEquals("ADMINISTRADOR", usuario.getTipo());
    }

    @Test
    @DisplayName("fake deve substituir usuário com o mesmo ID")
    void deveAtualizarUsuarioPorIdNoFake() {
        Cliente original = novoCliente("maria@email.com", "111.111.111-11");
        original.setId(1000L);
        repositorio.adicionar(original);
        Cliente atualizado = novoCliente("novo@email.com", "111.111.111-11");
        atualizado.setId(Long.valueOf("1000"));
        repositorio.atualizar(atualizado);
        assertSame(atualizado, repositorio.buscarPorId(1000L));
        assertEquals(1, repositorio.getChamadasSalvar());
    }
}