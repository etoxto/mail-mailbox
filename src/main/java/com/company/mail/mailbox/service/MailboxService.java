package com.company.mail.mailbox.service;

import com.company.mail.mailbox.dto.CreateFolderRequest;
import com.company.mail.mailbox.dto.FolderDto;
import com.company.mail.mailbox.dto.MoveMessageRequest;
import com.company.mail.mailbox.dto.UpdateFlagsRequest;
import com.company.mail.mailbox.entity.FolderEntity;
import com.company.mail.mailbox.entity.MessageEntity;
import com.company.mail.mailbox.entity.MessageFolderEntity;
import com.company.mail.mailbox.repository.FolderRepository;
import com.company.mail.mailbox.repository.MessageFolderRepository;
import com.company.mail.mailbox.repository.MessageRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MailboxService {

    private final FolderRepository folderRepository;
    private final MessageRepository messageRepository;
    private final MessageFolderRepository messageFolderRepository;

    public MailboxService(FolderRepository folderRepository,
                          MessageRepository messageRepository,
                          MessageFolderRepository messageFolderRepository) {
        this.folderRepository = folderRepository;
        this.messageRepository = messageRepository;
        this.messageFolderRepository = messageFolderRepository;
    }

    @Transactional(readOnly = true)
    public List<FolderDto> getFolders() {
        return folderRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public FolderDto createFolder(CreateFolderRequest request) {
        String name = request.name().trim();
        if (folderRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Folder with name '%s' already exists".formatted(name));
        }
        FolderEntity entity = folderRepository.save(new FolderEntity(name));
        return toDto(entity);
    }

    @Transactional
    public void updateFlags(Long messageId, UpdateFlagsRequest request) {
        MessageEntity message = getMessage(messageId);
        Set<String> normalizedFlags = request.flags().stream()
                .map(String::trim)
                .filter(flag -> !flag.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        message.setFlags(normalizedFlags);
        messageRepository.save(message);
    }

    @Transactional
    public FolderDto moveMessage(Long messageId, MoveMessageRequest request) {
        MessageEntity message = getMessage(messageId);
        FolderEntity targetFolder = getFolder(request.targetFolderId());
        MessageFolderEntity link = messageFolderRepository.findByMessageId(messageId)
                .orElseGet(() -> new MessageFolderEntity(message, targetFolder));
        link.setFolder(targetFolder);
        messageFolderRepository.save(link);
        return toDto(targetFolder);
    }

    private FolderEntity getFolder(Long folderId) {
        return folderRepository.findById(folderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Folder %d not found".formatted(folderId)));
    }

    private MessageEntity getMessage(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Message %d not found".formatted(messageId)));
    }

    private FolderDto toDto(FolderEntity entity) {
        return new FolderDto(entity.getId(), entity.getName());
    }
}
