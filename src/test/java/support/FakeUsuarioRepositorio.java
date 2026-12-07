package support;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import entidades.Usuario;
import repositories.IUsuarioRepositorio;

public class FakeUsuarioRepositorio implements IUsuarioRepositorio {

    private final List<Usuario> usuarios = new ArrayList<>();
    private long proximoId = 1L;
    private int chamadasSalvar = 0;

    @Override
    public void adicionar(Usuario usuario) {
        if (usuario.getId() == null) {
            usuario.setId(proximoId++);
        } else {
            proximoId = Math.max(proximoId, usuario.getId() + 1);
        }
        usuarios.add(usuario);
    }

    @Override
    public List<Usuario> listarTodos() {
        return usuarios;
    }

    @Override
    public void remover(Usuario usuario) {
        if (usuario.getId() != null) {
            usuarios.removeIf(existente ->
                    Objects.equals(existente.getId(), usuario.getId()));
        }
    }

    @Override
    public Usuario buscarPorCpf(String cpf) {
        if (cpf == null) {
            return null;
        }
        for (Usuario usuario : usuarios) {
            if (cpf.equals(usuario.getCpf())) {
                return usuario;
            }
        }
        return null;
    }

    @Override
    public Usuario buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        for (Usuario usuario : usuarios) {
            if (Objects.equals(usuario.getId(), id)) {
                return usuario;
            }
        }
        return null;
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        if (email == null) {
            return null;
        }
        for (Usuario usuario : usuarios) {
            if (email.equalsIgnoreCase(usuario.getEmail())) {
                return usuario;
            }
        }
        return null;
    }

    @Override
    public void atualizar(Usuario usuario) {
        if (usuario.getId() == null) {
            return;
        }
        for (int i = 0; i < usuarios.size(); i++) {
            if (Objects.equals(usuarios.get(i).getId(), usuario.getId())) {
                usuarios.set(i, usuario);
                chamadasSalvar++;
                return;
            }
        }
    }

    public int getChamadasSalvar() {
        return chamadasSalvar;
    }
}