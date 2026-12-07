package apresentacao.util;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validação de formato dos campos digitados nas telas.
 *
 * <p>Todos os métodos devolvem o valor já limpo (sem espaços nas pontas) ou lançam
 * {@link IllegalArgumentException} com uma mensagem pronta para ser mostrada ao usuário.
 * Os controllers já exibem essa mensagem em um alerta (ver {@code BaseControllers.executar}).</p>
 *
 * <p>Padrão das mensagens: dizem qual campo está errado, qual é o formato esperado e,
 * quando ajuda, dão um exemplo. Esta classe não usa JavaFX, então pode ser testada sem tela.</p>
 */
public final class Validador {

    public static final int TAMANHO_MAXIMO_TEXTO = 100;
    public static final int TAMANHO_MAXIMO_DESCRICAO = 255;
    public static final int SENHA_MINIMA = 6;
    public static final int SENHA_MAXIMA = 50;
    public static final double VALOR_MAXIMO = 1_000_000.00;

    private static final String TEXTO_CARACTERES = " caracteres.";
    private static final String TEXTO_MAIOR_QUE_ZERO = "deve ser maior que zero.";

    private static final Pattern NOME_PESSOA = Pattern.compile("\\p{L}[\\p{L} .'\\-]+");
    private static final Pattern PARTE_LOCAL_EMAIL = Pattern.compile("[\\w.%+-]+");
    private static final Pattern PARTE_DOMINIO_EMAIL = Pattern.compile("[A-Za-z0-9-]+");
    private static final Pattern EMAIL_LOJA = Pattern.compile("[\\w.%+-]+@loja\\.com", Pattern.CASE_INSENSITIVE);
    private static final Pattern FORMATO_CPF = Pattern.compile("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}");
    private static final Pattern FORMATO_CNPJ =
            Pattern.compile("[A-Z0-9]{2}\\.[A-Z0-9]{3}\\.[A-Z0-9]{3}/[A-Z0-9]{4}-\\d{2}");
    private static final Pattern CELULAR = Pattern.compile("\\(\\d{2}\\) 9 \\d{4}-\\d{4}");
    private static final Pattern FIXO = Pattern.compile("\\(\\d{2}\\) \\d{4}-\\d{4}");
    private static final Pattern INTEIRO = Pattern.compile("\\d{1,18}");
    private static final Pattern VALOR_MILHAR_BR = Pattern.compile("\\d{1,3}(\\.\\d{3})+(,\\d{1,2})?");
    private static final Pattern VALOR_SIMPLES = Pattern.compile("\\d+([.,]\\d{1,2})?");

    private Validador() {
    }

    // ------------------------------------------------------------------
    // Texto
    // ------------------------------------------------------------------

    /** Texto obrigatório de até 100 caracteres. */
    public static String texto(String valor, String campo) {
        return texto(valor, campo, TAMANHO_MAXIMO_TEXTO);
    }

    /** Texto obrigatório, sem ponto e vírgula nem quebra de linha, com limite de tamanho. */
    public static String texto(String valor, String campo, int tamanhoMaximo) {
        String limpo = obrigatorio(valor, campo);
        if (limpo.contains(";") || limpo.contains("\n") || limpo.contains("\r")) {
            throw erroCampo(campo, "não pode ter ponto e vírgula nem quebra de linha.");
        }
        if (limpo.length() > tamanhoMaximo) {
            throw erroCampo(campo, "aceita no máximo " + tamanhoMaximo + TEXTO_CARACTERES);
        }
        return limpo;
    }

    /** Nome de pessoa: letras (com acento), espaço, ponto, apóstrofo e hífen; de 2 a 100 caracteres. */
    public static String nomePessoa(String valor, String campo) {
        String limpo = texto(valor, campo);
        if (limpo.length() < 2 || !NOME_PESSOA.matcher(limpo).matches()) {
            throw erroCampo(campo, "deve ter pelo menos 2 letras e não pode ter números nem símbolos.");
        }
        return limpo;
    }

    // ------------------------------------------------------------------
    // Documentos e contato
    // ------------------------------------------------------------------

    /** E-mail em formato válido (nome@dominio.com). */
    public static String email(String valor) {
        String limpo = texto(valor, "E-mail");
        if (!emailValido(limpo)) {
            throw erro("E-mail inválido. Use o formato nome@dominio.com.");
        }
        return limpo;
    }

    /** E-mail em formato válido e do domínio da loja (@loja.com). */
    public static String emailLoja(String valor) {
        String limpo = email(valor);
        if (!EMAIL_LOJA.matcher(limpo).matches()) {
            throw erro("E-mail inválido. Use um endereço @loja.com, como fulano@loja.com.");
        }
        return limpo;
    }

    /** CPF no formato 000.000.000-00 e com dígitos verificadores corretos. */
    public static String cpf(String valor) {
        String limpo = texto(valor, "CPF");
        if (!FORMATO_CPF.matcher(limpo).matches()) {
            throw erro("CPF inválido. Use o formato 000.000.000-00.");
        }
        String digitos = limpo.replace(".", "").replace("-", "");
        if (digitos.chars().distinct().count() == 1
                || !digitoVerificadorCpfValido(digitos, 9)
                || !digitoVerificadorCpfValido(digitos, 10)) {
            throw erro("CPF inválido. Confira os dígitos verificadores.");
        }
        return limpo;
    }

