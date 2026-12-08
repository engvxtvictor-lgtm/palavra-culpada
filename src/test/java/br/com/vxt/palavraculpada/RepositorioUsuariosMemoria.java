package br.com.vxt.palavraculpada;

import br.com.vxt.palavraculpada.dados.NomeEmUsoException;
import br.com.vxt.palavraculpada.dados.RepositorioUsuarios;
import br.com.vxt.palavraculpada.dados.Usuario;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repositório em memória para os testes de HTTP.
 *
 * <p>Assim os testes de tela e de sessão não dependem do PostgreSQL; os testes
 * de {@code dados} continuam usando o banco de verdade.</p>
 */
public final class RepositorioUsuariosMemoria implements RepositorioUsuarios {

    private final Map<String, Usuario> porNome = new HashMap<>();
    private final AtomicLong proximoId = new AtomicLong(1);

    @Override
    public synchronized Usuario criar(String nomeUsuario, String senhaHash) {
        if (porNome.containsKey(nomeUsuario)) {
            throw new NomeEmUsoException(nomeUsuario, null);
        }
        Usuario usuario = new Usuario(proximoId.getAndIncrement(), nomeUsuario, senhaHash, Instant.now());
        porNome.put(nomeUsuario, usuario);
        return usuario;
    }

    @Override
    public synchronized Optional<Usuario> buscarPorNome(String nomeUsuario) {
        return Optional.ofNullable(porNome.get(nomeUsuario));
    }

    @Override
    public synchronized Optional<Usuario> buscarPorId(long id) {
        return porNome.values().stream().filter(usuario -> usuario.id() == id).findFirst();
    }
}
