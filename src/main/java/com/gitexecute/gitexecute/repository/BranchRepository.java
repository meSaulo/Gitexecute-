package com.gitexecute.gitexecute.repository;

import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BranchRepository  extends JpaRepository<BranchEntity, UUID> {

    List<BranchEntity> findByRepositoryId(UUID repositoryId);

    Optional<BranchEntity> findByName(String name);

    Optional<BranchEntity>
    findByRepositoryAndName(
            RepositoryEntity repository,
            String name
    );
}

