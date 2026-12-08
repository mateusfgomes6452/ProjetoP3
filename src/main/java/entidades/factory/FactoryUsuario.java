package entidades.factory;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import entidades.Usuario;

/**
 * PADRÃO FACTORY METHOD - "criador".
 * Define o passo a passo para criar um usuário (novoUsuario), mas deixa para
 * as subclasses decidirem QUAL tipo de usuário nasce (o método criar).
 */

public abstract class FactoryUsuario {
	
	private static final Map<String, FactoryUsuario> POR_TIPO = Map.of(
            "ADMINISTRADOR", new FactoryAdministrador(),
            "FUNCIONARIO", new FactoryFuncionario(),
            "CLIENTE", new FactoryCliente());

    /** O factory method: cada factory concreta cria o seu tipo de usuário. */
    protected abstract Usuario criar(Usuario.Infos infos);

    /** Passo comum a todos os tipos: junta os dados e chama o factory method. */
    public final Usuario novoUsuario(String nome, String email, String cpf, String senha) {
        return criar(new Usuario.Infos(nome, email, cpf, senha));
    }

    /** Devolve a fábrica do tipo. Aceita o texto da tela ("Funcionário") ou o código ("FUNCIONARIO"). */
    public static FactoryUsuario doTipo(String tipo) {
    	FactoryUsuario factory = tipo == null ? null : POR_TIPO.get(normalizar(tipo));
        if (factory == null) {
            throw new IllegalArgumentException("Tipo de usuário inválido: " + tipo);
        }
        return factory;
    }

    // "Funcionário" -> "FUNCIONARIO" (tira acento e espaços, deixa maiúsculo)
    private static String normalizar(String tipo) {
        String semAcento = Normalizer.normalize(tipo.strip(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toUpperCase(Locale.ROOT);
    }
}
