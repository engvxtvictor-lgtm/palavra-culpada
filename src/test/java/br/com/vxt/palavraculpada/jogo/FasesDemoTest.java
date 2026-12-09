package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FasesDemoTest {

    private static final CatalogoFases CATALOGO = FasesDemo.instancia();
    private static final Dicionario DICIONARIO = Dicionario.doClasspath();

    @Test
    @DisplayName("o mapa provisório tem as 101 fases em ordem")
    void listaAs101Fases() {
        List<FaseResumo> fases = CATALOGO.listar();

        assertEquals(101, fases.size());
        assertEquals(0, fases.getFirst().numero());
        assertEquals(100, fases.getLast().numero());
        for (int i = 0; i < fases.size(); i++) {
            assertEquals(i, fases.get(i).numero(), "fase fora de ordem");
            assertFalse(fases.get(i).titulo().isBlank());
        }
    }

    @Test
    @DisplayName("cada ato tem 25 fases e o tutorial fica sozinho")
    void distribuiPorAto() {
        Map<Integer, Long> porAto = CATALOGO.listar().stream()
                .collect(Collectors.groupingBy(FaseResumo::ato, Collectors.counting()));

        assertEquals(1L, porAto.get(0));
        assertEquals(25L, porAto.get(1));
        assertEquals(25L, porAto.get(2));
        assertEquals(25L, porAto.get(3));
        assertEquals(25L, porAto.get(4));
    }

    @Test
    @DisplayName("o tutorial existe, tem quatro pistas válidas e respostas distintas")
    void tutorialTemConteudoValido() {
        Fase tutorial = CATALOGO.buscar(0).orElseThrow();

        assertEquals("Caderno de campo", tutorial.titulo());
        assertEquals(4, tutorial.pistas().size());
        assertEquals(4, tutorial.pistas().stream().map(Pista::resposta).distinct().count());
        for (Pista pista : tutorial.pistas()) {
            assertTrue(DICIONARIO.contem(pista.resposta()),
                    "resposta fora do dicionário: " + pista.resposta());
        }
    }

    @Test
    @DisplayName("só a fase 1 e o tutorial têm conteúdo antes da etapa 9")
    void conteudoProvisorio() {
        assertTrue(CATALOGO.temConteudo(0));
        assertTrue(CATALOGO.temConteudo(1));
        assertFalse(CATALOGO.temConteudo(2));
        assertEquals(Optional.empty(), CATALOGO.buscar(2));
    }
}
