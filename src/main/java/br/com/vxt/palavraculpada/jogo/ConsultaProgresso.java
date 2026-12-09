package br.com.vxt.palavraculpada.jogo;

/**
 * Consulta somente-leitura do progresso usada pelas regras de desbloqueio.
 *
 * <p>O domínio não sabe se o progresso vem do banco ou da sessão do visitante;
 * só pergunta se a fase já foi vencida naquele modo.</p>
 */
@FunctionalInterface
public interface ConsultaProgresso {

    /** {@code true} se o jogador já venceu a fase no modo indicado. */
    boolean concluiu(int fase, Modo modo);
}
