package cz.upce.fei.ems.backend.controller;

import cz.upce.fei.ems.backend.dto.AuthResponseDto;
import cz.upce.fei.ems.backend.dto.LoginRequestDto;
import cz.upce.fei.ems.backend.dto.RefreshTokenRequestDto;
import cz.upce.fei.ems.backend.dto.RegisterRequestDto;
import cz.upce.fei.ems.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes registration, login, and token-refresh endpoints.
 */

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

    private final AuthService authService;

    /**
     * Registers a validated account and returns its initial authentication token.
     *
     * @param request validated registration fields
     * @return authentication response for the new account
     */
    @Operation(
            summary = "User Registration",
            description = "Registers a new user and stores their public E2EE key.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "Registration successful",
                            content = @Content(schema = @Schema(implementation = AuthResponseDto.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid request or weak password",
                            content = @Content),
                    @ApiResponse(responseCode = "409", description = "Username already taken", content = @Content)
            }
    )
    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /**
     * Authenticates credentials and returns a signed access token.
     *
     * @param request validated login credentials
     * @return authentication response for the account
     */
    @Operation(
            summary = "User Login",
            description = "Returns JWT token.",
            responses = {
                    @ApiResponse(
                            responseCode = "200", description = "Login successful.",
                            content = @Content(schema = @Schema(implementation = AuthResponseDto.class))
                    ),
                    @ApiResponse(responseCode = "401", description = "Invalid username or password", content = @Content)
            }
    )
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    /**
     * Validates a refresh token and returns a replacement token.
     *
     * @param request validated refresh token
     * @return replacement authentication response
     */
    @Operation(
            summary = "Refresh JWT Token",
            description = "Exchanges an expired or valid token for a new JWT token.",
            responses = {
                    @ApiResponse(
                            responseCode = "200", description = "Token refreshed successfully.",
                            content = @Content(schema = @Schema(implementation = AuthResponseDto.class))
                    ),
                    @ApiResponse(responseCode = "401", description = "Invalid or expired token", content = @Content)
            }
    )
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDto> refreshToken(@Valid @RequestBody RefreshTokenRequestDto request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }
}
