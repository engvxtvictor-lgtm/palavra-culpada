package br.com.vxt.palavraculpada.dados;

/**
 * O nome de usuário já existe.
 *
 * <p>O serviço de cadastro traduz esta exceção em um erro de formulário, em vez
 * de deixar o erro do banco chegar ao jogador.</p>
 */
public final class NomeEmUsoException extends RepositorioException {

    public NomeEmUsoException(String nomeUsuario, Throwable causa) {
        super("já existe um usuário com o nome " + nomeUsuario, causa);
    }
}
