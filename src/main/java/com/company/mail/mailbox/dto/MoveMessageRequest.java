package com.company.mail.mailbox.dto;

import jakarta.validation.constraints.NotNull;

public record MoveMessageRequest(
        @NotNull
        Long targetFolderId
) {
}
