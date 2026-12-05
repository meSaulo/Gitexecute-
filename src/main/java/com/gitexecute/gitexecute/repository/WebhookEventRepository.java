package com.gitexecute.gitexecute.repository;

import org.springframework.data.domain.Pageable;

import java.util.Collection;

import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.Query;

import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.entity.WebhookEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WebhookEventRepository extends JpaRepository<WebhookEventEntity, UUID> {


    List<WebhookEventEntity> findByRepositoryAndBranchNameOrderByCreatedAtAsc(
            RepositoryEntity repository,
            String branchName
    );

    Optional<WebhookEventEntity> findByDeliveryId(String deliveryId);


    List<WebhookEventEntity> findByProcessedFalseAndAttemptsLessThanAndCreatedAtBeforeOrderByCreatedAtAsc(
            Integer maxAttempts,
            LocalDateTime before
    );


    @Query("select coalesce(sum(e.commitCount), 0) from WebhookEventEntity e "
            + "where e.repository.id = :repositoryId and e.eventType = 'push' and e.branchName in :branchNames")
    Long sumCommits(@Param("repositoryId") UUID repositoryId, @Param("branchNames") Collection<String> branchNames);


    List<WebhookEventEntity> findByRepositoryInOrderByCreatedAtDesc(Collection<RepositoryEntity> repositories, Pageable pageable);
}
