package br.com.mesquita.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.hibernate.PropertyValueException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.mesquita.model.Medico;
import br.com.mesquita.repository.MedicoRepository;
import io.micrometer.common.util.StringUtils;

@Service
public class MedicoService {

	protected final MedicoRepository medicoRepository;
	protected final PasswordEncoder passwordEncoder;

	public MedicoService(MedicoRepository medicoRepository, PasswordEncoder passwordEncoder) {
		this.medicoRepository = medicoRepository;
		this.passwordEncoder = passwordEncoder;
	}

	//Pede uma lista do banco de dados com a a quantidade máxima determinada na controller.
	public Page<Medico> listarPagina(Pageable pagina) {
        return medicoRepository.findAll(pagina);
    }
	
	public List<Medico> listar() {
		return medicoRepository.findAll();
	}

	public void demitir(Long id) {
		Optional<Medico> medico = medicoRepository.findById(id);
		medico.ifPresent(m -> {
			m.setAtivo(false);
			m.setDataDemissao(LocalDate.now(Clock.systemDefaultZone()));
			medicoRepository.save(medico.get());
		});
	}

	public Long salvar(Medico medico) throws PropertyValueException {
		
		if (medico.getId() != null) {
			Medico medicoBanco = buscarPorId(medico.getId());

			if (!medicoBanco.getAtivo()) { // lógica antiga
				medico.setAtivo(true);
			}
			if (StringUtils.isBlank(medico.getSenha())) { // médico está sendo atualizado e a senha não foi alterada
				medico.setSenha(medicoBanco.getSenha());
			} else {
				medico.setSenha(passwordEncoder.encode(medico.getSenha()));
			}
			medico.setUsername(medicoBanco.getUsername());
		} else {
			medico.setSenha(passwordEncoder.encode(medico.getSenha()));
		}

		medico.setRole("ROLE_USUARIO");
		
		if (StringUtils.isBlank(medico.getSenha())) {
			throw new PropertyValueException("Senha não pode estar vazia.", "Medico", "Senha");
		}

		return medicoRepository.save(medico).getId();
	}

	public Medico buscarPorId(Long id) {
		return medicoRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Médico não encontrado: " + id));
	}

	public List<Medico> buscaPorStatus(boolean estaAtivo) {
		return medicoRepository.findAllByAtivo(estaAtivo);
	}
}