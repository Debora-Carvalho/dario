package br.com.dario.exception;

import jakarta.validation.ConstraintViolationException;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(RecursoNaoEncontradoException.class)
  public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(
      RecursoNaoEncontradoException exception) {
    return criarResposta(HttpStatus.NOT_FOUND, exception.getMessage());
  }

  @ExceptionHandler(RecursoDuplicadoException.class)
  public ResponseEntity<Map<String, Object>> tratarDuplicado(RecursoDuplicadoException exception) {
    return criarResposta(HttpStatus.CONFLICT, exception.getMessage());
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<Map<String, Object>> tratarFalhaAutenticacao(
      AuthenticationException exception) {
    return criarResposta(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Map<String, Object>> tratarAcessoNegado(AccessDeniedException exception) {
    return criarResposta(
        HttpStatus.FORBIDDEN, "Você não possui permissão para realizar esta operação.");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> tratarValidacao(
      MethodArgumentNotValidException exception) {
    String mensagem =
        exception.getBindingResult().getFieldErrors().stream()
            .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
            .findFirst()
            .orElse("Dados inválidos.");

    return criarResposta(HttpStatus.BAD_REQUEST, mensagem);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, Object>> tratarArgumentoInvalido(
      IllegalArgumentException exception) {
    return criarResposta(HttpStatus.BAD_REQUEST, exception.getMessage());
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<Map<String, Object>> tratarViolacaoDeRestricao(
      ConstraintViolationException exception) {
    return criarResposta(HttpStatus.BAD_REQUEST, "Parâmetros inválidos: " + exception.getMessage());
  }

  private ResponseEntity<Map<String, Object>> criarResposta(HttpStatus status, String mensagem) {

    Map<String, Object> resposta =
        Map.of(
            "status", status.value(),
            "erro", status.getReasonPhrase(),
            "mensagem", mensagem,
            "dataHora", LocalDateTime.now());

    return ResponseEntity.status(status).body(resposta);
  }
}
