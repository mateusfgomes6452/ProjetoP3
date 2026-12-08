package business.cruds;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import entidades.Categoria;
import entidades.Fornecedor;
import entidades.Item;
import support.FakeItemRepositorio;
import support.IdsDeTeste;

@DisplayName("GerenciamentoItens")
class GerenciamentoItensTest {

    private FakeItemRepositorio repositorio;
    private GerenciamentoItens gerenciamentoItens;
    private Categoria categoria;
    private Fornecedor fornecedor;

    @BeforeEach
    void setUp() {
        repositorio = new FakeItemRepositorio();
        gerenciamentoItens = new GerenciamentoItens(repositorio);
        categoria = new Categoria(new Categoria.Infos("Ferramentas", "Ferramentas em geral"));
        fornecedor = new Fornecedor(new Fornecedor.Infos("Fornecedor XPTO", "00.000.000/0001-00", "contato@xpto.com", "8199999999"));
    }

    private Item novoItem() {
    	return Item.builder()
        .nome("Furadeira").descricao("Furadeira de impacto").estadoConservacao("BOM")
        .taxaDiaria(20.0).valorReposicao(500.0)
        .categoria(categoria).fornecedor(fornecedor)
        .build();
    }

    @Test
    @DisplayName("cadastrarItem deve cadastrar um item novo e deixá-lo disponível")
    void deveCadastrarItemNovo() {
        Item item = novoItem();
        assertNull(item.getId());
        assertTrue(gerenciamentoItens.cadastrarItem(item));
        assertNotNull(item.getId());
        assertTrue(item.estaDisponivel());
    }

    @Test
    @DisplayName("cadastrarItem deve rejeitar quando já existe item com o mesmo id")
    void deveRejeitarItemComIdDuplicado() {
        Item primeiro = novoItem();
        gerenciamentoItens.cadastrarItem(primeiro);
        Item segundo = novoItem();
        IdsDeTeste.atribuir(segundo, primeiro.getId());
        assertFalse(gerenciamentoItens.cadastrarItem(segundo));
        assertEquals(1, gerenciamentoItens.listarItens().size());
    }

    @Test
    @DisplayName("buscarItem deve retornar o item quando existir")
    void deveEncontrarItemExistente() {
        Item item = novoItem();
        gerenciamentoItens.cadastrarItem(item);
        assertSame(item, gerenciamentoItens.buscarItem(item.getId()));
    }

    @Test
    @DisplayName("buscarItem deve retornar null quando não existir")
    void deveRetornarNullAoBuscarItemInexistente() {
        assertNull(gerenciamentoItens.buscarItem(999L));
    }

    @Test
    @DisplayName("atualizarItem deve retornar false quando o item não existe")
    void deveRetornarFalseAoAtualizarItemInexistente() {
        Item itemNovo = Item.builder()
                .nome("Novo nome").descricao("Nova descrição").estadoConservacao("OTIMO")
                .taxaDiaria(30.0).valorReposicao(600.0)
                .categoria(null).fornecedor(null)
                .build();
        assertFalse(gerenciamentoItens.atualizarItem(itemNovo));
    }

    @Test
    @DisplayName("atualizarItem deve atualizar os campos do item existente")
    void deveAtualizarCamposDoItem() {
        Item itemOriginal = novoItem();
        gerenciamentoItens.cadastrarItem(itemOriginal);
        Item itemNovo = Item.builder()
                .nome("Serra Elétrica")
                .descricao("Serra circular")
                .estadoConservacao("OTIMO")
                .taxaDiaria(35.0)
                .valorReposicao(800.0)
                .categoria(categoria)
                .fornecedor(fornecedor)
                .build();
        IdsDeTeste.atribuir(itemNovo, itemOriginal.getId());
        assertTrue(gerenciamentoItens.atualizarItem(itemNovo));
        Item atualizado = gerenciamentoItens.buscarItem(itemOriginal.getId());
        assertNotNull(atualizado);
        assertEquals("Serra Elétrica", atualizado.getNome());
        assertEquals("Serra circular", atualizado.getDescricao());
        assertEquals(35.0, atualizado.getTaxaDiaria(), 0.0001);
        assertEquals("OTIMO", atualizado.getEstadoConservacao());
        assertEquals(800.0, atualizado.getValorReposicao(), 0.0001);
        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("excluirItem deve retornar false quando o item não existe")
    void deveRetornarFalseAoExcluirItemInexistente() {
        assertFalse(gerenciamentoItens.excluirItem(999L));
    }

    @Test
    @DisplayName("excluirItem deve desativar sem remover o registro")
    void deveDesativarItem() {
        Item item = novoItem();
        gerenciamentoItens.cadastrarItem(item);
        assertTrue(gerenciamentoItens.excluirItem(item.getId()));
        Item atualizado = gerenciamentoItens.buscarItem(item.getId());
        assertNotNull(atualizado);
        assertFalse(atualizado.isAtivo());
        assertFalse(atualizado.estaDisponivel());
        assertEquals(1, gerenciamentoItens.listarItens().size());
        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("a sequência simulada deve avançar após um ID explícito")
    void deveIncrementarAPartirDoMaiorId() {
        Item primeiro = novoItem();
        IdsDeTeste.atribuir(primeiro, 500L);
        assertTrue(gerenciamentoItens.cadastrarItem(primeiro));
        Item segundo = novoItem();
        assertTrue(gerenciamentoItens.cadastrarItem(segundo));
        assertEquals(501L, segundo.getId());
    }

    @Test
    @DisplayName("não deve desativar item atualmente alugado")
    void naoDeveDesativarItemAlugado() {
        Item item = novoItem();
        gerenciamentoItens.cadastrarItem(item);
        item.alugar();
        assertFalse(gerenciamentoItens.excluirItem(item.getId()));
        assertTrue(item.isAtivo());
        assertTrue(item.estaAlugado());
        assertEquals(0, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("não deve desativar item já inativo")
    void naoDeveDesativarItemJaInativo() {
        Item item = novoItem();
        gerenciamentoItens.cadastrarItem(item);
        gerenciamentoItens.excluirItem(item.getId());
        assertFalse(gerenciamentoItens.excluirItem(item.getId()));
        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("atualizarItem deve rejeitar item nulo")
    void naoDeveAtualizarItemNulo() {
        assertFalse(gerenciamentoItens.atualizarItem(null));
        assertEquals(0, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("atualizarItem deve rejeitar ID inexistente")
    void naoDeveAtualizarItemComIdInexistente() {
        Item item = novoItem();
        IdsDeTeste.atribuir(item, 999L);
        assertFalse(gerenciamentoItens.atualizarItem(item));
        assertEquals(0, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("repositório fake deve buscar e remover um ID fora do cache usual de Long")
    void deveBuscarERemoverPorValorDoId() {
        Item item = novoItem();
        IdsDeTeste.atribuir(item, 1000L);
        repositorio.adicionar(item);
        assertSame(item, repositorio.buscarPorId(Long.valueOf("1000")));
        repositorio.remover(Long.valueOf("1000"));
        assertNull(repositorio.buscarPorId(1000L));
        assertTrue(repositorio.listarTodos().isEmpty());
    }
}