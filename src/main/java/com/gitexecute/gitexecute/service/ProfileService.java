package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.dto.response.MeResponse;
import com.gitexecute.gitexecute.entity.UserEntity;
import com.gitexecute.gitexecute.entity.UserIntegrationEntity;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import com.gitexecute.gitexecute.repository.UserIntegrationRepository;
import com.gitexecute.gitexecute.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserRepository users;
    private final UserIntegrationRepository integrations;

    public ProfileService(UserRepository users, UserIntegrationRepository integrations) {
        this.users = users;
        this.integrations = integrations;
    }

    @Transactional(readOnly = true)
    public MeResponse me(String email) {

        UserEntity user = users.findByEmail(email).orElseThrow(ResourceNotFoundException::new);

        UserIntegrationEntity github = integrations.findByUserIdAndProvider(user.getId(), "github").orElse(null);

        return new MeResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                github != null,
                github == null ? null : github.getGithubLogin()
        );
    }
}
