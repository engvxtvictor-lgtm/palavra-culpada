package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorChuteTest {

    private static final Dicionario DICIONARIO = Dicionario.doClasspath();

    @Test
    @DisplayName("aceita palavra de 5 letras que existe no dicionário")
    void aceitaChuteValido() {
        assertEquals(Optional.empty(), ValidadorChute.validar("AMIGO", DICIONARIO));
        assertEquals(Optional.empty(), ValidadorChute.validar("  AmIgO ", DICIONARIO));
    }

    @Test
    @DisplayName("aceita chute sem acento de palavra acentuada")
    void aceitaChuteNormalizado() {
        assertEquals(Optional.empty(), ValidadorChute.validar("acude", DICIONARIO));
        assertEquals(Optional.empty(), ValidadorChute.validar("AÇUDE", DICIONARIO));
    }

    @Test
    @DisplayName("recusa chute vazio")
    void recusaVazio() {
        assertEquals(Optional.of(ErroChute.VAZIO), ValidadorChute.validar(null, DICIONARIO));
        assertEquals(Optional.of(ErroChute.VAZIO), ValidadorChute.validar("", DICIONARIO));
        assertEquals(Optional.of(ErroChute.VAZIO), ValidadorChute.validar("    ", DICIONARIO));
    }

    @Test
    @DisplayName("recusa palavra com tamanho diferente de 5")
    void recusaTamanhoErrado() {
        assertEquals(Optional.of(ErroChute.TAMANHO), ValidadorChute.validar("AMIG", DICIONARIO));
        assertEquals(Optional.of(ErroChute.TAMANHO), ValidadorChute.validar("AMIGOS", DICIONARIO));
        assertEquals(Optional.of(ErroChute.TAMANHO), ValidadorChute.validar("Á É", DICIONARIO));
    }

    @Test
    @DisplayName("recusa número e símbolo mesmo com 5 caracteres")
    void recusaNaoAlfabetico() {
        assertEquals(Optional.of(ErroChute.NAO_ALFABETICO), ValidadorChute.validar("AM1GO", DICIONARIO));
        assertEquals(Optional.of(ErroChute.NAO_ALFABETICO), ValidadorChute.validar("A-BCD", DICIONARIO));
    }

    @Test
    @DisplayName("recusa palavra de 5 letras que não está no dicionário")
    void recusaForaDoDicionario() {
        assertEquals(Optional.of(ErroChute.FORA_DO_DICIONARIO),
                ValidadorChute.validar("XKCDE", DICIONARIO));
    }

    @Test
    @DisplayName("exige dicionário")
    void exigeDicionario() {
        assertThrows(NullPointerException.class, () -> ValidadorChute.validar("AMIGO", null));
    }

    @Test
    @DisplayName("todo motivo de recusa tem mensagem")
    void todoErroTemMensagem() {
        for (ErroChute erro : ErroChute.values()) {
            assertTrue(erro.mensagem() != null && !erro.mensagem().isBlank(),
                    "mensagem vazia em " + erro);
        }
    }
}
