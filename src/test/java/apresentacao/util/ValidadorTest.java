package apresentacao.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Validador")
class ValidadorTest {

    private static void assertErro(String trechoDaMensagem, Runnable acao) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, acao::run);
        assertTrue(e.getMessage().contains(trechoDaMensagem),
                "Mensagem inesperada: " + e.getMessage());
    }

    @Test
    @DisplayName("texto remove espaços das pontas e aceita texto comum")
    void textoValido() {
        assertEquals("Furadeira", Validador.texto("  Furadeira  ", "Nome"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    @DisplayName("texto vazio ou em branco pede para preencher o campo")
    void textoVazio(String valor) {
        assertErro("Preencha o campo \"Nome\"", () -> Validador.texto(valor, "Nome"));
    }

    @Test
    @DisplayName("texto nulo pede para preencher o campo")
    void textoNulo() {
        assertErro("Preencha o campo \"Nome\"", () -> Validador.texto(null, "Nome"));
    }

    @Test
    @DisplayName("texto rejeita ponto e vírgula e quebra de linha")
    void textoComCaracteresProibidos() {
        assertErro("ponto e vírgula", () -> Validador.texto("a;b", "Nome"));
        assertErro("ponto e vírgula", () -> Validador.texto("a\nb", "Nome"));
    }

    @Test
    @DisplayName("texto respeita o tamanho máximo")
    void textoMuitoLongo() {
        assertErro("no máximo 100", () -> Validador.texto("x".repeat(101), "Nome"));
        assertEquals(255, Validador.texto("x".repeat(255), "Descrição", 255).length());
    }

    @Test
    @DisplayName("nomePessoa aceita acentos, hífen e apóstrofo")
    void nomeValido() {
        assertEquals("José d'Ávila-Neto", Validador.nomePessoa(" José d'Ávila-Neto ", "Nome"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ana1", "A", "123", "@lice", "Maria; Silva"})
    @DisplayName("nomePessoa rejeita números, símbolos e nomes de uma letra")
    void nomeInvalido(String valor) {
        assertThrows(IllegalArgumentException.class, () -> Validador.nomePessoa(valor, "Nome"));
    }

    @Test
    @DisplayName("cpf válido passa")
    void cpfValido() {
        assertEquals("529.982.247-25", Validador.cpf("529.982.247-25"));
    }

    @Test
    @DisplayName("cpf sem pontuação ou incompleto é rejeitado pelo formato")
    void cpfFormatoErrado() {
        assertErro("000.000.000-00", () -> Validador.cpf("52998224725"));
        assertErro("000.000.000-00", () -> Validador.cpf("529.982"));
    }

    @Test
    @DisplayName("cpf com dígitos repetidos ou verificador errado é rejeitado")
    void cpfDigitosVerificadores() {
        assertErro("verificadores", () -> Validador.cpf("111.111.111-11"));
        assertErro("verificadores", () -> Validador.cpf("529.982.247-24"));
    }

    @Test
    @DisplayName("email aceita formato comum e rejeita sem domínio")
    void emailFormato() {
        assertEquals("a.b@empresa.com.br", Validador.email("a.b@empresa.com.br"));
        assertErro("nome@dominio.com", () -> Validador.email("semarroba"));
        assertErro("nome@dominio.com", () -> Validador.email("a@b"));
    }

    @Test
    @DisplayName("emailLoja exige o domínio @loja.com")
    void emailLoja() {
        assertEquals("fulano@loja.com", Validador.emailLoja("fulano@loja.com"));
        assertEquals("Fulano@LOJA.com", Validador.emailLoja("Fulano@LOJA.com"));
        assertErro("@loja.com", () -> Validador.emailLoja("fulano@gmail.com"));
    }

    @Test
    @DisplayName("cnpj aceita o formato com pontuação e coloca letras em maiúsculo")
    void cnpjValido() {
        assertEquals("11.222.333/0001-81", Validador.cnpj("11.222.333/0001-81"));
        assertEquals("AB.123.CDE/0001-81", Validador.cnpj("ab.123.cde/0001-81"));
    }

    @Test
    @DisplayName("cnpj sem pontuação ou com letras nos dígitos finais é rejeitado")
    void cnpjInvalido() {
        assertErro("XX.XXX.XXX/XXXX-XX", () -> Validador.cnpj("11222333000181"));
        assertErro("XX.XXX.XXX/XXXX-XX", () -> Validador.cnpj("11.222.333/0001-AB"));
    }

    @Test
    @DisplayName("telefone aceita celular e fixo")
    void telefoneValido() {
        assertEquals("(81) 9 9999-9999", Validador.telefone("(81) 9 9999-9999"));
        assertEquals("(81) 3333-4444", Validador.telefone("(81) 3333-4444"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"81999999999", "(81) 99999-9999", "(81) 9 9999-999", "(8) 3333-4444"})
    @DisplayName("telefone fora do padrão é rejeitado")
    void telefoneInvalido(String valor) {
        assertErro("Telefone inválido", () -> Validador.telefone(valor));
    }

    @Test
    @DisplayName("senha valida tamanho e espaços, sem alterar o texto")
    void senha() {
        assertEquals("abc123", Validador.senha("abc123"));
        assertErro("curta", () -> Validador.senha("12345"));
        assertErro("espaços", () -> Validador.senha("abc 123"));
        assertErro("Senha", () -> Validador.senha(""));
        assertErro("muito longa", () -> Validador.senha("x".repeat(51)));
    }

    @Test
    @DisplayName("valorMonetario aceita 45, 45,90, 45.9, 1.234,56 e R$ 1.500")
    void valorValido() {
        assertEquals(45.0, Validador.valorMonetario("45", "Valor"));
        assertEquals(45.90, Validador.valorMonetario("45,90", "Valor"));
        assertEquals(45.9, Validador.valorMonetario("45.9", "Valor"));
        assertEquals(1234.56, Validador.valorMonetario("1.234,56", "Valor"));
        assertEquals(1500.0, Validador.valorMonetario("R$ 1.500", "Valor"));
        assertEquals(1500.0, Validador.valorMonetario("1500.0", "Valor"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "NaN", "Infinity", "-5", "1,234", "4,5,6", "12,345"})
    @DisplayName("valorMonetario rejeita texto, NaN, negativo e mais de duas casas decimais")
    void valorInvalido(String valor) {
        assertErro("inválido", () -> Validador.valorMonetario(valor, "Valor"));
    }

    @Test
    @DisplayName("valorMonetario rejeita zero e valores acima do limite")
    void valorForaDoLimite() {
        assertErro("maior que zero", () -> Validador.valorMonetario("0", "Valor"));
        assertErro("no máximo", () -> Validador.valorMonetario("2000000", "Valor"));
    }

    @Test
    @DisplayName("inteiroPositivo aceita números inteiros maiores que zero")
    void inteiroValido() {
        assertEquals(12L, Validador.inteiroPositivo(" 12 ", "ID"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1,5", "abc", "-3", "1.0"})
    @DisplayName("inteiroPositivo rejeita decimais, letras e negativos")
    void inteiroInvalido(String valor) {
        assertErro("números inteiros", () -> Validador.inteiroPositivo(valor, "ID"));
    }

    @Test
    @DisplayName("inteiroPositivo rejeita zero")
    void inteiroZero() {
        assertErro("maior que zero", () -> Validador.inteiroPositivo("0", "ID"));
    }

    @Test
    @DisplayName("selecao exige uma opção escolhida")
    void selecao() {
        assertEquals("Novo", Validador.selecao("Novo", "Estado"));
        assertErro("Selecione", () -> Validador.selecao(null, "Estado"));
        assertErro("Selecione", () -> Validador.selecao("  ", "Estado"));
    }
}
