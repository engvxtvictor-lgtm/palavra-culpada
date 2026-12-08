package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Fase;
import br.com.vxt.palavraculpada.jogo.Pista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Persistência das fases e das suas quatro pistas.
 *
 * <p>Fase e pistas são gravadas juntas, numa transação: ou entra a fase com as
 * quatro pistas, ou não entra nada. Salvar de novo o mesmo número atualiza o
 * conteúdo (útil para corrigir texto sem duplicar linha).</p>
 */
public final class FaseRepositorio {

    private final Banco banco;

    public FaseRepositorio(Banco banco) {
        this.banco = banco;
    }

    /** Cria ou atualiza a fase e as quatro pistas dela. */
    public void salvar(Fase fase) {
        // valida o número antes de abrir conexão: 0–100, com ato coerente
        Integer ato = atoDe(fase.numero());

        try (Connection conexao = banco.conexao()) {
            boolean automatico = conexao.getAutoCommit();
            conexao.setAutoCommit(false);

            try {
                salvarFase(conexao, fase, ato);
                apagarPistas(conexao, fase.numero());
                inserirPistas(conexao, fase);
                conexao.commit();
            } catch (SQLException | RuntimeException e) {
                conexao.rollback();
                throw e;
            } finally {
                conexao.setAutoCommit(automatico);
            }
        } catch (SQLException e) {
            throw new RepositorioException("não consegui salvar a fase " + fase.numero(), e);
        }
    }

    public Optional<Fase> buscarPorNumero(int numero) {
        String sql = """
                SELECT f.numero, f.titulo, f.narrativa, p.ordem, p.texto, p.palavra
                FROM fases f
                JOIN pistas p ON p.fase_numero = f.numero
                WHERE f.numero = ?
                ORDER BY p.ordem
                """;

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, numero);

            try (ResultSet resultado = comando.executeQuery()) {
                if (!resultado.next()) {
                    return Optional.empty();
                }
                String titulo = resultado.getString("titulo");
                String narrativa = resultado.getString("narrativa");
                return Optional.of(new Fase(numero, titulo, narrativa, lerPistas(resultado)));
            }
        } catch (SQLException e) {
            throw new RepositorioException("não consegui buscar a fase " + numero, e);
        }
    }

    /** Todas as fases em ordem de número. */
    public List<Fase> listar() {
        String sql = """
                SELECT f.numero, f.titulo, f.narrativa, p.ordem, p.texto, p.palavra
                FROM fases f
                JOIN pistas p ON p.fase_numero = f.numero
                ORDER BY f.numero, p.ordem
                """;

        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            Map<Integer, String> titulos = new LinkedHashMap<>();
            Map<Integer, String> narrativas = new LinkedHashMap<>();
            Map<Integer, List<Pista>> pistas = new LinkedHashMap<>();

            while (resultado.next()) {
                int numero = resultado.getInt("numero");
                titulos.putIfAbsent(numero, resultado.getString("titulo"));
                narrativas.putIfAbsent(numero, resultado.getString("narrativa"));
                pistas.computeIfAbsent(numero, chave -> new ArrayList<>()).add(
                        new Pista(resultado.getString("texto"), resultado.getString("palavra")));
            }

            List<Fase> fases = new ArrayList<>(titulos.size());
            titulos.forEach((numero, titulo) ->
                    fases.add(new Fase(numero, titulo, narrativas.get(numero), pistas.get(numero))));
            return fases;
        } catch (SQLException e) {
            throw new RepositorioException("não consegui listar as fases", e);
        }
    }

    /** Quantas fases existem no banco. */
    public long contar() {
        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement("SELECT count(*) FROM fases");
             ResultSet resultado = comando.executeQuery()) {
            resultado.next();
            return resultado.getLong(1);
        } catch (SQLException e) {
            throw new RepositorioException("não consegui contar as fases", e);
        }
    }

    /**
     * Ato da fase: 1 a 4, em blocos de 25; {@code null} para o tutorial (fase 0),
     * que não pertence a nenhum ato (decisão D1).
     */
    static Integer atoDe(int numero) {
        if (numero == 0) {
            return null;
        }
        if (numero < 1 || numero > 100) {
            throw new IllegalArgumentException("fase fora de 0–100: " + numero);
        }
        return (numero - 1) / 25 + 1;
    }

    private static void salvarFase(Connection conexao, Fase fase, Integer ato) throws SQLException {
        String sql = """
                INSERT INTO fases (numero, ato, titulo, narrativa)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (numero) DO UPDATE
                SET ato = EXCLUDED.ato,
                    titulo = EXCLUDED.titulo,
                    narrativa = EXCLUDED.narrativa
                """;

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, fase.numero());
            if (ato == null) {
                comando.setNull(2, Types.SMALLINT);
            } else {
                comando.setInt(2, ato);
            }
            comando.setString(3, fase.titulo());
            comando.setString(4, fase.narrativa());
            comando.executeUpdate();
        }
    }

    private static void apagarPistas(Connection conexao, int numero) throws SQLException {
        try (PreparedStatement comando = conexao.prepareStatement(
                "DELETE FROM pistas WHERE fase_numero = ?")) {
            comando.setInt(1, numero);
            comando.executeUpdate();
        }
    }

    private static void inserirPistas(Connection conexao, Fase fase) throws SQLException {
        String sql = "INSERT INTO pistas (fase_numero, ordem, texto, palavra) VALUES (?, ?, ?, ?)";

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            List<Pista> pistas = fase.pistas();
            for (int i = 0; i < pistas.size(); i++) {
                comando.setInt(1, fase.numero());
                comando.setInt(2, i + 1);
                comando.setString(3, pistas.get(i).texto());
                comando.setString(4, pistas.get(i).resposta());
                comando.addBatch();
            }
            comando.executeBatch();
        }
    }

    private static List<Pista> lerPistas(ResultSet resultado) throws SQLException {
        List<Pista> pistas = new ArrayList<>(4);
        do {
            pistas.add(new Pista(resultado.getString("texto"), resultado.getString("palavra")));
        } while (resultado.next());
        return pistas;
    }
}
