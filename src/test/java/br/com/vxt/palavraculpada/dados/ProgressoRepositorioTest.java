package br.com.vxt.palavraculpada.dados;

import br.com.vxt.palavraculpada.jogo.Fase;
import br.com.vxt.palavraculpada.jogo.FasesDemo;
import br.com.vxt.palavraculpada.jogo.Modo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressoRepositorioTest extends TesteComBanco {

    private final UsuarioRepositorio usuarios = new UsuarioRepositorio(banco);
    private final FaseRepositorio fases = new FaseRepositorio(banco);
    private final ProgressoRepositorio progresso = new ProgressoRepositorio(banco);

    private Usuario nara;

    @BeforeEach
    void preparar() {
        nara = usuarios.criar("nara", "hash");
        Fase fase1 = FasesDemo.instancia().buscar(1).orElseThrow();
        fases.salvar(fase1);
    }

    @Test
    @DisplayName("registrar vitória e consultar por fase e modo")
    void registraEConclui() {
        progresso.registrarVitoria(nara.id(), 1, Modo.FACIL, 4);

        assertTrue(progresso.concluiu(nara.id(), 1, Modo.FACIL));
        assertFalse(progresso.concluiu(nara.id(), 1, Modo.MEDIO));
        assertEquals(1, progresso.contarVitorias(nara.id()));
    }

    @Test
    @DisplayName("jogar de novo mantém a primeira data e o melhor número de tentativas")
    void registraDeNovoMantemMelhor() {
        progresso.registrarVitoria(nara.id(), 1, Modo.FACIL, 6);
        Progresso primeiro = progresso.listarDoUsuario(nara.id()).get(0);

        progresso.registrarVitoria(nara.id(), 1, Modo.FACIL, 3);
        Progresso melhor = progresso.listarDoUsuario(nara.id()).get(0);

        assertEquals(3, melhor.tentativasUsadas());
        assertEquals(primeiro.concluidoEm(), melhor.concluidoEm(), "a data da primeira vitória mudou");
        assertEquals(1, progresso.contarVitorias(nara.id()));

        progresso.registrarVitoria(nara.id(), 1, Modo.FACIL, 5);
        assertEquals(3, progresso.listarDoUsuario(nara.id()).get(0).tentativasUsadas(),
                "um resultado pior sobrescreveu o melhor");
    }

    @Test
    @DisplayName("listar do usuário vem ordenado e não mistura contas")
    void listaPorUsuario() {
        Usuario damiao = usuarios.criar("damiao", "hash");

        progresso.registrarVitoria(nara.id(), 1, Modo.MEDIO, 5);
        progresso.registrarVitoria(nara.id(), 1, Modo.FACIL, 4);
        progresso.registrarVitoria(damiao.id(), 1, Modo.FACIL, 6);

        List<Progresso> daNara = progresso.listarDoUsuario(nara.id());
        assertEquals(List.of(Modo.FACIL, Modo.MEDIO), daNara.stream().map(Progresso::modo).toList());
        assertEquals(2, progresso.contarVitorias(nara.id()));
        assertEquals(1, progresso.contarVitorias(damiao.id()));
    }

    @Test
    @DisplayName("usuário inexistente é barrado pela chave estrangeira")
    void usuarioInexistente() {
        assertThrows(RepositorioException.class,
                () -> progresso.registrarVitoria(999, 1, Modo.FACIL, 4));
    }
}
