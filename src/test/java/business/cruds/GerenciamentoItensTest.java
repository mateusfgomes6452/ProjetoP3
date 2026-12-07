package business.cruds;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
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
        fornecedor = new Fornecedor(new Fornecedor.Infos("Fornecedor XPTO", "00.000.000/000(1L)-00", "contato@xpto.com", "8(1L)99999999"));
    }

    private Item novoItem() {
        return new Item(new Item.Infos("Furadeira", "Furadeira de impacto", "BOM"), new Item.ValoresItem(20.0, 500.0), categoria, fornecedor);
    }

    @Test
    @DisplayName("cadastrarItem deve cadastrar um item novo e deixá-lo disponível")
    void deveCadastrarItemNovo() {
        Item item = novoItem();

        boolean resultado = gerenciamentoItens.cadastrarItem(item);

        assertTrue(resultado);
        assertTrue(item.estaDisponivel());
    }

    @Test
    @Disabled("desativado enquanto não foi criado o bd")
    @DisplayName("cadastrarItem deve rejeitar quando já existe item com o mesmo id")
    void deveRejeitarItemComIdDuplicado() {
        gerenciamentoItens.cadastrarItem(novoItem());

        boolean resultado = gerenciamentoItens.cadastrarItem(novoItem());

        assertFalse(resultado);
        assertEquals((1L), gerenciamentoItens.listarItens().size());
    }

    
    @Test
    @Disabled("desativado enquanto não foi criado o bd")
    @DisplayName("buscarItem deve retornar o item quando existir")
    void deveEncontrarItemExistente() {
        gerenciamentoItens.cadastrarItem(novoItem());

        assertNotNull(gerenciamentoItens.buscarItem((1L)));
    }

    @Test
    @DisplayName("buscarItem deve retornar null quando não existir")
    void deveRetornarNullAoBuscarItemInexistente() {
        assertNull(gerenciamentoItens.buscarItem(999L));
    }

    @Test
    @DisplayName("atualizarItem deve retornar false quando o item não existe")
    void deveRetornarFalseAoAtualizarItemInexistente() {
        Item itemNovo = new Item(new Item.Infos("Novo nome", "Nova descrição", "OTIMO"), new Item.ValoresItem(30.0, 600.0), null, null);
        boolean resultado = gerenciamentoItens.atualizarItem(itemNovo);

        assertFalse(resultado);
    }

    
    @Test
    @DisplayName("atualizarItem deve atualizar os campos do item existente")
    void deveAtualizarCamposDoItem() {

        Item itemOriginal = novoItem();

        IdsDeTeste.atribuir(itemOriginal, 1L);

        gerenciamentoItens.cadastrarItem(itemOriginal);

        Item itemNovo = new Item(
                new Item.Infos(
                        "Serra Elétrica",
                        "Serra circular",
                        "OTIMO"),
                new Item.ValoresItem(35.0, 800.0),
                categoria,
                fornecedor);

        IdsDeTeste.atribuir(itemNovo, itemOriginal.getId());

        boolean resultado =
                gerenciamentoItens.atualizarItem(itemNovo);

        Item atualizado =
                gerenciamentoItens.buscarItem(itemOriginal.getId());

        assertTrue(resultado);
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

        IdsDeTeste.atribuir(item, 1L);

        gerenciamentoItens.cadastrarItem(item);

        boolean resultado =
                gerenciamentoItens.excluirItem(item.getId());

        Item atualizado =
                gerenciamentoItens.buscarItem(item.getId());

        assertTrue(resultado);
        assertNotNull(atualizado);
        assertFalse(atualizado.isAtivo());
        assertFalse(atualizado.estaDisponivel());

        assertEquals(1, gerenciamentoItens.listarItens().size());
        assertEquals(1, repositorio.getChamadasSalvar());
    }

    @Test
    @Disabled("desativado enquanto não foi criado o bd")
    @DisplayName("gerarProximoId deve retornar o maior id cadastrado + 1")
    void deveIncrementarAPartirDoMaiorId() {
        gerenciamentoItens.cadastrarItem(novoItem());
        gerenciamentoItens.cadastrarItem(novoItem());
    }

    @Test
    @DisplayName("não deve desativar item atualmente alugado")
    void naoDeveDesativarItemAlugado() {

        Item item = novoItem();

        IdsDeTeste.atribuir(item, 1L);

        gerenciamentoItens.cadastrarItem(item);

        item.alugar();

        assertFalse(
                gerenciamentoItens.excluirItem(item.getId()));

        assertTrue(item.isAtivo());
        assertTrue(item.estaAlugado());
        assertEquals(0, repositorio.getChamadasSalvar());
    }

    @Test
    @DisplayName("não deve desativar item já inativo")
    void naoDeveDesativarItemJaInativo() {

        Item item = novoItem();

        IdsDeTeste.atribuir(item, 1L);

        gerenciamentoItens.cadastrarItem(item);

        gerenciamentoItens.excluirItem(item.getId());

        assertFalse(
                gerenciamentoItens.excluirItem(item.getId()));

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
}