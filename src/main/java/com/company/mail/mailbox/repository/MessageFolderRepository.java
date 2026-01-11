package com.company.mail.mailbox.repository;

import com.company.mail.mailbox.entity.MessageFolderEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageFolderRepository extends JpaRepository<MessageFolderEntity, Long> {

    @Query("select mf from MessageFolderEntity mf left join fetch mf.folder where mf.message.id = :messageId")
    Optional<MessageFolderEntity> findByMessageId(@Param("messageId") Long messageId);
}
