package cz.upce.fei.ems.backend.controller;

import cz.upce.fei.ems.backend.domain.AppUser;
import cz.upce.fei.ems.backend.dto.*;
import cz.upce.fei.ems.backend.service.UserService;
import cz.upce.fei.ems.backend.validation.constraints.PositiveId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Exposes the authenticated user profile and public-key operations.
 */

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile and key management")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get all users", responses = @ApiResponse(responseCode = "200",
            description = "Users returned", content = @Content(array = @io.swagger.v3.oas.annotations.media.ArraySchema(
            schema = @Schema(implementation = UserResponseDto.class)))))
    @GetMapping
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUserResponses());
    }

    @Operation(summary = "Get user by ID", responses = {
            @ApiResponse(responseCode = "200", description = "User found", content = @Content(
                    schema = @Schema(implementation = UserResponseDto.class))),
            @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
    })
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDto> getUserById(@PathVariable @PositiveId Long userId) {
        return userService.getUserResponse(userId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }

    @Operation(
            summary = "Get current user profile",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile found", content = @Content(
                            schema = @Schema(implementation = UserResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "User not found", content = @Content)
            }
    )
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> getCurrentUser(@AuthenticationPrincipal AppUser user) {
        return userService.getUserResponse(user)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }

    @Operation(
            summary = "Update display name",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Display name updated successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid request data", content = @Content)
            }
    )
    @PutMapping("/me/display-name")
    public ResponseEntity<ActionResponseDto> updateDisplayName(
            @Valid @RequestBody UpdateDisplayNameRequestDto request, @AuthenticationPrincipal AppUser user) {
        userService.updateDisplayName(user.getUsername(), request.getDisplayName());
        return ResponseEntity.ok(ActionResponseDto.completed());
    }

    @Operation(
            summary = "Rotate E2EE public key",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Public key rotated successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid request data", content = @Content)
            }
    )
    @PostMapping("/me/keys")
    public ResponseEntity<ActionResponseDto> rotatePublicKey(
            @Valid @RequestBody RotatePublicKeyRequestDto request, @AuthenticationPrincipal AppUser user
    ) {
        userService.rotatePublicKey(user.getUsername(), request.getPublicKey());
        return ResponseEntity.ok(ActionResponseDto.completed());
    }

    @Operation(
            summary = "Get active public key of a specific user by ID",
            responses = {
                    @ApiResponse(
                            responseCode = "200", description = "Key found", content = @Content(
                            schema = @Schema(implementation = UserKeyResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Key not found", content = @Content)
            }
    )
    @GetMapping("/{userId}/key")
    public ResponseEntity<UserKeyResponseDto> getUserPublicKey(@PathVariable @PositiveId Long userId) {
        return userService.getActivePublicKeyResponse(userId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Public key not found."));
    }
}
