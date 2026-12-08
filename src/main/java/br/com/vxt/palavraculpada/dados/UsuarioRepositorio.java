package br.com.vxt.palavraculpada.dados;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Leituras e escritas da tabela {@code usuarios}.
 *
 * <p>O login em si é etapa 7; aqui só existe o armazenamento. O nome é gravado
 * como veio, mas o banco só aceita minúsculas (constraint da migration V1).</p>
 */
public final class UsuarioRepositorio {

    private static final String COLUNAS = "id, nome_usuario, senha_hash, criado_em";

    private final Banco banco;

    public UsuarioRepositorio(Banco banco) {
        this.banco = banco;
    }

    /** Cadastra o usuário e devolve o registro com id e data do banco. */
    public Usuario criar(String nomeUsuario, String senhaHash) {
        String sql = "INSERT INTO usuarios (nome_usuario, senha_hash) VALUES (?, ?) "
                + "RETURNING " + COLUNAS;

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nomeUsuario);
            comando.setString(2, senhaHash);

            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return ler(resultado);
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new RepositorioException("já existe um usuário com o nome " + nomeUsuario, e);
            }
            throw new RepositorioException("não consegui criar o usuário " + nomeUsuario, e);
        }
    }

    public Optional<Usuario> buscarPorNome(String nomeUsuario) {
        String sql = "SELECT " + COLUNAS + " FROM usuarios WHERE nome_usuario = ?";

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, nomeUsuario);

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? Optional.of(ler(resultado)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositorioException("não consegui buscar o usuário " + nomeUsuario, e);
        }
    }

    public Optional<Usuario> buscarPorId(long id) {
        String sql = "SELECT " + COLUNAS + " FROM usuarios WHERE id = ?";

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, id);

            try (ResultSet resultado = comando.executeQuery()) {
                return resultado.next() ? Optional.of(ler(resultado)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new RepositorioException("não consegui buscar o usuário de id " + id, e);
        }
    }

    private static Usuario ler(ResultSet resultado) throws SQLException {
        return new Usuario(
                resultado.getLong("id"),
                resultado.getString("nome_usuario"),
                resultado.getString("senha_hash"),
                resultado.getObject("criado_em", OffsetDateTime.class).toInstant());
    }
}
