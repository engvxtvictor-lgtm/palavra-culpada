package br.com.vxt.palavraculpada.dados;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioRepositorioTest extends TesteComBanco {

    private final UsuarioRepositorio repositorio = new UsuarioRepositorio(banco);

    @Test
    @DisplayName("criar devolve id e data; buscar encontra por nome e por id")
    void criaEBusca() {
        Usuario criado = repositorio.criar("nara_vidal", "hash-bcrypt");

        assertTrue(criado.id() > 0);
        assertNotNull(criado.criadoEm());
        assertEquals("nara_vidal", criado.nomeUsuario());
        assertEquals("hash-bcrypt", criado.senhaHash());

        assertEquals(Optional.of(criado), repositorio.buscarPorNome("nara_vidal"));
        assertEquals(Optional.of(criado), repositorio.buscarPorId(criado.id()));
    }

    @Test
    @DisplayName("nome repetido é recusado com mensagem em português")
    void nomeRepetido() {
        repositorio.criar("damiao", "hash-1");

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> repositorio.criar("damiao", "hash-2"));

        assertTrue(erro.getMessage().contains("já existe"), erro.getMessage());
    }

    @Test
    @DisplayName("o banco só aceita login em minúsculas")
    void nomeComMaiuscula() {
        assertThrows(RepositorioException.class, () -> repositorio.criar("Nara", "hash"));
        assertTrue(repositorio.buscarPorNome("Nara").isEmpty());
    }

    @Test
    @DisplayName("o login tem 3 a 20 caracteres; 21 é recusado")
    void limiteDeTamanhoDoNome() {
        String vinte = "a".repeat(20);
        Usuario criado = repositorio.criar(vinte, "hash");
        assertEquals(vinte, criado.nomeUsuario());

        assertThrows(RepositorioException.class, () -> repositorio.criar("b".repeat(21), "hash"));
        assertThrows(RepositorioException.class, () -> repositorio.criar("ab", "hash"));
    }

    @Test
    @DisplayName("busca sem resultado devolve Optional vazio")
    void buscaVazia() {
        assertTrue(repositorio.buscarPorNome("ninguem").isEmpty());
        assertTrue(repositorio.buscarPorId(42).isEmpty());
    }
}
