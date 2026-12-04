package cz.upce.fei.ems.backend.dto;

import cz.upce.fei.ems.backend.domain.MessageServerRole;
import cz.upce.fei.ems.backend.validation.constraints.PositiveId;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Request body for adding a user to a server with a selected role.
 */

@Getter
@Setter
public class AddMemberRequestDto {
    @NotNull(message = "User ID is required")
    @PositiveId
    private Long userId;

    private MessageServerRole role;
}
