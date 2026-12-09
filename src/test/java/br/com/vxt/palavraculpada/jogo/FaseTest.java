package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FaseTest {

    private static final Dicionario DICIONARIO = Dicionario.doClasspath();

    @Test
    @DisplayName("a fase de demonstração tem 4 pistas com respostas no dicionário")
    void faseDemoETodaValida() {
        Fase fase = FasesDemo.instancia().buscar(1).orElseThrow();

        assertEquals(1, fase.numero());
        assertEquals(4, fase.pistas().size());
        for (Pista pista : fase.pistas()) {
            assertTrue(DICIONARIO.contem(pista.resposta()),
                    "resposta fora do dicionário: " + pista.resposta());
        }
    }

    @Test
    @DisplayName("cada modo pega o prefixo de pistas correspondente")
    void pistasDoModo() {
        Fase fase = FasesDemo.instancia().buscar(1).orElseThrow();

        assertEquals(1, fase.pistasDoModo(Modo.FACIL).size());
        assertEquals(2, fase.pistasDoModo(Modo.MEDIO).size());
        assertEquals(4, fase.pistasDoModo(Modo.DIFICIL).size());
        assertEquals("CARTA", fase.pistasDoModo(Modo.FACIL).get(0).resposta());
    }

    @Test
    @DisplayName("fase exige exatamente quatro pistas")
    void exigeQuatroPistas() {
        List<Pista> tres = List.of(
                new Pista("a", "CARTA"),
                new Pista("b", "PAVOR"),
                new Pista("c", "ACUDE"));

        assertThrows(IllegalArgumentException.class,
                () -> new Fase(2, "Teste", "Narrativa", tres));
        assertThrows(IllegalArgumentException.class,
                () -> new Fase(2, "Teste", "Narrativa", List.of()));
    }

    @Test
    @DisplayName("fase rejeita resposta repetida")
    void rejeitaRespostaRepetida() {
        List<Pista> repetidas = List.of(
                new Pista("a", "CARTA"),
                new Pista("b", "carta"),
                new Pista("c", "ACUDE"),
                new Pista("d", "PRECO"));

        assertThrows(IllegalArgumentException.class,
                () -> new Fase(2, "Teste", "Narrativa", repetidas));
    }

    @Test
    @DisplayName("fase rejeita resposta com tamanho diferente de 5")
    void rejeitaTamanhoErrado() {
        List<Pista> erradas = List.of(
                new Pista("a", "CARTA"),
                new Pista("b", "PAVOR"),
                new Pista("c", "ACUDE"),
                new Pista("d", "PRECOS"));

        assertThrows(IllegalArgumentException.class,
                () -> new Fase(2, "Teste", "Narrativa", erradas));
    }

    @Test
    @DisplayName("fase rejeita título, narrativa ou pista vazios")
    void rejeitaTextosVazios() {
        List<Pista> pistas = List.of(
                new Pista("a", "CARTA"),
                new Pista("b", "PAVOR"),
                new Pista("c", "ACUDE"),
                new Pista("d", "PRECO"));

        assertThrows(IllegalArgumentException.class, () -> new Fase(2, " ", "Narrativa", pistas));
        assertThrows(IllegalArgumentException.class, () -> new Fase(2, "Teste", " ", pistas));
        assertThrows(IllegalArgumentException.class, () -> new Pista(" ", "CARTA"));
        assertThrows(IllegalArgumentException.class, () -> new Pista("a", " "));
    }
}
