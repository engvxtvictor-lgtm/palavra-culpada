package br.com.vxt.palavraculpada.dados;

/**
 * Como o app encontra o PostgreSQL.
 *
 * <p>Lida das variáveis de ambiente {@code DB_URL}, {@code DB_USUARIO} e
 * {@code DB_SENHA}. Sem elas, usa o banco de desenvolvimento local criado na
 * etapa 6 — os valores padrão são públicos de propósito, não são segredo.</p>
 *
 * @param url     JDBC completa, por exemplo {@code jdbc:postgresql://localhost:5432/palavra_culpada}
 * @param usuario role do app
 * @param senha   senha da role
 */
public record ConfiguracaoBanco(String url, String usuario, String senha) {

    public static final String URL_PADRAO = "jdbc:postgresql://localhost:5432/palavra_culpada";
    public static final String USUARIO_PADRAO = "palavra_culpada";
    public static final String SENHA_PADRAO = "palavra_culpada_dev";

    public ConfiguracaoBanco {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("DB_URL não pode ser vazia");
        }
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("DB_USUARIO não pode ser vazio");
        }
        if (senha == null) {
            throw new IllegalArgumentException("DB_SENHA não pode ser nula");
        }
    }

    /** Configuração do ambiente, com os padrões de desenvolvimento. */
    public static ConfiguracaoBanco doAmbiente() {
        return new ConfiguracaoBanco(
                valor("DB_URL", URL_PADRAO),
                valor("DB_USUARIO", USUARIO_PADRAO),
                valor("DB_SENHA", SENHA_PADRAO));
    }

    private static String valor(String nome, String padrao) {
        String lido = System.getenv(nome);
        return lido == null || lido.isBlank() ? padrao : lido.trim();
    }
}
