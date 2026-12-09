package br.com.vxt.palavraculpada.servico;

import br.com.vxt.palavraculpada.jogo.Modo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressoEmMemoriaTest {

    private final ProgressoEmMemoria progresso = new ProgressoEmMemoria();

    @Test
    @DisplayName("começa vazio")
    void comecaVazio() {
        assertFalse(progresso.concluiu(1, Modo.FACIL));
        assertEquals(0, progresso.tentativas(1, Modo.FACIL));
        assertEquals(0, progresso.totalVitorias());
    }

    @Test
    @DisplayName("registrar vitória marca o modo e guarda as tentativas")
    void registraVitoria() {
        progresso.registrarVitoria(1, Modo.FACIL, 3);

        assertTrue(progresso.concluiu(1, Modo.FACIL));
        assertEquals(3, progresso.tentativas(1, Modo.FACIL));
        assertEquals(1, progresso.totalVitorias());
        assertFalse(progresso.concluiu(1, Modo.MEDIO));
    }

    @Test
    @DisplayName("rejogar mantém o melhor número de tentativas")
    void mantemMelhorResultado() {
        progresso.registrarVitoria(1, Modo.FACIL, 4);
        progresso.registrarVitoria(1, Modo.FACIL, 6);
        assertEquals(4, progresso.tentativas(1, Modo.FACIL), "piorou o resultado");

        progresso.registrarVitoria(1, Modo.FACIL, 2);
        assertEquals(2, progresso.tentativas(1, Modo.FACIL), "não melhorou o resultado");
        assertEquals(1, progresso.totalVitorias(), "contou a mesma vitória duas vezes");
    }

    @Test
    @DisplayName("total soma fases e modos diferentes")
    void totalPorFaseEModo() {
        progresso.registrarVitoria(0, Modo.FACIL, 1);
        progresso.registrarVitoria(0, Modo.MEDIO, 2);
        progresso.registrarVitoria(0, Modo.DIFICIL, 3);
        progresso.registrarVitoria(1, Modo.FACIL, 4);

        assertEquals(4, progresso.totalVitorias());
    }

    @Test
    @DisplayName("rejeita modo nulo, fase negativa e tentativas inválidas")
    void validaEntrada() {
        assertThrows(IllegalArgumentException.class,
                () -> progresso.registrarVitoria(-1, Modo.FACIL, 1));
        assertThrows(IllegalArgumentException.class,
                () -> progresso.registrarVitoria(1, null, 1));
        assertThrows(IllegalArgumentException.class,
                () -> progresso.registrarVitoria(1, Modo.FACIL, 0));
    }
}
