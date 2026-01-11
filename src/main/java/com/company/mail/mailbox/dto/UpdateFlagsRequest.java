package com.company.mail.mailbox.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UpdateFlagsRequest(
        @NotNull
        @NotEmpty
        @Size(max = 16)
        Set<@NotBlank @Size(max = 64) String> flags
) {
}
