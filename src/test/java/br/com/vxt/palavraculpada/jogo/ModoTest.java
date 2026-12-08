package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModoTest {

    @Test
    @DisplayName("converte o slug da URL, ignorando caixa e espaços")
    void deSlug() {
        assertEquals(Optional.of(Modo.FACIL), Modo.deSlug("facil"));
        assertEquals(Optional.of(Modo.FACIL), Modo.deSlug("  FACIL "));
        assertEquals(Optional.of(Modo.MEDIO), Modo.deSlug("Medio"));
        assertEquals(Optional.of(Modo.DIFICIL), Modo.deSlug("dificil"));
    }

    @Test
    @DisplayName("slug desconhecido vira vazio")
    void deSlugInvalido() {
        assertTrue(Modo.deSlug(null).isEmpty());
        assertTrue(Modo.deSlug("").isEmpty());
        assertTrue(Modo.deSlug("impossivel").isEmpty());
    }

    @Test
    @DisplayName("cada modo tem palavras e tentativas próprias")
    void palavrasETentativas() {
        assertEquals(1, Modo.FACIL.getPalavras());
        assertEquals(6, Modo.FACIL.getTentativas());
        assertEquals(2, Modo.MEDIO.getPalavras());
        assertEquals(7, Modo.MEDIO.getTentativas());
        assertEquals(4, Modo.DIFICIL.getPalavras());
        assertEquals(9, Modo.DIFICIL.getTentativas());
    }
}
