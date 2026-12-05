package com.gitexecute.gitexecute.repository;

import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.Query;

import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository  extends JpaRepository<TaskEntity, UUID> {

    List<TaskEntity> findByBranchId(UUID branchId);

    List<TaskEntity> findByUserId(UUID userId);


    @Query("select t from TaskEntity t where t.branch.repository.user.email = :email "
            + "and t.branch.repository.disconnectedAt is null")
    List<TaskEntity> findActiveByOwnerEmail(@Param("email") String email);

    Optional<TaskEntity> findByBranch(
            BranchEntity branch
    );



}
