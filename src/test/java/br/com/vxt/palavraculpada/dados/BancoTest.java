package br.com.vxt.palavraculpada.dados;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BancoTest extends TesteComBanco {

    @Test
    @DisplayName("a migration V1 cria as quatro tabelas do jogo")
    void migrationCriaAsTabelas() throws SQLException {
        String sql = """
                SELECT table_name
                FROM information_schema.tables
                WHERE table_schema = 'public'
                """;

        Set<String> tabelas = new HashSet<>();
        try (Connection conexao = banco.conexao();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                tabelas.add(resultado.getString("table_name"));
            }
        }

        assertTrue(tabelas.containsAll(Set.of("usuarios", "fases", "pistas", "progresso")),
                "faltou tabela; encontrei " + tabelas);
        assertTrue(tabelas.contains("flyway_schema_history"), "histórico do Flyway ausente");
    }

    @Test
    @DisplayName("rodar a migration de novo não aplica nada")
    void migrationEIdempotente() {
        assertEquals(0, banco.migrar(), "migration reaplicada sem necessidade");
    }
}
