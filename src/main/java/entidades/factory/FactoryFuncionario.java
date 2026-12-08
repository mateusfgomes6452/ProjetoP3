package entidades.factory;

import entidades.Funcionario;
import entidades.Usuario;

/** PADRÃO FACTORY METHOD - "criador concreto": sabe criar um Funcionario. */
public class FactoryFuncionario extends FactoryUsuario{

	@Override
    protected Usuario criar(Usuario.Infos infos) {
        return new Funcionario(infos);
    }
}
