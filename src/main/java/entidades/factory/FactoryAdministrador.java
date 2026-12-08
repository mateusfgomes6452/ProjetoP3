package entidades.factory;

import entidades.Administrador;
import entidades.Usuario;

/** PADRÃO FACTORY METHOD - "criador concreto": sabe criar um Administrador. */
public class FactoryAdministrador extends FactoryUsuario {
	
	@Override
    protected Usuario criar(Usuario.Infos infos) {
        return new Administrador(infos);
    }
}
