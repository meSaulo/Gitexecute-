package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.dto.response.RepositoryResponseDTO;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import com.gitexecute.gitexecute.entity.UserEntity;
import com.gitexecute.gitexecute.entity.UserIntegrationEntity;
import com.gitexecute.gitexecute.exception.ConflictException;
import com.gitexecute.gitexecute.exception.ExternalServiceException;
import com.gitexecute.gitexecute.exception.ResourceNotFoundException;
import com.gitexecute.gitexecute.repository.RepositoryRepository;
import com.gitexecute.gitexecute.repository.UserIntegrationRepository;
import com.gitexecute.gitexecute.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RepositoryService {

    private static final Logger log = LoggerFactory.getLogger(RepositoryService.class);

    private final RepositoryRepository repositoryRepository;
    private final UserRepository userRepository;
    private final UserIntegrationRepository integrationRepository;
    private final JwtService jwtService;
    private final GithubService githubService;

    public RepositoryService(
            RepositoryRepository repositoryRepository,
            UserRepository userRepository,
            UserIntegrationRepository integrationRepository,
            JwtService jwtService,
            GithubService githubService
    ) {
        this.repositoryRepository = repositoryRepository;
        this.userRepository = userRepository;
        this.integrationRepository = integrationRepository;
        this.jwtService = jwtService;
        this.githubService = githubService;
    }

    public List<Map<String, Object>> getAvailableRepositories(String authHeader) {

        UserEntity user = getAuthenticatedUser(authHeader);
        UserIntegrationEntity integration = getGithubIntegration(user);

        return githubService.getRepositories(integration.getAccessToken());
    }

    public UUID selectRepository(String authHeader, String externalId) {

        UserEntity user = getAuthenticatedUser(authHeader);
        UserIntegrationEntity integration = getGithubIntegration(user);

        List<Map<String, Object>> repos = githubService.getRepositories(integration.getAccessToken());

        Map<String, Object> selectedRepo = repos.stream()
                .filter(repo -> repo.get("id").toString().equals(externalId))
                .findFirst()
                .orElseThrow(ResourceNotFoundException::new);

        Long githubRepositoryId = ((Number) selectedRepo.get("id")).longValue();

        RepositoryEntity existing = repositoryRepository
                .findByGithubRepositoryId(githubRepositoryId)
                .orElse(null);

        if (existing != null && existing.isActive()) {
            throw new ConflictException("Repositório já conectado");
        }

        String fullName = selectedRepo.get("full_name").toString();
        String[] parts = fullName.split("/", 2);

        // 1º cria o webhook; só depois grava. Antes era o contrário: se o GitHub recusasse o webhook,
        // o repositório ficava salvo, sem webhook, e a próxima tentativa respondia "já conectado".
        Long hookId = githubService.createWebhook(
                integration.getAccessToken(),
                parts[0],
                selectedRepo.get("name").toString()
        );

        // reconectar reaproveita o registro (e as tarefas antigas) em vez de criar outro
        RepositoryEntity entity = existing != null ? existing : new RepositoryEntity();

        if (existing == null) {
            entity.setCreateAt(LocalDateTime.now());
        }

        entity.setName(selectedRepo.get("name").toString());
        entity.setGithubRepositoryId(githubRepositoryId);
        entity.setFullName(fullName);
        entity.setExternalId(externalId);
        entity.setProvider("github");
        entity.setUrl(selectedRepo.get("html_url").toString());
        entity.setUser(user);
        entity.setWebhookId(hookId);
        entity.setDisconnectedAt(null);

        repositoryRepository.save(entity);

        return entity.getId();
    }

    // Desconecta: apaga o webhook no GitHub e esconde o repositório (as tarefas ficam guardadas).
    // Se o GitHub falhar, só desconecta mesmo assim com force=true (o webhook pode sobrar no GitHub).
    public void disconnect(UUID repositoryId, String email, boolean force) {

        RepositoryEntity repository = repositoryRepository.findById(repositoryId)
                .orElseThrow(ResourceNotFoundException::new);

        if (!repository.isActive()) {
            return; // já estava desconectado
        }

        if (repository.getWebhookId() != null) {

            try {

                UserEntity user = userRepository.findByEmail(email)
                        .orElseThrow(ResourceNotFoundException::new);

                UserIntegrationEntity integration = getGithubIntegration(user);
                String[] parts = repository.getFullName().split("/", 2);

                githubService.deleteWebhook(
                        integration.getAccessToken(),
                        parts[0],
                        parts[1],
                        repository.getWebhookId()
                );

            } catch (RuntimeException e) {

                if (!force) {
                    throw new ExternalServiceException("Não foi possível remover o webhook no GitHub");
                }

                log.warn("Desconectando {} sem remover o webhook: {}", repository.getFullName(), e.getMessage());
            }
        }

        repository.setDisconnectedAt(LocalDateTime.now());
        repository.setWebhookId(null);

        repositoryRepository.save(repository);
    }

    public List<RepositoryResponseDTO> getMyRepositories(String authHeader) {

        UserEntity user = getAuthenticatedUser(authHeader);

        return repositoryRepository
                .findByUserIdAndDisconnectedAtIsNull(user.getId())
                .stream()
                .map(repo -> new RepositoryResponseDTO(
                        repo.getId(),
                        repo.getName(),
                        repo.getExternalId(),
                        repo.getProvider(),
                        repo.getUrl()
                ))
                .toList();
    }

    private UserEntity getAuthenticatedUser(String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        String email = jwtService.getEmail(token);

        return userRepository
                .findByEmail(email)
                .orElseThrow(ResourceNotFoundException::new);
    }

    private UserIntegrationEntity getGithubIntegration(UserEntity user) {

        return integrationRepository
                .findByUserIdAndProvider(user.getId(), "github")
                .orElseThrow(() -> new ConflictException("GitHub não conectado"));
    }
}
