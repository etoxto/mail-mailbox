package com.company.mail.mailbox.repository;

import com.company.mail.mailbox.entity.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<MessageEntity, Long> {
}
