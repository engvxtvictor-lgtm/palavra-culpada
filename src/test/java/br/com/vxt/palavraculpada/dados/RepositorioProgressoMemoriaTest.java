package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Modo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositorioProgressoMemoriaTest {

    private final RepositorioProgressoMemoria repositorio = new RepositorioProgressoMemoria();

    @Test
    @DisplayName("grava uma vitória por usuário, fase e modo")
    void gravaUmaVitoriaPorChave() {
        repositorio.registrarVitoria(1, 1, Modo.FACIL, 3);
        repositorio.registrarVitoria(1, 1, Modo.FACIL, 5);

        assertTrue(repositorio.concluiu(1, 1, Modo.FACIL));
        assertFalse(repositorio.concluiu(2, 1, Modo.FACIL));
        assertEquals(1, repositorio.contarVitorias(1));
        assertEquals(3, repositorio.listarDoUsuario(1).get(0).tentativasUsadas());
    }

    @Test
    @DisplayName("lista em ordem de fase e modo")
    void listaEmOrdem() {
        repositorio.registrarVitoria(7, 2, Modo.FACIL, 2);
        repositorio.registrarVitoria(7, 1, Modo.MEDIO, 4);
        repositorio.registrarVitoria(7, 1, Modo.FACIL, 1);
        repositorio.registrarVitoria(8, 1, Modo.FACIL, 1);

        List<Progresso> lista = repositorio.listarDoUsuario(7);

        assertEquals(List.of("1:FACIL", "1:MEDIO", "2:FACIL"),
                lista.stream().map(p -> p.faseNumero() + ":" + p.modo()).toList());
        assertEquals(3, repositorio.contarVitorias(7));
    }
}
