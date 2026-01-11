package com.company.mail.mailbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MailboxControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MessageFolderRepository messageFolderRepository;

    private FolderEntity inbox;
    private FolderEntity archive;
    private MessageEntity message;

    @BeforeEach
    void setUp() {
        messageFolderRepository.deleteAll();
        messageRepository.deleteAll();
        folderRepository.deleteAll();

        inbox = folderRepository.save(new FolderEntity("Inbox"));
        archive = folderRepository.save(new FolderEntity("Archive"));
        message = messageRepository.save(new MessageEntity("Subject", "sender@mail.test"));
        messageFolderRepository.save(new MessageFolderEntity(message, inbox));
    }

    @Test
    void shouldListExistingFolders() throws Exception {
        mockMvc.perform(get("/mailbox/folders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", containsString("Archive")));
    }

    @Test
    void shouldCreateFolder() throws Exception {
        CreateFolderRequest request = new CreateFolderRequest("Work");

        String payload = objectMapper.writeValueAsString(request);
        String response = mockMvc.perform(post("/mailbox/folders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        FolderDto folder = objectMapper.readValue(response, FolderDto.class);
        assertThat(folder.name()).isEqualTo("Work");
        assertThat(folderRepository.existsById(folder.id())).isTrue();
    }

    @Test
    void shouldUpdateMessageFlags() throws Exception {
        Set<String> flags = new LinkedHashSet<>();
        flags.add("Seen");
        flags.add("Important");
        UpdateFlagsRequest request = new UpdateFlagsRequest(flags);

        mockMvc.perform(patch("/mailbox/messages/{id}/flags", message.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNoContent());

        MessageEntity reloaded = messageRepository.findById(message.getId()).orElseThrow();
        assertThat(reloaded.getFlags()).containsExactlyInAnyOrder("Seen", "Important");
    }

    @Test
    void shouldMoveMessageToAnotherFolder() throws Exception {
        MoveMessageRequest request = new MoveMessageRequest(archive.getId());

        String response = mockMvc.perform(post("/mailbox/messages/{id}/move", message.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        FolderDto target = objectMapper.readValue(response, FolderDto.class);
        assertThat(target.id()).isEqualTo(archive.getId());

        MessageFolderEntity link = messageFolderRepository.findByMessageId(message.getId()).orElseThrow();
        assertThat(link.getFolder().getId()).isEqualTo(archive.getId());
    }
}
