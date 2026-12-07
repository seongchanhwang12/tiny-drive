package dev.chan.drive.app.auth.controller;

import dev.chan.drive.app.auth.domain.AccessToken;

import dev.chan.drive.app.auth.service.LoginUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

  private final LoginUseCase loginUseCase;

  @PostMapping("/login")
  public ResponseEntity<AccessToken> login(final @Valid @RequestBody LoginUseCase.Input input) {
    return ResponseEntity.ok(loginUseCase.execute(input));
  }
}
