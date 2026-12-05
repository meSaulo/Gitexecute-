package com.gitexecute.gitexecute.repository;

import java.util.List;

import java.util.Collection;

import com.gitexecute.gitexecute.entity.PullRequestEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PullRequestRepository extends JpaRepository<PullRequestEntity, UUID> {

    Optional<PullRequestEntity> findByTaskAndNumber(TaskEntity task, Integer number);


    Optional<PullRequestEntity> findFirstByTaskOrderByNumberDesc(TaskEntity task);

    List<PullRequestEntity> findByTaskIn(Collection<TaskEntity> tasks);
}
