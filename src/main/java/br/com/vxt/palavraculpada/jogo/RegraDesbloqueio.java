package br.com.vxt.palavraculpada.jogo;

/**
 * Regras de liberação de fases e modos.
 *
 * <p>Decisão D16: a fase seguinte só abre depois de o jogador vencer os
 * <strong>três modos</strong> da fase atual. A fase 0 (tutorial) é exceção e
 * nasce com os três modos liberados; a fase 1 está sempre disponível para quem
 * ainda não tem progresso (RF-14).</p>
 *
 * <p>Dentro de uma fase comum, o Fácil é o primeiro modo; o Médio exige vitória
 * no Fácil e o Difícil exige vitória no Médio (RF-10). Modos já concluídos
 * continuam jogáveis mesmo que a fase esteja travada por alguma inconsistência.</p>
 */
public final class RegraDesbloqueio {

    public static final int TUTORIAL = 0;
    public static final int PRIMEIRA_FASE = 1;
    public static final int ULTIMA_FASE = 100;
    public static final int TOTAL_FASES = 101;
    public static final int TOTAL_MODOS = TOTAL_FASES * 3;

    private RegraDesbloqueio() {
        // classe utilitária
    }

    /** {@code true} quando a fase já pode ser aberta. */
    public static boolean faseLiberada(int fase, ConsultaProgresso progresso) {
        validarFase(fase);
        if (fase <= PRIMEIRA_FASE) {
            return true;
        }
        return concluiuTodos(fase - 1, progresso);
    }

    /** {@code true} quando o modo da fase já pode ser jogado. */
    public static boolean modoLiberado(int fase, Modo modo, ConsultaProgresso progresso) {
        validarFase(fase);
        if (modo == null) {
            throw new IllegalArgumentException("modo não pode ser nulo");
        }
        if (!faseLiberada(fase, progresso)) {
            return false;
        }
        if (fase == TUTORIAL) {
            return true;
        }
        return switch (modo) {
            case FACIL -> true;
            case MEDIO -> progresso.concluiu(fase, Modo.FACIL);
            case DIFICIL -> progresso.concluiu(fase, Modo.MEDIO);
        };
    }

    /**
     * {@code true} quando a rota da fase/modo pode ser aberta.
     *
     * <p>Um modo concluído continua acessível para rejogar, mesmo que a fase
     * esteja travada (RF-10).</p>
     */
    public static boolean podeJogar(int fase, Modo modo, ConsultaProgresso progresso) {
        return progresso.concluiu(fase, modo) || modoLiberado(fase, modo, progresso);
    }

    /** Estado do modo para o mapa. */
    public static StatusModo status(int fase, Modo modo, ConsultaProgresso progresso) {
        if (progresso.concluiu(fase, modo)) {
            return StatusModo.CONCLUIDO;
        }
        return modoLiberado(fase, modo, progresso) ? StatusModo.LIBERADO : StatusModo.BLOQUEADO;
    }

    /** {@code true} quando os três modos da fase foram vencidos. */
    public static boolean concluiuTodos(int fase, ConsultaProgresso progresso) {
        validarFase(fase);
        return progresso.concluiu(fase, Modo.FACIL)
                && progresso.concluiu(fase, Modo.MEDIO)
                && progresso.concluiu(fase, Modo.DIFICIL);
    }

    /**
     * Modo anterior na ordem de dificuldade, ou {@code null} para o Fácil.
     * Usado na tela de bloqueio para apontar o que falta vencer.
     */
    public static Modo modoAnterior(Modo modo) {
        return switch (modo) {
            case FACIL -> null;
            case MEDIO -> Modo.FACIL;
            case DIFICIL -> Modo.MEDIO;
        };
    }

    private static void validarFase(int fase) {
        if (fase < TUTORIAL || fase > ULTIMA_FASE) {
            throw new IllegalArgumentException("fase fora de 0–100: " + fase);
        }
    }
}
