package br.com.vxt.palavraculpada.servico;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Hash de senha com BCrypt. */
class SenhaBcryptTest {

    private final SenhaBcrypt senhas = new SenhaBcrypt(4);

    @Test
    @DisplayName("o custo de produção é 12")
    void custoPadrao() {
        assertEquals(12, SenhaBcrypt.CUSTO_PADRAO);
    }

    @Test
    @DisplayName("dois hashes da mesma senha são diferentes (salt)")
    void saltDiferente() {
        String primeiro = senhas.gerar("segredo123");
        String segundo = senhas.gerar("segredo123");

        assertNotEquals(primeiro, segundo);
        assertTrue(senhas.confere("segredo123", primeiro));
        assertTrue(senhas.confere("segredo123", segundo));
    }

    @Test
    @DisplayName("senha errada não confere")
    void senhaErrada() {
        assertFalse(senhas.confere("outra", senhas.gerar("segredo123")));
        assertFalse(senhas.confere(null, senhas.gerar("segredo123")));
    }

    @Test
    @DisplayName("hash vazio ou corrompido devolve false em vez de estourar")
    void hashInvalido() {
        assertFalse(senhas.confere("segredo123", ""));
        assertFalse(senhas.confere("segredo123", null));
        assertFalse(senhas.confere("segredo123", "não é um hash"));
    }

    @Test
    @DisplayName("custo fora da faixa é recusado")
    void custoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new SenhaBcrypt(3));
        assertThrows(IllegalArgumentException.class, () -> new SenhaBcrypt(17));
    }
}
