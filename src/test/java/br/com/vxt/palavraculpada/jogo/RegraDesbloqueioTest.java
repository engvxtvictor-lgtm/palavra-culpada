package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Regras de liberação de fases e modos (D16, RF-10, RF-11 e RF-14). */
class RegraDesbloqueioTest {

    private static final ConsultaProgresso SEM_PROGRESSO = (fase, modo) -> false;

    @Test
    @DisplayName("fase 0 libera os três modos sem progresso nenhum")
    void tutorialLiberaTresModos() {
        for (Modo modo : Modo.values()) {
            assertTrue(RegraDesbloqueio.modoLiberado(0, modo, SEM_PROGRESSO),
                    "tutorial bloqueou " + modo);
            assertEquals(StatusModo.LIBERADO, RegraDesbloqueio.status(0, modo, SEM_PROGRESSO));
        }
        assertTrue(RegraDesbloqueio.faseLiberada(0, SEM_PROGRESSO));
    }

    @Test
    @DisplayName("fase 1 nasce liberada, mas só o Fácil começa aberto")
    void faseUmComecaNoFacil() {
        assertTrue(RegraDesbloqueio.faseLiberada(1, SEM_PROGRESSO));
        assertTrue(RegraDesbloqueio.modoLiberado(1, Modo.FACIL, SEM_PROGRESSO));
        assertFalse(RegraDesbloqueio.modoLiberado(1, Modo.MEDIO, SEM_PROGRESSO));
        assertFalse(RegraDesbloqueio.modoLiberado(1, Modo.DIFICIL, SEM_PROGRESSO));
    }

    @Test
    @DisplayName("a fase seguinte só abre depois dos três modos da anterior (D16)")
    void faseSeguinteExigeTresModos() {
        ConsultaProgresso doisModos = progresso(Map.of(
                1, Set.of(Modo.FACIL, Modo.MEDIO)));

        assertFalse(RegraDesbloqueio.faseLiberada(2, doisModos), "abriu sem o Difícil");
        assertFalse(RegraDesbloqueio.modoLiberado(2, Modo.FACIL, doisModos));

        ConsultaProgresso tresModos = progresso(Map.of(
                1, Set.of(Modo.FACIL, Modo.MEDIO, Modo.DIFICIL)));

        assertTrue(RegraDesbloqueio.faseLiberada(2, tresModos));
        assertTrue(RegraDesbloqueio.modoLiberado(2, Modo.FACIL, tresModos));
        assertFalse(RegraDesbloqueio.modoLiberado(2, Modo.MEDIO, tresModos),
                "o Médio da fase 2 abriu sem o Fácil da fase 2");
    }

    @Test
    @DisplayName("dentro da fase, Médio exige Fácil e Difícil exige Médio")
    void modosEmCadeia() {
        ConsultaProgresso soFacil = progresso(Map.of(1, Set.of(Modo.FACIL)));

        assertTrue(RegraDesbloqueio.modoLiberado(1, Modo.MEDIO, soFacil));
        assertFalse(RegraDesbloqueio.modoLiberado(1, Modo.DIFICIL, soFacil));

        ConsultaProgresso facilEMedio = progresso(Map.of(1, Set.of(Modo.FACIL, Modo.MEDIO)));

        assertTrue(RegraDesbloqueio.modoLiberado(1, Modo.DIFICIL, facilEMedio));
    }

    @Test
    @DisplayName("modo concluído continua jogável e aparece como concluído")
    void modoConcluidoContinuaJogavel() {
        ConsultaProgresso concluido = progresso(Map.of(5, Set.of(Modo.DIFICIL)));

        assertFalse(RegraDesbloqueio.faseLiberada(5, concluido));
        assertTrue(RegraDesbloqueio.podeJogar(5, Modo.DIFICIL, concluido),
                "não deixou rejogar um modo já concluído");
        assertEquals(StatusModo.CONCLUIDO, RegraDesbloqueio.status(5, Modo.DIFICIL, concluido));
    }

    @Test
    @DisplayName("status do mapa distingue bloqueado, liberado e concluído")
    void statusDoMapa() {
        ConsultaProgresso progresso = progresso(Map.of(1, Set.of(Modo.FACIL)));

        assertEquals(StatusModo.CONCLUIDO, RegraDesbloqueio.status(1, Modo.FACIL, progresso));
        assertEquals(StatusModo.LIBERADO, RegraDesbloqueio.status(1, Modo.MEDIO, progresso));
        assertEquals(StatusModo.BLOQUEADO, RegraDesbloqueio.status(1, Modo.DIFICIL, progresso));
        assertEquals(StatusModo.BLOQUEADO, RegraDesbloqueio.status(2, Modo.FACIL, progresso));
    }

    @Test
    @DisplayName("concluiuTodos exige as três vitórias da fase")
    void concluiuTodos() {
        assertFalse(RegraDesbloqueio.concluiuTodos(1, SEM_PROGRESSO));
        assertFalse(RegraDesbloqueio.concluiuTodos(1,
                progresso(Map.of(1, Set.of(Modo.FACIL, Modo.MEDIO)))));
        assertTrue(RegraDesbloqueio.concluiuTodos(1,
                progresso(Map.of(1, Set.of(Modo.FACIL, Modo.MEDIO, Modo.DIFICIL)))));
    }

    @Test
    @DisplayName("modoAnterior aponta o pré-requisito de cada modo")
    void modoAnterior() {
        assertNull(RegraDesbloqueio.modoAnterior(Modo.FACIL));
        assertEquals(Modo.FACIL, RegraDesbloqueio.modoAnterior(Modo.MEDIO));
        assertEquals(Modo.MEDIO, RegraDesbloqueio.modoAnterior(Modo.DIFICIL));
    }

    @Test
    @DisplayName("fase fora de 0–100 é rejeitada")
    void faseInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> RegraDesbloqueio.faseLiberada(-1, SEM_PROGRESSO));
        assertThrows(IllegalArgumentException.class,
                () -> RegraDesbloqueio.faseLiberada(101, SEM_PROGRESSO));
        assertThrows(IllegalArgumentException.class,
                () -> RegraDesbloqueio.modoLiberado(1, null, SEM_PROGRESSO));
    }

    private static ConsultaProgresso progresso(Map<Integer, Set<Modo>> vitorias) {
        return (fase, modo) -> vitorias.getOrDefault(fase, Set.of()).contains(modo);
    }
}
