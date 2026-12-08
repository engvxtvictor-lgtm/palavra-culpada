package br.com.vxt.palavraculpada.servico;

import br.com.vxt.palavraculpada.RepositorioUsuariosMemoria;
import br.com.vxt.palavraculpada.dados.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Regras de cadastro e login, sem HTTP e sem banco. */
class UsuarioServicoTest {

    private UsuarioServico servico;

    @BeforeEach
    void preparar() {
        servico = new UsuarioServico(new RepositorioUsuariosMemoria(), new SenhaBcrypt(4));
    }

    @Test
    @DisplayName("cadastro válido normaliza o nome e guarda só o hash")
    void cadastroValido() {
        Usuario criado = servico.cadastrar("  Nara_Vidal  ", "segredo123", "segredo123");

        assertEquals("nara_vidal", criado.nomeUsuario());
        assertTrue(criado.senhaHash().startsWith("$2"), "hash não parece BCrypt: " + criado.senhaHash());
        assertNotEquals("segredo123", criado.senhaHash(), "a senha foi guardada em texto puro");
    }

    @Test
    @DisplayName("nome repetido vira erro de formulário")
    void nomeRepetido() {
        servico.cadastrar("nara", "segredo123", "segredo123");

        CadastroInvalidoException erro = assertThrows(CadastroInvalidoException.class,
                () -> servico.cadastrar("NARA", "outrasenha", "outrasenha"));

        assertTrue(erro.erros().getFirst().contains("já está em uso"), erro.getMessage());
    }

    @Test
    @DisplayName("nome fora do padrão, senha curta e confirmação diferente são somados")
    void variosErrosDeFormulario() {
        CadastroInvalidoException erro = assertThrows(CadastroInvalidoException.class,
                () -> servico.cadastrar("ab", "curta", "outra"));

        assertEquals(3, erro.erros().size(), erro.getMessage().toString());
        assertTrue(erro.erros().stream().anyMatch(m -> m.contains("3 a 20")));
        assertTrue(erro.erros().stream().anyMatch(m -> m.contains("pelo menos 8")));
        assertTrue(erro.erros().stream().anyMatch(m -> m.contains("confirmação")));
    }

    @Test
    @DisplayName("nome com maiúsculas e acentos não passa")
    void nomeComCaractereInvalido() {
        assertThrows(CadastroInvalidoException.class,
                () -> servico.cadastrar("narã", "segredo123", "segredo123"));
        assertThrows(CadastroInvalidoException.class,
                () -> servico.cadastrar("nara-vidal", "segredo123", "segredo123"));
    }

    @Test
    @DisplayName("login aceita o nome em outra caixa e a senha certa")
    void autenticaCaseInsensitive() {
        Usuario criado = servico.cadastrar("nara", "segredo123", "segredo123");

        Optional<Usuario> achado = servico.autenticar("  NARA ", "segredo123");

        assertTrue(achado.isPresent());
        assertEquals(criado.id(), achado.get().id());
    }

    @Test
    @DisplayName("senha errada, usuário inexistente e senha vazia devolvem vazio")
    void autenticacaoFalha() {
        servico.cadastrar("nara", "segredo123", "segredo123");

        assertTrue(servico.autenticar("nara", "errada123").isEmpty());
        assertTrue(servico.autenticar("ninguem", "segredo123").isEmpty());
        assertTrue(servico.autenticar("nara", null).isEmpty());
    }
}
