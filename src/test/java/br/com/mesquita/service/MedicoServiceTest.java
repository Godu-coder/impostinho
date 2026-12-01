package br.com.mesquita.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.mesquita.model.Medico;
import br.com.mesquita.repository.MedicoRepository;

@ExtendWith(MockitoExtension.class)
@DisplayName("MedicoService.buscarPorId")
class MedicoServiceTest {

	private static final Long ID_EXISTENTE = 1L;
	private static final Long ID_INEXISTENTE = 99L;

	@Mock
	private MedicoRepository medicoRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private MedicoService medicoService;

	@Test
	@DisplayName("Deve retornar o médico quando o ID existe")
	void deveRetornarMedicoQuandoIdExiste() {
		// Arrange
		Medico medicoEsperado = criarMedico(ID_EXISTENTE, "Dra. Ana", true);
		when(medicoRepository.findById(ID_EXISTENTE)).thenReturn(Optional.of(medicoEsperado));

		// Act
		Medico resultado = medicoService.buscarPorId(ID_EXISTENTE);

		// Assert
		assertThat(resultado).isSameAs(medicoEsperado);
		assertThat(resultado.getId()).isEqualTo(ID_EXISTENTE);
		assertThat(resultado.getNome()).isEqualTo("Dra. Ana");
	}

	@Test
	@DisplayName("Deve retornar também o médico demitido (inativo), pois o método não filtra por status")
	void deveRetornarMedicoInativo() {
		// Arrange
		Medico medicoDemitido = criarMedico(ID_EXISTENTE, "Dr. Bruno", false);
		when(medicoRepository.findById(ID_EXISTENTE)).thenReturn(Optional.of(medicoDemitido));

		// Act
		Medico resultado = medicoService.buscarPorId(ID_EXISTENTE);

		// Assert
		assertThat(resultado).isSameAs(medicoDemitido);
		assertThat(resultado.getAtivo()).isFalse();
	}

	@Test
	@DisplayName("Deve lançar IllegalArgumentException quando o médico não existe")
	void deveLancarExcecaoQuandoMedicoNaoExiste() {
		// Arrange
		when(medicoRepository.findById(ID_INEXISTENTE)).thenReturn(Optional.empty());

		// Act
		Throwable excecao = catchThrowable(() -> medicoService.buscarPorId(ID_INEXISTENTE));

		// Assert
		assertThat(excecao).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("Deve incluir o ID buscado na mensagem da exceção")
	void deveIncluirIdNaMensagemDaExcecao() {
		// Arrange
		when(medicoRepository.findById(ID_INEXISTENTE)).thenReturn(Optional.empty());

		// Act
		Throwable excecao = catchThrowable(() -> medicoService.buscarPorId(ID_INEXISTENTE));

		// Assert
		assertThat(excecao).hasMessage("Médico não encontrado: " + ID_INEXISTENTE);
	}

	@Test
	@DisplayName("Deve propagar a exceção do repositório quando o ID é nulo")
	void devePropagarExcecaoDoRepositorioQuandoIdNulo() {
		// Arrange
		InvalidDataAccessApiUsageException erroDoRepositorio = new InvalidDataAccessApiUsageException(
				"The given id must not be null");
		when(medicoRepository.findById(null)).thenThrow(erroDoRepositorio);

		// Act
		Throwable excecao = catchThrowable(() -> medicoService.buscarPorId(null));

		// Assert
		assertThat(excecao).isSameAs(erroDoRepositorio);
	}

	@Test
	@DisplayName("Deve propagar erros de acesso a dados sem engolir a exceção")
	void devePropagarErroDeAcessoADados() {
		// Arrange
		DataAccessResourceFailureException falhaDeBanco = new DataAccessResourceFailureException(
				"Banco indisponível");
		when(medicoRepository.findById(ID_EXISTENTE)).thenThrow(falhaDeBanco);

		// Act
		Throwable excecao = catchThrowable(() -> medicoService.buscarPorId(ID_EXISTENTE));

		// Assert
		assertThat(excecao).isSameAs(falhaDeBanco);
	}

	@Test
	@DisplayName("Deve consultar o repositório exatamente uma vez, com o ID informado")
	void deveConsultarRepositorioUmaVezComIdInformado() {
		// Arrange
		Medico medico = criarMedico(ID_EXISTENTE, "Dra. Carla", true);
		when(medicoRepository.findById(ID_EXISTENTE)).thenReturn(Optional.of(medico));

		// Act
		medicoService.buscarPorId(ID_EXISTENTE);

		// Assert
		verify(medicoRepository).findById(ID_EXISTENTE);
		verifyNoMoreInteractions(medicoRepository);
	}

	@Test
	@DisplayName("Não deve alterar dados nem usar o PasswordEncoder (busca é somente leitura)")
	void naoDeveAlterarDadosNemCodificarSenha() {
		// Arrange
		Medico medico = criarMedico(ID_EXISTENTE, "Dr. Diego", true);
		when(medicoRepository.findById(ID_EXISTENTE)).thenReturn(Optional.of(medico));

		// Act
		medicoService.buscarPorId(ID_EXISTENTE);

		// Assert
		verifyNoInteractions(passwordEncoder);
		verifyNoMoreInteractions(medicoRepository); 
	}

	private static Medico criarMedico(Long id, String nome, boolean ativo) {
		Medico medico = new Medico();
		medico.setId(id);
		medico.setNome(nome);
		medico.setAtivo(ativo);
		return medico;
	}
}