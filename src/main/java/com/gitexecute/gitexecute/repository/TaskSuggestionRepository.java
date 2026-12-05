package com.gitexecute.gitexecute.repository;

import com.gitexecute.gitexecute.entity.BranchEntity;

import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.Query;

import com.gitexecute.gitexecute.domain.enums.TaskStatus;
import com.gitexecute.gitexecute.entity.TaskSuggestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TaskSuggestionRepository
        extends JpaRepository<TaskSuggestionEntity, UUID> {

    List<TaskSuggestionEntity> findByStatus(TaskStatus status);


    @Query("select s from TaskSuggestionEntity s where s.status = :status "
            + "and s.repository.user.email = :email and s.repository.disconnectedAt is null")
    List<TaskSuggestionEntity> findPendingByOwnerEmail(
            @Param("status") TaskStatus status,
            @Param("email") String email);


    boolean existsByBranch(BranchEntity branch);
}
