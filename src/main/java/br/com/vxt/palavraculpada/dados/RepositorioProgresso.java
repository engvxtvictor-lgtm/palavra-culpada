package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Modo;

import java.util.List;

/**
 * Contrato de persistência do progresso, para o app usar o PostgreSQL e os
 * testes de HTTP usarem uma implementação em memória.
 */
public interface RepositorioProgresso {

    /** Registra a vitória, mantendo a data da primeira e o menor número de tentativas. */
    void registrarVitoria(long usuarioId, int faseNumero, Modo modo, int tentativasUsadas);

    /** {@code true} se o jogador já venceu a fase no modo. */
    boolean concluiu(long usuarioId, int faseNumero, Modo modo);

    /** Vitórias do jogador, em ordem de fase e modo. */
    List<Progresso> listarDoUsuario(long usuarioId);

    /** Quantos modos o jogador já concluiu. */
    long contarVitorias(long usuarioId);
}
