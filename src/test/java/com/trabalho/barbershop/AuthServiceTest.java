package com.trabalho.barbershop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.trabalho.barbershop.dto.AuthRequestDTO;
import com.trabalho.barbershop.dto.AuthResponseDTO;
import com.trabalho.barbershop.models.Usuario;
import com.trabalho.barbershop.repositories.UsuarioRepository;
import com.trabalho.barbershop.services.AuthService;
import com.trabalho.barbershop.services.exceptions.DatabaseException;

/** Regra de negócio 4: login (e-mail e senha criptografada com BCrypt). */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String EMAIL = "joao@email.com";
    private static final String SENHA = "senha123";

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AuthService authService;

    private Usuario usuarioCadastrado() {
        // a senha fica salva criptografada, como no sistema real
        Usuario usuario = new Usuario("João", "43999998888", EMAIL, "CLIENTE",
                new BCryptPasswordEncoder().encode(SENHA));
        usuario.setId(7L);
        return usuario;
    }

    private AuthRequestDTO pedidoDeLogin(String email, String senha) {
        AuthRequestDTO dto = new AuthRequestDTO();
        dto.setEmail(email);
        dto.setSenha(senha);
        return dto;
    }

    @Test
    void deveFazerLoginComEmailESenhaCorretos() {                             // caminho feliz
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuarioCadastrado()));

        AuthResponseDTO resposta = authService.login(pedidoDeLogin(EMAIL, SENHA));

        assertThat(resposta.getToken()).isEqualTo("token-7");
        assertThat(resposta.getUsuario()).isNotNull();
    }

    @Test
    void deveLancarErroQuandoASenhaEstiverErrada() {                          // erro
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuarioCadastrado()));

        DatabaseException erro = assertThrows(DatabaseException.class,
                () -> authService.login(pedidoDeLogin(EMAIL, "senha-errada")));

        assertThat(erro.getMessage()).isEqualTo("E-mail ou senha inválidos");
    }

    @Test
    void deveLancarErroQuandoOEmailNaoExistir() {                             // erro
        when(usuarioRepository.findByEmail("naoexiste@email.com")).thenReturn(Optional.empty());

        DatabaseException erro = assertThrows(DatabaseException.class,
                () -> authService.login(pedidoDeLogin("naoexiste@email.com", SENHA)));

        assertThat(erro.getMessage()).isEqualTo("E-mail ou senha inválidos");
    }
}
