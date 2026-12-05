package com.gitexecute.gitexecute.repository;

import com.gitexecute.gitexecute.entity.RepositoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RepositoryRepository extends JpaRepository<RepositoryEntity, UUID> {

    List<RepositoryEntity> findByUserId(UUID userId);

    List<RepositoryEntity> findByUserIdAndDisconnectedAtIsNull(UUID userId);


    Optional<RepositoryEntity>
    findByGithubRepositoryId(Long githubRepositoryId);

}


