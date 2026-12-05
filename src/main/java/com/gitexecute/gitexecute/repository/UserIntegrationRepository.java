package com.gitexecute.gitexecute.repository;

import com.gitexecute.gitexecute.entity.UserIntegrationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserIntegrationRepository extends JpaRepository<UserIntegrationEntity, UUID> {

    Optional<UserIntegrationEntity> findByUserIdAndProvider(UUID userId, String provider);

}