package br.com.vxt.palavraculpada.dados;

import java.util.Optional;

/**
 * Operações de usuário que o serviço de autenticação precisa.
 *
 * <p>O serviço depende desta interface, não do PostgreSQL: os testes de HTTP
 * usam uma implementação em memória e o app usa {@link UsuarioRepositorio}.</p>
 */
public interface RepositorioUsuarios {

    /** Cadastra o usuário e devolve o registro com id e data do banco. */
    Usuario criar(String nomeUsuario, String senhaHash);

    Optional<Usuario> buscarPorNome(String nomeUsuario);

    Optional<Usuario> buscarPorId(long id);
}
