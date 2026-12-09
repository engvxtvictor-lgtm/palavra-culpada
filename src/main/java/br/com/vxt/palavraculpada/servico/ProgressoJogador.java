package br.com.vxt.palavraculpada.servico;

import br.com.vxt.palavraculpada.jogo.ConsultaProgresso;
import br.com.vxt.palavraculpada.jogo.Modo;

/**
 * Progresso do jogador que está jogando agora.
 *
 * <p>O mesmo contrato serve para quem está logado (progresso no PostgreSQL) e
 * para o visitante (progresso só na sessão). O jogo nunca pergunta de onde vem:
 * só consulta o que já foi vencido e registra a vitória.</p>
 */
public interface ProgressoJogador extends ConsultaProgresso {

    /** Melhor número de tentativas no modo, ou {@code 0} se ainda não venceu. */
    int tentativas(int fase, Modo modo);

    /** Registra a vitória, mantendo o melhor resultado. */
    void registrarVitoria(int fase, Modo modo, int tentativas);

    /** Quantos modos o jogador já concluiu (máximo de 303). */
    long totalVitorias();
}
