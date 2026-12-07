package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DicionarioTest {

    private static final Dicionario DICIONARIO = Dicionario.doClasspath();

    @Test
    @DisplayName("carrega a lista embutida no classpath")
    void carregaDoClasspath() {
        assertTrue(DICIONARIO.tamanho() > 5000,
                "esperava mais de 5000 palavras, veio " + DICIONARIO.tamanho());
    }

    @Test
    @DisplayName("encontra palavra comum ignorando caixa e espaços")
    void encontraIgnorandoCaixaEEspacos() {
        assertTrue(DICIONARIO.contem("AMIGO"));
        assertTrue(DICIONARIO.contem("amigo"));
        assertTrue(DICIONARIO.contem("  Amigo "));
    }

    @Test
    @DisplayName("encontra palavra acentuada pela forma normalizada")
    void encontraPalavraAcentuada() {
        assertTrue(DICIONARIO.contem("AÇUDE"));
        assertTrue(DICIONARIO.contem("açude"));
    }

    @Test
    @DisplayName("não encontra palavra inventada")
    void naoEncontraPalavraInventada() {
        assertFalse(DICIONARIO.contem("XKCDE"));
    }

    @Test
    @DisplayName("nulo, vazio e só espaços não estão no dicionário")
    void naoContemNuloOuBranco() {
        assertFalse(DICIONARIO.contem(null));
        assertFalse(DICIONARIO.contem(""));
        assertFalse(DICIONARIO.contem("   "));
    }

    @Test
    @DisplayName("todas as palavras carregadas são normalizadas e têm 5 letras")
    void listaSoTemPalavrasNormalizadas() {
        assertFalse(DICIONARIO.palavras().isEmpty());
        for (String palavra : DICIONARIO.palavras()) {
            assertEquals(5, palavra.length(), "tamanho errado em " + palavra);
            assertTrue(palavra.matches("[A-Z]+"), "forma inesperada em " + palavra);
            assertEquals(palavra, Normalizador.normalizar(palavra),
                    "palavra não normalizada: " + palavra);
        }
    }

    @Test
    @DisplayName("linhas soltas são normalizadas e duplicatas somem")
    void deLinhasNormalizaEDeduplica() {
        Dicionario dicionario = Dicionario.deLinhas(List.of("amigo", "AMIGO", "  amigo ", "açude"));

        assertEquals(2, dicionario.tamanho());
        assertTrue(dicionario.contem("AMIGO"));
        assertTrue(dicionario.contem("ACUDE"));
    }

    @Test
    @DisplayName("linhas em branco são ignoradas")
    void deLinhasIgnoraBranco() {
        Dicionario dicionario = Dicionario.deLinhas(List.of("", "   ", "amigo"));

        assertEquals(1, dicionario.tamanho());
    }

    @Test
    @DisplayName("rejeita linha com tamanho diferente de 5")
    void deLinhasRejeitaTamanhoErrado() {
        assertThrows(IllegalArgumentException.class,
                () -> Dicionario.deLinhas(List.of("AMIG")));
        assertThrows(IllegalArgumentException.class,
                () -> Dicionario.deLinhas(List.of("AMIGOS")));
    }

    @Test
    @DisplayName("rejeita linha com caractere não alfabético")
    void deLinhasRejeitaNaoLetra() {
        assertThrows(IllegalArgumentException.class,
                () -> Dicionario.deLinhas(List.of("AM1GO")));
    }

    @Test
    @DisplayName("rejeita linha nula")
    void deLinhasRejeitaNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> Dicionario.deLinhas(Arrays.asList("amigo", null)));
    }

    @Test
    @DisplayName("rejeita lista nula ou vazia")
    void deLinhasRejeitaListaVazia() {
        assertThrows(IllegalArgumentException.class, () -> Dicionario.deLinhas(null));
        assertThrows(IllegalArgumentException.class, () -> Dicionario.deLinhas(List.of()));
        assertThrows(IllegalArgumentException.class, () -> Dicionario.deLinhas(List.of("  ", "")));
    }

    @Test
    @DisplayName("a visão das palavras é somente leitura")
    void palavrasSaoImutaveis() {
        assertThrows(UnsupportedOperationException.class,
                () -> DICIONARIO.palavras().add("TESTE"));
    }
}
