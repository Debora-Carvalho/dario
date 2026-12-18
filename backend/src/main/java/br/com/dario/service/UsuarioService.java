package br.com.dario.service;

import br.com.dario.dto.usuario.AtualizarUsuarioParcialRequest;
import br.com.dario.dto.usuario.AtualizarUsuarioRequest;
import br.com.dario.dto.usuario.CriarUsuarioRequest;
import br.com.dario.dto.usuario.UsuarioResponse;
import br.com.dario.exception.RecursoDuplicadoException;
import br.com.dario.exception.RecursoNaoEncontradoException;
import br.com.dario.model.Usuario;
import br.com.dario.repository.UsuarioRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;

  public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
    this.usuarioRepository = usuarioRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Transactional
  public UsuarioResponse criar(CriarUsuarioRequest request) {
    if (usuarioRepository.existsByEmail(request.email())) {
      throw new RecursoDuplicadoException("E-mail já cadastrado.");
    }

    Usuario usuario =
        new Usuario(
            request.nome(),
            request.email(),
            passwordEncoder.encode(request.senha()),
            request.dataNascimento());

    usuario.setCep(request.cep());
    usuario.setEstado(request.estado());
    usuario.setCidade(request.cidade());
    usuario.setLatitude(request.latitude());
    usuario.setLongitude(request.longitude());
    usuario.setGenero(request.genero());
    usuario.setAvatarId(request.avatarId());

    return toResponse(usuarioRepository.save(usuario));
  }

  @Transactional(readOnly = true)
  public List<UsuarioResponse> listarTodos() {
    return usuarioRepository.findAll().stream().map(this::toResponse).toList();
  }

  @Transactional(readOnly = true)
  public UsuarioResponse buscarPorId(UUID id) {
    return toResponse(buscarUsuario(id));
  }

  @Transactional
  public UsuarioResponse atualizar(UUID id, AtualizarUsuarioRequest request) {
    Usuario usuario = buscarUsuario(id);

    boolean emailUtilizado = usuarioRepository.existsByEmail(request.email());

    if (emailUtilizado && !usuario.getEmail().equalsIgnoreCase(request.email())) {
      throw new RecursoDuplicadoException("E-mail já cadastrado.");
    }

    usuario.setNome(request.nome());
    usuario.setEmail(request.email());
    usuario.setDataNascimento(request.dataNascimento());
    usuario.setCep(request.cep());
    usuario.setEstado(request.estado());
    usuario.setCidade(request.cidade());
    usuario.setLatitude(request.latitude());
    usuario.setLongitude(request.longitude());
    usuario.setGenero(request.genero());
    usuario.setAvatarId(request.avatarId());

    return toResponse(usuarioRepository.save(usuario));
  }

  @Transactional
  public UsuarioResponse atualizarParcial(UUID id, AtualizarUsuarioParcialRequest request) {
    Usuario usuario = buscarUsuario(id);

    if (request.isNomeEnviado()) {
      usuario.setNome(request.getNome());
    }

    if (request.isEmailEnviado()) {
      boolean emailUtilizado = usuarioRepository.existsByEmail(request.getEmail());

      if (emailUtilizado && !usuario.getEmail().equalsIgnoreCase(request.getEmail())) {
        throw new RecursoDuplicadoException("E-mail já cadastrado.");
      }

      usuario.setEmail(request.getEmail());
    }

    if (request.isDataNascimentoEnviada()) {
      usuario.setDataNascimento(request.getDataNascimento());
    }

    if (request.isCepEnviado()) {
      usuario.setCep(request.getCep());
    }

    if (request.isEstadoEnviado()) {
      usuario.setEstado(request.getEstado());
    }

    if (request.isCidadeEnviada()) {
      usuario.setCidade(request.getCidade());
    }

    if (request.isLatitudeEnviada()) {
      usuario.setLatitude(request.getLatitude());
    }

    if (request.isLongitudeEnviada()) {
      usuario.setLongitude(request.getLongitude());
    }

    if (request.isGeneroEnviado()) {
      usuario.setGenero(request.getGenero());
    }

    if (request.isAvatarIdEnviado()) {
      usuario.setAvatarId(request.getAvatarId());
    }

    return toResponse(usuarioRepository.save(usuario));
  }

  @Transactional
  public void excluir(UUID id) {
    Usuario usuario = buscarUsuario(id);
    usuarioRepository.delete(usuario);
  }

  private Usuario buscarUsuario(UUID id) {
    return usuarioRepository
        .findById(id)
        .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
  }

  private UsuarioResponse toResponse(Usuario usuario) {
    return new UsuarioResponse(
        usuario.getId(),
        usuario.getNome(),
        usuario.getEmail(),
        usuario.getDataNascimento(),
        usuario.getCep(),
        usuario.getEstado(),
        usuario.getCidade(),
        usuario.getLatitude(),
        usuario.getLongitude(),
        usuario.getGenero(),
        usuario.getAvatarId(),
        usuario.isAdmin(),
        usuario.getCriadoEm());
  }
}
