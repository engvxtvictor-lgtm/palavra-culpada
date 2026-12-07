package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NormalizadorTest {

    @Test
    @DisplayName("converte para maiúsculas")
    void converteParaMaiusculas() {
        assertEquals("AMIGO", Normalizador.normalizar("amigo"));
    }

    @Test
    @DisplayName("remove acentos")
    void removeAcentos() {
        assertEquals("CORACAO", Normalizador.normalizar("coração"));
        assertEquals("ATENCAO", Normalizador.normalizar("ATENÇÃO"));
        assertEquals("ACAO", Normalizador.normalizar("Ação"));
    }

    @Test
    @DisplayName("transforma cedilha em c")
    void transformaCedilha() {
        assertEquals("ACUCAR", Normalizador.normalizar("açúcar"));
        assertEquals("C", Normalizador.normalizar("Ç"));
    }

    @Test
    @DisplayName("remove espaços das pontas")
    void removeEspacosDasPontas() {
        assertEquals("CULPA", Normalizador.normalizar("  culpa  "));
    }

    @Test
    @DisplayName("é idempotente: normalizar de novo não muda o resultado")
    void ehIdempotente() {
        String umaVez = Normalizador.normalizar("  Coração ");
        assertEquals(umaVez, Normalizador.normalizar(umaVez));
    }

    @Test
    @DisplayName("texto vazio ou só com espaços vira string vazia")
    void textoVazioContinuaVazio() {
        assertEquals("", Normalizador.normalizar(""));
        assertEquals("", Normalizador.normalizar("   "));
    }

    @Test
    @DisplayName("rejeita null com IllegalArgumentException")
    void rejeitaNulo() {
        assertThrows(IllegalArgumentException.class, () -> Normalizador.normalizar(null));
    }
}
