package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Fase;
import br.com.vxt.palavraculpada.jogo.FasesDemo;
import br.com.vxt.palavraculpada.jogo.Pista;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FaseRepositorioTest extends TesteComBanco {

    private final FaseRepositorio repositorio = new FaseRepositorio(banco);

    @Test
    @DisplayName("salvar e buscar preserva texto, acentos e ordem das pistas")
    void idaEVolta() {
        Fase original = FasesDemo.instancia().buscar(1).orElseThrow();
        repositorio.salvar(original);

        Fase lida = repositorio.buscarPorNumero(1).orElseThrow();
        assertEquals(original, lida);
        assertEquals("AÇUDE", lida.pistas().get(2).resposta());
        assertEquals("PREÇO", lida.pistas().get(3).resposta());
    }

    @Test
    @DisplayName("salvar de novo substitui as pistas em vez de duplicar")
    void salvarDeNovoAtualiza() {
        repositorio.salvar(FasesDemo.instancia().buscar(1).orElseThrow());

        Fase corrigida = new Fase(1, "A cliente (revisada)", "Narrativa revisada.", List.of(
                new Pista("Pista nova 1", "PRECO"),
                new Pista("Pista nova 2", "ACUDE"),
                new Pista("Pista nova 3", "PAVOR"),
                new Pista("Pista nova 4", "CARTA")));
        repositorio.salvar(corrigida);

        assertEquals(1, repositorio.contar(), "criou uma fase duplicada");
        Fase lida = repositorio.buscarPorNumero(1).orElseThrow();
        assertEquals(corrigida, lida);
        assertEquals(4, lida.pistas().size());
    }

    @Test
    @DisplayName("listar devolve as fases em ordem de número")
    void listarEmOrdem() {
        Fase fase2 = new Fase(2, "A rádio", "A voz que volta.", List.of(
                new Pista("a", "PEDRA"),
                new Pista("b", "LIVRO"),
                new Pista("c", "TEMPO"),
                new Pista("d", "NOITE")));

        repositorio.salvar(fase2);
        repositorio.salvar(FasesDemo.instancia().buscar(1).orElseThrow());

        List<Fase> fases = repositorio.listar();
        assertEquals(List.of(1, 2), fases.stream().map(Fase::numero).toList());
        assertEquals(4, fases.get(0).pistas().size());
        assertEquals(4, fases.get(1).pistas().size());
    }

    @Test
    @DisplayName("fase inexistente devolve Optional vazio")
    void buscaVazia() {
        assertEquals(Optional.empty(), repositorio.buscarPorNumero(99));
    }

    @Test
    @DisplayName("fase fora de 0–100 é recusada antes de tocar no banco")
    void numeroForaDoIntervalo() {
        Fase invalida = new Fase(101, "Fora", "Não existe.", List.of(
                new Pista("a", "PEDRA"),
                new Pista("b", "LIVRO"),
                new Pista("c", "TEMPO"),
                new Pista("d", "NOITE")));

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> repositorio.salvar(invalida));
        assertTrue(erro.getMessage().contains("0–100"), erro.getMessage());
        assertEquals(0, repositorio.contar(), "nada deveria ter sido gravado");
    }

    @Test
    @DisplayName("o ato acompanha os blocos de 25 fases")
    void atoPorBloco() {
        assertNull(FaseRepositorio.atoDe(0));
        assertEquals(1, FaseRepositorio.atoDe(1));
        assertEquals(1, FaseRepositorio.atoDe(25));
        assertEquals(2, FaseRepositorio.atoDe(26));
        assertEquals(2, FaseRepositorio.atoDe(50));
        assertEquals(3, FaseRepositorio.atoDe(51));
        assertEquals(3, FaseRepositorio.atoDe(75));
        assertEquals(4, FaseRepositorio.atoDe(76));
        assertEquals(4, FaseRepositorio.atoDe(100));

        assertThrows(IllegalArgumentException.class, () -> FaseRepositorio.atoDe(101));
    }

    @Test
    @DisplayName("fase 0 é tutorial e fica sem ato")
    void tutorialSemAto() {
        Fase tutorial = new Fase(0, "Tutorial", "O caderno de campo.", List.of(
                new Pista("a", "PEDRA"),
                new Pista("b", "LIVRO"),
                new Pista("c", "TEMPO"),
                new Pista("d", "NOITE")));

        repositorio.salvar(tutorial);

        assertTrue(repositorio.buscarPorNumero(0).isPresent());
        assertEquals(1, repositorio.contar());
    }
}
