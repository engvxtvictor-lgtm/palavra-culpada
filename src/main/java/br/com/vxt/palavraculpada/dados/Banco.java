package br.com.vxt.palavraculpada.dados;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Pool de conexões do PostgreSQL e dono das migrations.
 *
 * <p>Abre o pool no construtor (falha cedo se o banco não responder) e aplica
 * as migrations de {@code db/migration} antes de o servidor subir. Usar
 * {@code try}-with-resources no {@code main} fecha o pool no encerramento.</p>
 */
public final class Banco implements AutoCloseable {

    private static final Logger LOG = LoggerFactory.getLogger(Banco.class);

    private final HikariDataSource fonte;
    private final ConfiguracaoBanco configuracao;

    private Banco(HikariDataSource fonte, ConfiguracaoBanco configuracao) {
        this.fonte = fonte;
        this.configuracao = configuracao;
    }

    /**
     * Cria o pool. Tenta abrir uma conexão na hora: se o serviço estiver
     * parado ou a senha estiver errada, a exceção sai daqui com o endereço.
     */
    public static Banco conectar(ConfiguracaoBanco configuracao) {
        HikariConfig hikari = new HikariConfig();
        hikari.setJdbcUrl(configuracao.url());
        hikari.setUsername(configuracao.usuario());
        hikari.setPassword(configuracao.senha());
        hikari.setPoolName("palavra-culpada");
        hikari.setMaximumPoolSize(10);
        hikari.setMinimumIdle(2);
        hikari.setConnectionTimeout(5_000);

        try {
            return new Banco(new HikariDataSource(hikari), configuracao);
        } catch (RuntimeException e) {
            throw new IllegalStateException(
                    "não consegui conectar no PostgreSQL em " + configuracao.url()
                            + ". Confira se o serviço está rodando e as variáveis "
                            + "DB_URL/DB_USUARIO/DB_SENHA.", e);
        }
    }

    /** Aplica as migrations pendentes e devolve quantas rodaram. */
    public int migrar() {
        Flyway flyway = Flyway.configure()
                .dataSource(fonte)
                .locations("classpath:db/migration")
                .load();
        MigrateResult resultado = flyway.migrate();
        LOG.info("banco pronto em {} — {} migration(s) aplicada(s)",
                configuracao.url(), resultado.migrationsExecuted);
        return resultado.migrationsExecuted;
    }

    /** Uma conexão do pool; quem chama fecha. */
    public Connection conexao() throws SQLException {
        return fonte.getConnection();
    }

    @Override
    public void close() {
        fonte.close();
        LOG.info("pool de conexões fechado");
    }
}
