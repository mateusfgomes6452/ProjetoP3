package apresentacao.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import javafx.scene.control.*;

//classe responsável por manter o formato de valores, cpf, cnpj e telefones
public final class Formatador {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    public static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    public static final String CPF = "###.###.###-##";
    public static final String CNPJ = "##.###.###/####-##";
    public static final String TELEFONE = "(##) # ####-####";
    public static final String TELEFONE_FIXO = "(##) ####-####";

    private Formatador() {}

    /** 1450.0 -> "R$ 1.450,00" */
    public static String moeda(double valor) {
        return "R$ " + String.format(PT_BR, "%,.2f", valor);
    }

    /** "2026-06-02" -> "02/06/2026". Vazio ou inválido vira "—". */
    public static String data(String dataIso) {
        if (dataIso == null || dataIso.isBlank()) {
            return "—";
        }
        try {
            return LocalDate.parse(dataIso).format(DATA_BR);
        } catch (DateTimeParseException e) {
            return dataIso;
        }
    }
    
    public static void aplicar(TextField campo, String padrao) {
        campo.setTextFormatter(new TextFormatter<String>(mudanca -> {
            if (!mudanca.isContentChange()) {
                return mudanca;
            }
            String digitos = mudanca.getControlNewText().replaceAll("\\D", "");
            String formatado = formatar(digitos, padrao);

            mudanca.setRange(0, mudanca.getControlText().length());
            mudanca.setText(formatado);
            mudanca.selectRange(formatado.length(), formatado.length());
            return mudanca;
        }));
    }

    public static void aplicarTelefone(TextField campo) {
        campo.setTextFormatter(new TextFormatter<String>(mudanca -> {
            if (!mudanca.isContentChange()) {
                return mudanca;
            }
            String digitos = mudanca.getControlNewText().replaceAll("\\D", "");
            String padraoAtual = digitos.length() <= 10 ? TELEFONE_FIXO : TELEFONE;
            String formatado = formatar(digitos, padraoAtual);

            mudanca.setRange(0, mudanca.getControlText().length());
            mudanca.setText(formatado);
            mudanca.selectRange(formatado.length(), formatado.length());
            return mudanca;
        }));
    }

    private static String formatar(String digitos, String padrao) {
        StringBuilder resultado = new StringBuilder();
        int posicao = 0;

        for (char c : padrao.toCharArray()) {
            if (posicao >= digitos.length()) {
                break;
            }
            if (c == '#') {
                resultado.append(digitos.charAt(posicao));
                posicao++;
            } else {
                resultado.append(c);
            }
        }
        return resultado.toString();
    }
}
