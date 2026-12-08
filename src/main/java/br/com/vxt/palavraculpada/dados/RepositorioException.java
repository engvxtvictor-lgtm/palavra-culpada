package br.com.vxt.palavraculpada.dados;

/**
 * Falha de acesso ao banco já traduzida para o domínio.
 *
 * <p>Os repositórios não deixam {@code SQLException} escapar: quem chama não
 * precisa conhecer JDBC. O SQL e a causa original ficam na exceção encadeada.</p>
 */
public class RepositorioException extends RuntimeException {

    public RepositorioException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
