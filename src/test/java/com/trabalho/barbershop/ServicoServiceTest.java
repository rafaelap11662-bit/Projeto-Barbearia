package com.trabalho.barbershop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trabalho.barbershop.dto.ServicoRequestDTO;
import com.trabalho.barbershop.dto.ServicoResponseDTO;
import com.trabalho.barbershop.models.Servico;
import com.trabalho.barbershop.repositories.ServicoRepository;
import com.trabalho.barbershop.services.ServicoService;
import com.trabalho.barbershop.services.exceptions.DatabaseException;

/** Regra de negócio 3: cadastro, atualização e exclusão de serviços (nome não pode repetir). */
@ExtendWith(MockitoExtension.class)
class ServicoServiceTest {

    @Mock
    private ServicoRepository servicoRepository;

    @InjectMocks
    private ServicoService servicoService;

    private Servico servicoExistente(String nome) {
        Servico servico = new Servico(nome, "Descrição de " + nome, 35.0, 30);
        servico.setId(1L);
        return servico;
    }

    @Test
    void deveSalvarServicoNovoComSucesso() {                                  // caminho feliz
        when(servicoRepository.findByNome("Corte")).thenReturn(Optional.empty());
        when(servicoRepository.save(any(Servico.class))).thenAnswer(inv -> {
            Servico s = inv.getArgument(0);
            s.setId(1L);
            return s;
        });

        ServicoResponseDTO resposta = servicoService.salvar(
                new ServicoRequestDTO("Corte", "Corte simples", 35.0, 30));

        assertThat(resposta.getId()).isEqualTo(1L);
        assertThat(resposta.getNome()).isEqualTo("Corte");
        assertThat(resposta.getPreco()).isEqualTo(35.0);
        assertThat(resposta.getDuracao()).isEqualTo(30);
    }

    @Test
    void deveLancarErroAoSalvarServicoComNomeDuplicado() {                    // erro
        when(servicoRepository.findByNome("Corte")).thenReturn(Optional.of(servicoExistente("Corte")));

        DatabaseException erro = assertThrows(DatabaseException.class,
                () -> servicoService.salvar(new ServicoRequestDTO("Corte", "Outro corte", 40.0, 30)));

        assertThat(erro.getMessage()).isEqualTo("Já existe um serviço com esse nome.");
        verify(servicoRepository, never()).save(any(Servico.class));
    }

    @Test
    void deveLancarErroAoBuscarServicoInexistente() {                         // erro
        when(servicoRepository.findById(99L)).thenReturn(Optional.empty());

        DatabaseException erro = assertThrows(DatabaseException.class,
                () -> servicoService.buscarPorId(99L));

        assertThat(erro.getMessage()).contains("Serviço não encontrado com id: 99");
    }

    @Test
    void deveAtualizarServicoComNovoNome() {                                  // caminho feliz
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoExistente("Corte")));
        when(servicoRepository.findByNome("Corte Premium")).thenReturn(Optional.empty());
        when(servicoRepository.save(any(Servico.class))).thenAnswer(inv -> inv.getArgument(0));

        ServicoResponseDTO resposta = servicoService.atualizar(1L,
                new ServicoRequestDTO("Corte Premium", "Corte com lavagem", 50.0, 45));

        assertThat(resposta.getNome()).isEqualTo("Corte Premium");
        assertThat(resposta.getPreco()).isEqualTo(50.0);
        assertThat(resposta.getDuracao()).isEqualTo(45);
    }

    @Test
    void deveAtualizarServicoMantendoOMesmoNome() {                           // borda
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoExistente("Corte")));
        when(servicoRepository.save(any(Servico.class))).thenAnswer(inv -> inv.getArgument(0));

        ServicoResponseDTO resposta = servicoService.atualizar(1L,
                new ServicoRequestDTO("Corte", "Corte simples", 40.0, 30));

        assertThat(resposta.getPreco()).isEqualTo(40.0);
        verify(servicoRepository, never()).findByNome(any(String.class));     // não checa duplicidade do próprio nome
    }

    @Test
    void deveLancarErroAoAtualizarParaNomeDeOutroServico() {                  // erro
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoExistente("Corte")));
        when(servicoRepository.findByNome("Barba")).thenReturn(Optional.of(servicoExistente("Barba")));

        DatabaseException erro = assertThrows(DatabaseException.class,
                () -> servicoService.atualizar(1L, new ServicoRequestDTO("Barba", "Barba completa", 30.0, 30)));

        assertThat(erro.getMessage()).isEqualTo("Já existe um serviço com esse nome.");
        verify(servicoRepository, never()).save(any(Servico.class));
    }

    @Test
    void deveDeletarServicoExistente() {                                      // caminho feliz
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoExistente("Corte")));

        servicoService.deletar(1L);

        verify(servicoRepository).deleteById(1L);
    }

    @Test
    void deveLancarErroAoDeletarServicoInexistente() {                        // erro
        when(servicoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(DatabaseException.class, () -> servicoService.deletar(99L));

        verify(servicoRepository, never()).deleteById(any(Long.class));
    }
}
