package com.gitexecute.gitexecute.repository;

import java.util.Collection;

import com.gitexecute.gitexecute.entity.SubtaskEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubtaskRepository extends JpaRepository<SubtaskEntity, UUID> {

    List<SubtaskEntity> findByTaskIdOrderByNumberAsc(UUID taskId);

    Optional<SubtaskEntity> findByTaskAndNumber(TaskEntity task, Integer number);

    List<SubtaskEntity> findByTaskIn(Collection<TaskEntity> tasks);
}
