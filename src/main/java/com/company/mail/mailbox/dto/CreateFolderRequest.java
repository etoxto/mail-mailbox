package com.company.mail.mailbox.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateFolderRequest(
        @NotBlank
        @Size(max = 128)
        String name
) {
}
