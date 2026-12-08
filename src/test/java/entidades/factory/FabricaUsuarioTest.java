package entidades.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import entidades.Administrador;
import entidades.Cliente;
import entidades.Funcionario;
import entidades.Usuario;

@DisplayName("FabricaUsuario - padrão Factory Method")
class FabricaUsuarioTest {

    @ParameterizedTest(name = "\"{0}\" cria um usuário do tipo {1}")
    @CsvSource({
        "Administrador, ADMINISTRADOR",
        "Funcionário,   FUNCIONARIO",
        "Cliente,       CLIENTE",
        "FUNCIONARIO,   FUNCIONARIO"
    })
    void criaOTipoPedido(String tipo, String esperado) {
        Usuario usuario = FactoryUsuario.doTipo(tipo)
                .novoUsuario("Ana", "ana@loja.com", "529.982.247-25", "123456");

        assertEquals(esperado, usuario.getTipo());
        assertEquals("Ana", usuario.getNome());
        assertTrue(usuario.isAtivo());
    }

    @Test
    @DisplayName("cada fábrica concreta cria a sua classe")
    void fabricasConcretas() {
        assertInstanceOf(Administrador.class, new FactoryAdministrador().novoUsuario("A", "a@loja.com", "1", "x"));
        assertInstanceOf(Funcionario.class, new FactoryFuncionario().novoUsuario("F", "f@loja.com", "2", "x"));
        assertInstanceOf(Cliente.class, new FactoryCliente().novoUsuario("C", "c@loja.com", "3", "x"));
    }

    @Test
    @DisplayName("tipo desconhecido é recusado")
    void tipoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> FactoryUsuario.doTipo("Gerente"));
    }
}