    /** CNPJ no formato XX.XXX.XXX/XXXX-XX (letras e números nas 12 primeiras posições). */
    public static String cnpj(String valor) {
        String limpo = texto(valor, "CNPJ").toUpperCase(Locale.ROOT);
        if (!FORMATO_CNPJ.matcher(limpo).matches()) {
            throw erro("CNPJ inválido. Use o formato XX.XXX.XXX/XXXX-XX.");
        }
        return limpo;
    }

    /** Telefone celular (81) 9 9999-9999 ou fixo (81) 9999-9999. */
    public static String telefone(String valor) {
        String limpo = texto(valor, "Telefone");
        if (!CELULAR.matcher(limpo).matches() && !FIXO.matcher(limpo).matches()) {
            throw erro("Telefone inválido. Use (81) 9 9999-9999 ou (81) 9999-9999.");
        }
        return limpo;
    }

    /** Senha de {@value #SENHA_MINIMA} a {@value #SENHA_MAXIMA} caracteres, sem espaços. Não é alterada. */
    public static String senha(String valor) {
        if (valor == null || valor.isEmpty()) {
            throw erro("Preencha o campo \"Senha\".");
        }
        if (valor.chars().anyMatch(Character::isWhitespace)) {
            throw erro("A senha não pode ter espaços.");
        }
        if (valor.length() < SENHA_MINIMA) {
            throw erro("Senha muito curta. Use pelo menos " + SENHA_MINIMA + TEXTO_CARACTERES);
        }
        if (valor.length() > SENHA_MAXIMA) {
            throw erro("Senha muito longa. Use no máximo " + SENHA_MAXIMA + TEXTO_CARACTERES);
        }
        return valor;
    }

    // ------------------------------------------------------------------
    // Números
    // ------------------------------------------------------------------

    /**
     * Valor em reais maior que zero. Aceita 45, 45,90, 45.90, 1.234,56 e "R$ 45,90".
     * Com ponto seguido de exatamente três dígitos (1.234) o ponto é separador de milhar.
     */
    public static double valorMonetario(String valor, String campo) {
        String limpo = obrigatorio(valor, campo);
        if (limpo.regionMatches(true, 0, "R$", 0, 2)) {
            limpo = limpo.substring(2).strip();
        }
        String normalizado;
        if (VALOR_MILHAR_BR.matcher(limpo).matches()) {
            normalizado = limpo.replace(".", "").replace(',', '.');
        } else if (VALOR_SIMPLES.matcher(limpo).matches()) {
            normalizado = limpo.replace(',', '.');
        } else {
            throw erro("Valor inválido em \"" + campo + "\". Use apenas números, como 45,90.");
        }
        double numero = Double.parseDouble(normalizado);
        if (numero <= 0) {
            throw erroCampo(campo, TEXTO_MAIOR_QUE_ZERO);
        }
        if (numero > VALOR_MAXIMO) {
            throw erroCampo(campo, "deve ser no máximo "
                    + String.format(Locale.forLanguageTag("pt-BR"), "R$ %,.2f", VALOR_MAXIMO) + ".");
        }
        return numero;
    }

    /** Número inteiro maior que zero (por exemplo, um ID). */
    public static Long inteiroPositivo(String valor, String campo) {
        String limpo = obrigatorio(valor, campo);
        if (!INTEIRO.matcher(limpo).matches()) {
            throw erroCampo(campo, "deve conter apenas números inteiros, como 12.");
        }
        long numero = Long.parseLong(limpo);
        if (numero <= 0) {
            throw erroCampo(campo, TEXTO_MAIOR_QUE_ZERO);
        }
        return numero;
    }

    // ------------------------------------------------------------------
    // Seleção
    // ------------------------------------------------------------------

    /** Garante que uma opção (ComboBox, por exemplo) foi escolhida. */
    public static <T> T selecao(T valor, String campo) {
        if (valor == null || (valor instanceof String s && s.isBlank())) {
            throw erro("Selecione uma opção em \"" + campo + "\".");
        }
        return valor;
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw erro("Preencha o campo \"" + campo + "\".");
        }
        return valor.strip();
    }

    private static IllegalArgumentException erro(String mensagem) {
        return new IllegalArgumentException(mensagem);
    }

    /** Monta: O campo "Nome" + detalhe. */
    private static IllegalArgumentException erroCampo(String campo, String detalhe) {
        return erro("O campo \"" + campo + "\" " + detalhe);
    }

    /** nome@dominio.com: parte local, um único @ e domínio com 2+ partes separadas por ponto. */
    private static boolean emailValido(String email) {
        int arroba = email.indexOf('@');
        if (arroba < 1 || arroba != email.lastIndexOf('@')
                || !PARTE_LOCAL_EMAIL.matcher(email.substring(0, arroba)).matches()) {
            return false;
        }
        String[] partes = email.substring(arroba + 1).split("\\.", -1);
        if (partes.length < 2) {
            return false;
        }
        for (String parte : partes) {
            if (!PARTE_DOMINIO_EMAIL.matcher(parte).matches()) {
                return false;
            }
        }
        return true;
    }

    private static boolean digitoVerificadorCpfValido(String digitos, int posicao) {
        int soma = 0;
        for (int i = 0; i < posicao; i++) {
            soma += (digitos.charAt(i) - '0') * (posicao + 1 - i);
        }
        int esperado = (soma * 10) % 11;
        if (esperado == 10) {
            esperado = 0;
        }
        return esperado == digitos.charAt(posicao) - '0';
    }
}
