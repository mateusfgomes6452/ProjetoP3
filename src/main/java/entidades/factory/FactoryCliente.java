package entidades.factory;

import entidades.Cliente;
import entidades.Usuario;
import entidades.Usuario.Infos;

/** PADRÃO FACTORY METHOD - "criador concreto": sabe criar um cliente. */
public class FactoryCliente extends FactoryUsuario{
	@Override
    protected Usuario criar(Usuario.Infos infos) {
        return new Cliente(infos);
    }
}
