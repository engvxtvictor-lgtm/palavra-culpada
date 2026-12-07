package br.com.vxt.palavraculpada.jogo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static br.com.vxt.palavraculpada.jogo.Cor.AUSENTE;
import static br.com.vxt.palavraculpada.jogo.Cor.CERTA;
import static br.com.vxt.palavraculpada.jogo.Cor.PRESENTE;

class AvaliadorTest {

    @Test
    @DisplayName("acerto total marca todas as letras como CERTA")
    void acertoTotal() {
        assertEquals(List.of(CERTA, CERTA, CERTA, CERTA, CERTA),
                Avaliador.avaliar("AMIGO", "AMIGO"));
    }

    @Test
    @DisplayName("nenhuma letra em comum marca todas como AUSENTE")
    void nenhumaLetraEmComum() {
        assertEquals(List.of(AUSENTE, AUSENTE, AUSENTE, AUSENTE, AUSENTE),
                Avaliador.avaliar("PEDRA", "MUITO"));
    }

    @Test
    @DisplayName("letras presentes em outra posição ficam PRESENTE; a ocorrência extra fica AUSENTE")
    void letrasEmOutraPosicao() {
        // Resposta AMIGO tem um único A; o chute MAGOA usa dois.
        assertEquals(List.of(PRESENTE, PRESENTE, PRESENTE, PRESENTE, AUSENTE),
                Avaliador.avaliar("MAGOA", "AMIGO"));
    }

    @Test
    @DisplayName("mistura de verdes e uma sobra consumida no fim")
    void misturaDeVerdesESobra() {
        assertEquals(List.of(CERTA, CERTA, CERTA, CERTA, AUSENTE),
                Avaliador.avaliar("AMIGA", "AMIGO"));
    }

    @Test
    @DisplayName("verde consome a ocorrência única: os outros A ficam AUSENTE")
    void verdeConsomeOcorrenciaUnica() {
        // ABRIR tem um único A, na posição 1. O chute ARARA tem A em 1, 3 e 5.
        assertEquals(List.of(CERTA, PRESENTE, AUSENTE, PRESENTE, AUSENTE),
                Avaliador.avaliar("ARARA", "ABRIR"));
    }

    @Test
    @DisplayName("três ocorrências na resposta, cinco no chute: só as posições verdes recebem CERTA")
    void repetidasComVerdes() {
        assertEquals(List.of(CERTA, AUSENTE, CERTA, AUSENTE, CERTA),
                Avaliador.avaliar("AAAAA", "ARARA"));
    }

    @Test
    @DisplayName("amarelo consome a sobra: segunda ocorrência pode virar AUSENTE")
    void amareloConsomeSobra() {
        // CARRO tem O só na posição 5; o chute COROA usa O em 2 e 4.
        assertEquals(List.of(CERTA, PRESENTE, CERTA, AUSENTE, PRESENTE),
                Avaliador.avaliar("COROA", "CARRO"));
    }

    @Test
    @DisplayName("normaliza chute e resposta antes de comparar")
    void normalizaAsEntradas() {
        assertEquals(List.of(CERTA, CERTA, CERTA, CERTA, CERTA),
                Avaliador.avaliar("acoes", "AÇÕES"));
        assertEquals(List.of(CERTA, CERTA, CERTA, CERTA, CERTA),
                Avaliador.avaliar("  AMIGO ", "amigo"));
    }

    @Test
    @DisplayName("devolve uma cor por letra do chute")
    void tamanhoDoResultado() {
        assertEquals(5, Avaliador.avaliar("PEDRA", "MUITO").size());
    }

    @Test
    @DisplayName("rejeita palavras de tamanhos diferentes")
    void rejeitaTamanhosDiferentes() {
        assertThrows(IllegalArgumentException.class, () -> Avaliador.avaliar("AMIGO", "AMIG"));
    }

    @Test
    @DisplayName("rejeita caractere não alfabético")
    void rejeitaNaoLetra() {
        assertThrows(IllegalArgumentException.class, () -> Avaliador.avaliar("AM1GO", "AMIGO"));
    }

    @Test
    @DisplayName("rejeita chute vazio ou só com espaços")
    void rejeitaVazio() {
        assertThrows(IllegalArgumentException.class, () -> Avaliador.avaliar("", "AMIGO"));
        assertThrows(IllegalArgumentException.class, () -> Avaliador.avaliar("   ", "AMIGO"));
    }

    @Test
    @DisplayName("rejeita null")
    void rejeitaNulo() {
        assertThrows(IllegalArgumentException.class, () -> Avaliador.avaliar(null, "AMIGO"));
        assertThrows(IllegalArgumentException.class, () -> Avaliador.avaliar("AMIGO", null));
    }

    @Test
    @DisplayName("a lista de cores é imutável")
    void listaImutavel() {
        List<Cor> resultado = Avaliador.avaliar("AMIGO", "AMIGO");
        assertThrows(UnsupportedOperationException.class, () -> resultado.add(AUSENTE));
    }
}
