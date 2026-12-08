package br.com.vxt.palavraculpada.dados;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Base dos testes que falam com o PostgreSQL de verdade.
 *
 * <p>Usa o banco {@code palavra_culpada_teste} (variáveis {@code DB_TESTE_*}
 * sobrescrevem). Se ele não estiver acessível, os testes da classe são
 * <b>pulados</b> — assim {@code mvn test} continua passando em máquina sem banco.
 * O guia de criação está em {@code docs/banco.md}.</p>
 */
abstract class TesteComBanco {

    private static final String URL_PADRAO = "jdbc:postgresql://localhost:5432/palavra_culpada_teste";

    protected static Banco banco;

    @BeforeAll
    static void abrirBanco() {
        ConfiguracaoBanco configuracao = configuracaoDeTeste();
        Assumptions.assumeTrue(alcancavel(configuracao),
                "PostgreSQL de teste indisponível em " + configuracao.url() + " — testes de banco pulados");

        banco = Banco.conectar(configuracao);
        banco.migrar();
    }

    @AfterAll
    static void fecharBanco() {
        if (banco != null) {
            banco.close();
            banco = null;
        }
    }

    @BeforeEach
    void limparTabelas() throws SQLException {
        try (Connection conexao = banco.conexao();
             Statement comando = conexao.createStatement()) {
            comando.execute("TRUNCATE progresso, pistas, fases, usuarios RESTART IDENTITY CASCADE");
        }
    }

    static ConfiguracaoBanco configuracaoDeTeste() {
        return new ConfiguracaoBanco(
                valor("DB_TESTE_URL", URL_PADRAO),
                valor("DB_TESTE_USUARIO", ConfiguracaoBanco.USUARIO_PADRAO),
                valor("DB_TESTE_SENHA", ConfiguracaoBanco.SENHA_PADRAO));
    }

    private static boolean alcancavel(ConfiguracaoBanco configuracao) {
        DriverManager.setLoginTimeout(3);
        try (Connection ignorada = DriverManager.getConnection(
                configuracao.url(), configuracao.usuario(), configuracao.senha())) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static String valor(String nome, String padrao) {
        String lido = System.getenv(nome);
        return lido == null || lido.isBlank() ? padrao : lido.trim();
    }
}
