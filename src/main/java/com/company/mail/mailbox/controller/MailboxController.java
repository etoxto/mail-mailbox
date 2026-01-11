package com.company.mail.mailbox.controller;

import com.company.mail.mailbox.dto.CreateFolderRequest;
import com.company.mail.mailbox.dto.FolderDto;
import com.company.mail.mailbox.dto.MoveMessageRequest;
import com.company.mail.mailbox.dto.UpdateFlagsRequest;
import com.company.mail.mailbox.service.MailboxService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mailbox")
public class MailboxController {

    private final MailboxService mailboxService;

    public MailboxController(MailboxService mailboxService) {
        this.mailboxService = mailboxService;
    }

    @GetMapping("/folders")
    public List<FolderDto> getFolders() {
        return mailboxService.getFolders();
    }

    @PostMapping("/folders")
    public ResponseEntity<FolderDto> createFolder(@Valid @RequestBody CreateFolderRequest request) {
        FolderDto folder = mailboxService.createFolder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(folder);
    }

    @PatchMapping("/messages/{messageId}/flags")
    public ResponseEntity<Void> updateFlags(@PathVariable Long messageId,
                                            @Valid @RequestBody UpdateFlagsRequest request) {
        mailboxService.updateFlags(messageId, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/messages/{messageId}/move")
    public ResponseEntity<FolderDto> moveMessage(@PathVariable Long messageId,
                                                 @Valid @RequestBody MoveMessageRequest request) {
        FolderDto folder = mailboxService.moveMessage(messageId, request);
        return ResponseEntity.ok(folder);
    }
}
