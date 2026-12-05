package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.dto.response.TimelineEventResponse;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.entity.UserEntity;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import com.gitexecute.gitexecute.repository.RepositoryRepository;
import com.gitexecute.gitexecute.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ActivityService {

    private final UserRepository users;
    private final RepositoryRepository repositories;
    private final TimelineService timeline;

    public ActivityService(UserRepository users, RepositoryRepository repositories, TimelineService timeline) {
        this.users = users;
        this.repositories = repositories;
        this.timeline = timeline;
    }

    // Atividade recente dos repositórios conectados do usuário (opcionalmente de um só)
    @Transactional(readOnly = true)
    public List<TimelineEventResponse> recent(String email, UUID repositoryId, int limit) {

        UserEntity user = users.findByEmail(email).orElseThrow(ResourceNotFoundException::new);

        List<RepositoryEntity> repos = repositories.findByUserIdAndDisconnectedAtIsNull(user.getId()).stream()
                .filter(r -> repositoryId == null || r.getId().equals(repositoryId))
                .toList();

        return timeline.activity(repos, Math.max(1, Math.min(limit, 50)));
    }
}
