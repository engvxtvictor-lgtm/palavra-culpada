package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Modo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Progresso do jogador: uma vitória por usuário, fase e modo.
 *
 * <p>A regra de desbloqueio (Fácil → Médio → Difícil e fase seguinte) consulta
 * esta tabela; aqui ficam só o registro e as leituras.</p>
 */
public final class ProgressoRepositorio implements RepositorioProgresso {

    private final Banco banco;

    public ProgressoRepositorio(Banco banco) {
        this.banco = banco;
    }

    /**
     * Registra a vitória. Se já existia, mantém a data da primeira e o menor
     * número de tentativas — jogar de novo não piora o resultado.
     */
    public void registrarVitoria(long usuarioId, int faseNumero, Modo modo, int tentativasUsadas) {
        String sql = """
                INSERT INTO progresso (usuario_id, fase_numero, modo, tentativas_usadas)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (usuario_id, fase_numero, modo) DO UPDATE
                SET tentativas_usadas = LEAST(progresso.tentativas_usadas, EXCLUDED.tentativas_usadas)
                """;

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, usuarioId);
            comando.setInt(2, faseNumero);
            comando.setString(3, modo.name());
            comando.setInt(4, tentativasUsadas);
            comando.executeUpdate();
        } catch (SQLException e) {
            throw new RepositorioException(
                    "não consegui registrar a vitória do usuário " + usuarioId
                            + " na fase " + faseNumero + " (" + modo + ")", e);
        }
    }

    public boolean concluiu(long usuarioId, int faseNumero, Modo modo) {
        String sql = "SELECT 1 FROM progresso WHERE usuario_id = ? AND fase_numero = ? AND modo = ?";

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, usuarioId);
            comando.setInt(2, faseNumero);
            comando.setString(3, modo.name());

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            throw new RepositorioException("não consegui consultar o progresso do usuário " + usuarioId, e);
        }
    }

    /** Vitórias do usuário, em ordem de fase e modo. */
    public List<Progresso> listarDoUsuario(long usuarioId) {
        String sql = """
                SELECT usuario_id, fase_numero, modo, tentativas_usadas, concluido_em
                FROM progresso
                WHERE usuario_id = ?
                ORDER BY fase_numero, modo
                """;

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, usuarioId);

            try (ResultSet resultado = comando.executeQuery()) {
                List<Progresso> progressos = new ArrayList<>();
                while (resultado.next()) {
                    progressos.add(new Progresso(
                            resultado.getLong("usuario_id"),
                            resultado.getInt("fase_numero"),
                            Modo.valueOf(resultado.getString("modo")),
                            resultado.getInt("tentativas_usadas"),
                            resultado.getObject("concluido_em", OffsetDateTime.class).toInstant()));
                }
                return progressos;
            }
        } catch (SQLException e) {
            throw new RepositorioException("não consegui listar o progresso do usuário " + usuarioId, e);
        }
    }

    public long contarVitorias(long usuarioId) {
        String sql = "SELECT count(*) FROM progresso WHERE usuario_id = ?";

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, usuarioId);

            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getLong(1);
            }
        } catch (SQLException e) {
            throw new RepositorioException("não consegui contar as vitórias do usuário " + usuarioId, e);
        }
    }
}
