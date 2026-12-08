package br.com.vxt.palavraculpada.servico;

import br.com.vxt.palavraculpada.dados.NomeEmUsoException;
import br.com.vxt.palavraculpada.dados.RepositorioUsuarios;
import br.com.vxt.palavraculpada.dados.Usuario;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Regras de cadastro e login.
 *
 * <p>O nome é normalizado (sem espaços nas pontas, minúsculas) antes de validar
 * e gravar. A senha só existe em texto puro dentro desta classe, pelo tempo de
 * gerar ou conferir o hash; o resto do sistema vê apenas o BCrypt.</p>
 */
public final class UsuarioServico {

    /** 3 a 20 caracteres: a-z, 0-9 e _. */
    private static final Pattern NOME_VALIDO = Pattern.compile("^[a-z0-9_]{3,20}$");
    private static final int SENHA_MINIMA = 8;
    /** O BCrypt padrão considera no máximo 72 bytes de senha. */
    private static final int SENHA_MAXIMA_EM_BYTES = 72;

    private final RepositorioUsuarios repositorio;
    private final SenhaBcrypt senhas;

    public UsuarioServico(RepositorioUsuarios repositorio, SenhaBcrypt senhas) {
        this.repositorio = repositorio;
        this.senhas = senhas;
    }

    /**
     * Valida e cadastra. Erros de formulário saem como
     * {@link CadastroInvalidoException}; o usuário devolvido já pode entrar.
     */
    public Usuario cadastrar(String nomeInformado, String senha, String confirmacao) {
        String nome = normalizarNome(nomeInformado);
        List<String> erros = new ArrayList<>();

        if (!NOME_VALIDO.matcher(nome).matches()) {
            erros.add("O nome de usuário deve ter de 3 a 20 caracteres: letras, números ou _.");
        }
        if (senha == null || senha.length() < SENHA_MINIMA) {
            erros.add("A senha deve ter pelo menos " + SENHA_MINIMA + " caracteres.");
        } else if (senha.getBytes(StandardCharsets.UTF_8).length > SENHA_MAXIMA_EM_BYTES) {
            erros.add("A senha é longa demais (máximo de " + SENHA_MAXIMA_EM_BYTES + " bytes).");
        }
        if (senha != null && !senha.equals(confirmacao)) {
            erros.add("A confirmação da senha não confere.");
        }
        if (!erros.isEmpty()) {
            throw new CadastroInvalidoException(erros);
        }

        try {
            return repositorio.criar(nome, senhas.gerar(senha));
        } catch (NomeEmUsoException e) {
            throw new CadastroInvalidoException(List.of("Este nome de usuário já está em uso."));
        }
    }

    /**
     * Confere nome e senha. Devolve vazio para usuário inexistente ou senha
     * errada — quem chama mostra a mesma mensagem nos dois casos.
     */
    public Optional<Usuario> autenticar(String nomeInformado, String senha) {
        if (senha == null) {
            return Optional.empty();
        }
        String nome = normalizarNome(nomeInformado);
        Optional<Usuario> usuario = repositorio.buscarPorNome(nome);
        if (usuario.isEmpty() || !senhas.confere(senha, usuario.get().senhaHash())) {
            return Optional.empty();
        }
        return usuario;
    }

    /** Minúsculas e sem espaços nas pontas; o resto é validado depois. */
    static String normalizarNome(String nome) {
        return nome == null ? "" : nome.trim().toLowerCase(Locale.ROOT);
    }
}
