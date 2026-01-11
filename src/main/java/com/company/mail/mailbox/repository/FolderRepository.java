package com.company.mail.mailbox.repository;

import com.company.mail.mailbox.entity.FolderEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FolderRepository extends JpaRepository<FolderEntity, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<FolderEntity> findByNameIgnoreCase(String name);
}
