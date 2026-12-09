package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartidaTest {

    private static final Dicionario DICIONARIO = Dicionario.doClasspath();
    private static final Fase FASE_1 = FasesDemo.instancia().buscar(1).orElseThrow();

    @Test
    @DisplayName("Fácil abre um tabuleiro e seis tentativas")
    void facilTemUmTabuleiro() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);

        assertEquals(1, partida.getTabuleiros().size());
        assertEquals(6, partida.getLimiteTentativas());
        assertEquals(6, partida.getTentativasRestantes());
        assertEquals(0, partida.getTentativasUsadas());
        assertFalse(partida.isTerminada());
        assertTrue(partida.getRevelacoes().isEmpty());
        assertTrue(partida.getTabuleiros().get(0).getPista().contains("Chegou sem remetente"));
    }

    @Test
    @DisplayName("Médio abre dois tabuleiros e sete tentativas")
    void medioTemDoisTabuleiros() {
        Partida partida = Partida.iniciar(FASE_1, Modo.MEDIO);

        assertEquals(2, partida.getTabuleiros().size());
        assertEquals(7, partida.getLimiteTentativas());
    }

    @Test
    @DisplayName("Difícil abre quatro tabuleiros e nove tentativas")
    void dificilTemQuatroTabuleiros() {
        Partida partida = Partida.iniciar(FASE_1, Modo.DIFICIL);

        assertEquals(4, partida.getTabuleiros().size());
        assertEquals(9, partida.getLimiteTentativas());
    }

    @Test
    @DisplayName("chute inválido não consome tentativa nem escreve linha")
    void chuteInvalidoNaoConsome() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);

        assertInvalido(ErroChute.VAZIO, partida.jogar("   ", DICIONARIO));
        assertInvalido(ErroChute.TAMANHO, partida.jogar("AMIG", DICIONARIO));
        assertInvalido(ErroChute.NAO_ALFABETICO, partida.jogar("AM1GO", DICIONARIO));
        assertInvalido(ErroChute.FORA_DO_DICIONARIO, partida.jogar("XKCDE", DICIONARIO));

        assertEquals(0, partida.getTentativasUsadas());
        assertEquals(6, partida.getTentativasRestantes());
        assertTrue(partida.getTabuleiros().get(0).getLinhas().isEmpty());
    }

    @Test
    @DisplayName("chute válido consome uma tentativa e escreve uma linha")
    void chuteValidoConsome() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);

        ResultadoChute.Aceito aceito = assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("PEDRA", DICIONARIO));

        assertEquals(1, partida.getTentativasUsadas());
        assertEquals(5, partida.getTentativasRestantes());
        assertEquals(1, partida.getTabuleiros().get(0).getLinhas().size());
        assertTrue(aceito.resolvidasAgora().isEmpty());
        assertFalse(aceito.vitoria());
        assertFalse(aceito.derrota());
        assertFalse(partida.isTerminada());
    }

    @Test
    @DisplayName("acertar a única palavra do Fácil encerra a partida em vitória")
    void vitoriaNoFacil() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);

        ResultadoChute.Aceito aceito = assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("CARTA", DICIONARIO));

        assertTrue(aceito.vitoria());
        assertFalse(aceito.derrota());
        assertEquals(1, aceito.resolvidasAgora().size());
        assertEquals("CARTA", aceito.resolvidasAgora().get(0).resposta());
        assertTrue(partida.isVitoria());
        assertTrue(partida.isTerminada());
        assertEquals(1, partida.getTentativasUsadas());

        List<Cor> cores = partida.getTabuleiros().get(0).getLinhas().get(0).cores();
        assertEquals(List.of(Cor.CERTA, Cor.CERTA, Cor.CERTA, Cor.CERTA, Cor.CERTA), cores);

        assertEquals(1, partida.getRevelacoes().size());
        assertEquals("CARTA", partida.getRevelacoes().get(0).resposta());
    }

    @Test
    @DisplayName("no Médio, acertar as duas palavras encerra em vitória")
    void vitoriaNoMedio() {
        Partida partida = Partida.iniciar(FASE_1, Modo.MEDIO);

        assertFalse(assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("CARTA", DICIONARIO)).vitoria());
        ResultadoChute.Aceito segunda = assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("PAVOR", DICIONARIO));

        assertTrue(segunda.vitoria());
        assertTrue(partida.isVitoria());
        assertEquals(2, partida.getTentativasUsadas());
        assertEquals(2, partida.getRevelacoes().size());
        assertEquals("PAVOR", partida.getRevelacoes().get(1).resposta());
    }

    @Test
    @DisplayName("no Difícil, acertar uma palavra não encerra a partida")
    void dificilResolveUmTabuleiroPorVez() {
        Partida partida = Partida.iniciar(FASE_1, Modo.DIFICIL);

        ResultadoChute.Aceito aceito = assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("CARTA", DICIONARIO));

        assertEquals(1, aceito.resolvidasAgora().size());
        assertFalse(aceito.vitoria());
        assertTrue(partida.getTabuleiros().get(0).isResolvida());
        assertFalse(partida.getTabuleiros().get(1).isResolvida());
        assertFalse(partida.isTerminada());

        // O chute seguinte só avalia os tabuleiros ainda abertos.
        partida.jogar("PEDRA", DICIONARIO);
        assertEquals(1, partida.getTabuleiros().get(0).getLinhas().size());
        assertEquals(2, partida.getTabuleiros().get(1).getLinhas().size());
        assertEquals(2, partida.getTabuleiros().get(2).getLinhas().size());
        assertEquals(2, partida.getTabuleiros().get(3).getLinhas().size());
    }

    @Test
    @DisplayName("acertar palavra acentuada digitando sem acento")
    void acertaPalavraAcentuada() {
        Partida partida = Partida.iniciar(FASE_1, Modo.DIFICIL);

        ResultadoChute.Aceito aceito = assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("ACUDE", DICIONARIO));

        assertEquals(1, aceito.resolvidasAgora().size());
        assertEquals("AÇUDE", aceito.resolvidasAgora().get(0).resposta());
        assertTrue(partida.getTabuleiros().get(2).isResolvida());
    }

    @Test
    @DisplayName("repetir chute é permitido e consome tentativa")
    void chuteRepetidoConsome() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);

        partida.jogar("PEDRA", DICIONARIO);
        partida.jogar("PEDRA", DICIONARIO);

        assertEquals(2, partida.getTentativasUsadas());
        assertEquals(2, partida.getTabuleiros().get(0).getLinhas().size());
    }

    @Test
    @DisplayName("esgotar as tentativas sem acertar dá derrota")
    void derrotaAoEsgotarTentativas() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);

        for (String chute : List.of("PEDRA", "LIVRO", "TEMPO", "NOITE", "BANHO")) {
            partida.jogar(chute, DICIONARIO);
            assertFalse(partida.isTerminada(), "encerrou cedo com o chute " + chute);
        }

        ResultadoChute.Aceito ultimo = assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("MUITO", DICIONARIO));

        assertFalse(ultimo.vitoria());
        assertTrue(ultimo.derrota());
        assertTrue(partida.isDerrota());
        assertTrue(partida.isTerminada());
        assertEquals(0, partida.getTentativasRestantes());
        assertFalse(partida.getRevelacoes().isEmpty());
    }

    @Test
    @DisplayName("acertar na última tentativa ainda é vitória")
    void vitoriaNaUltimaTentativa() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);

        for (String chute : List.of("PEDRA", "LIVRO", "TEMPO", "NOITE", "BANHO")) {
            partida.jogar(chute, DICIONARIO);
        }

        ResultadoChute.Aceito ultimo = assertInstanceOf(ResultadoChute.Aceito.class,
                partida.jogar("CARTA", DICIONARIO));

        assertTrue(ultimo.vitoria());
        assertFalse(ultimo.derrota());
        assertTrue(partida.isVitoria());
        assertEquals(6, partida.getTentativasUsadas());
    }

    @Test
    @DisplayName("partida terminada recusa novos chutes")
    void partidaTerminadaRecusaChute() {
        Partida partida = Partida.iniciar(FASE_1, Modo.FACIL);
        partida.jogar("CARTA", DICIONARIO);

        assertThrows(IllegalStateException.class, () -> partida.jogar("PEDRA", DICIONARIO));
    }

    @Test
    @DisplayName("revelações só aparecem depois do fim")
    void revelacoesSoDepoisDoFim() {
        Partida partida = Partida.iniciar(FASE_1, Modo.DIFICIL);

        assertTrue(partida.getRevelacoes().isEmpty());
        partida.jogar("PEDRA", DICIONARIO);
        assertTrue(partida.getRevelacoes().isEmpty());

        for (int i = 0; i < 8; i++) {
            partida.jogar("LIVRO", DICIONARIO);
        }

        assertTrue(partida.isTerminada());
        assertEquals(4, partida.getRevelacoes().size());
        assertEquals("CARTA", partida.getRevelacoes().get(0).resposta());
        assertEquals("PREÇO", partida.getRevelacoes().get(3).resposta());
    }

    @Test
    @DisplayName("a chave da sessão junta fase e modo")
    void chaveJuntaFaseEModo() {
        assertEquals("1:facil", Partida.chave(1, Modo.FACIL));
        assertEquals("12:dificil", Partida.chave(12, Modo.DIFICIL));
    }

    private static void assertInvalido(ErroChute esperado, ResultadoChute resultado) {
        ResultadoChute.Invalido invalido = assertInstanceOf(ResultadoChute.Invalido.class, resultado);
        assertEquals(esperado, invalido.motivo());
    }
}
