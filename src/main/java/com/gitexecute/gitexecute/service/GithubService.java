package com.gitexecute.gitexecute.service;

import org.springframework.web.client.RestClientException;

import org.springframework.web.client.HttpClientErrorException;

import com.gitexecute.gitexecute.exception.ExternalServiceException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GithubService {

    @Value("${github.webhook.secret}")
    private String webhookSecret;

    @Value("${app.public-url}")
    private String publicUrl;

    @Value("${github.client-id}")
    private String clientId;

    @Value("${github.client-secret}")
    private String clientSecret;

    public String getAccessToken(String code) {

        RestTemplate restTemplate = new RestTemplate();

        String url = "https://github.com/login/oauth/access_token";

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));

        Map<String, String> body = new HashMap<>();
        body.put("client_id", clientId);
        body.put("client_secret", clientSecret);
        body.put("code", code);

        HttpEntity<Map<String, String>> request =
                new HttpEntity<>(body, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(url, request, Map.class);

        Object token = response.getBody().get("access_token");

        if (token == null) {
            throw new ExternalServiceException("O GitHub recusou a autorização");
        }

        return token.toString();
    }

    public List<Map<String, Object>> getRepositories(String token) {

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<List> response = restTemplate.exchange(
                "https://api.github.com/user/repos",
                HttpMethod.GET,
                entity,
                List.class
        );

        return response.getBody();
    }

    private static final String REPOS_API = "https://api.github.com/repos/";

    private String hookUrl() {
        return publicUrl + "/webhook/github";
    }

    private HttpHeaders hookHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Accept", "application/vnd.github+json");
        return headers;
    }

    private Map<String, Object> hookBody() {
        Map<String, Object> config = new HashMap<>();
        config.put("url", hookUrl());
        config.put("content_type", "json");
        config.put("secret", webhookSecret);

        Map<String, Object> body = new HashMap<>();
        body.put("name", "web");
        body.put("active", true);
        body.put("events", List.of("push", "create", "delete", "pull_request", "pull_request_review"));
        body.put("config", config);
        return body;
    }

    private Long hookId(Map<?, ?> body) {
        if (body == null || !(body.get("id") instanceof Number)) {
            throw new ExternalServiceException("Resposta inesperada do GitHub ao criar o webhook");
        }
        return ((Number) body.get("id")).longValue();
    }

    // Cria o webhook e devolve o id dele. Se o GitHub já tiver um webhook com a nossa URL
    // (sobrou de uma conexão anterior), apaga o antigo e cria de novo com o segredo atual.
    public Long createWebhook(String accessToken, String owner, String repo) {

        RestTemplate rest = new RestTemplate();
        String url = REPOS_API + owner + "/" + repo + "/hooks";
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(hookBody(), hookHeaders(accessToken));

        try {
            return hookId(rest.exchange(url, HttpMethod.POST, request, Map.class).getBody());

        } catch (HttpClientErrorException.UnprocessableEntity e) {

            Long existing = findHookId(rest, accessToken, owner, repo);

            if (existing == null) {
                throw new ExternalServiceException("O GitHub recusou criar o webhook");
            }

            deleteWebhook(accessToken, owner, repo, existing);

            try {
                return hookId(rest.exchange(url, HttpMethod.POST, request, Map.class).getBody());
            } catch (RestClientException again) {
                throw new ExternalServiceException("Não foi possível criar o webhook no GitHub");
            }

        } catch (RestClientException e) {
            throw new ExternalServiceException("Não foi possível criar o webhook no GitHub");
        }
    }

    // procura, entre os webhooks do repositório, o que aponta para a nossa URL
    private Long findHookId(RestTemplate rest, String accessToken, String owner, String repo) {
        try {
            List<?> hooks = rest.exchange(
                    REPOS_API + owner + "/" + repo + "/hooks?per_page=100",
                    HttpMethod.GET,
                    new HttpEntity<>(hookHeaders(accessToken)),
                    List.class
            ).getBody();

            if (hooks == null) return null;

            for (Object item : hooks) {
                if (item instanceof Map<?, ?> hook
                        && hook.get("config") instanceof Map<?, ?> config
                        && hookUrl().equals(config.get("url"))
                        && hook.get("id") instanceof Number id) {
                    return id.longValue();
                }
            }
        } catch (RestClientException e) {
            // sem acesso para listar: o chamador mostra o erro
        }
        return null;
    }

    // Apaga o webhook. Se ele já não existir no GitHub (404), tudo bem.
    public void deleteWebhook(String accessToken, String owner, String repo, Long hookId) {
        try {
            new RestTemplate().exchange(
                    REPOS_API + owner + "/" + repo + "/hooks/" + hookId,
                    HttpMethod.DELETE,
                    new HttpEntity<>(hookHeaders(accessToken)),
                    Void.class
            );
        } catch (HttpClientErrorException.NotFound e) {
            // já foi apagado
        } catch (RestClientException e) {
            throw new ExternalServiceException("Não foi possível remover o webhook no GitHub");
        }
    }

    // Login da conta do GitHub dona do token (para mostrar "Conectado como ..."). Se falhar, devolve null.
    public String fetchLogin(String accessToken) {
        try {
            Map<?, ?> user = new RestTemplate().exchange(
                    "https://api.github.com/user", HttpMethod.GET,
                    new HttpEntity<>(hookHeaders(accessToken)), Map.class).getBody();
            return user != null && user.get("login") != null ? user.get("login").toString() : null;
        } catch (RestClientException e) {
            return null;
        }
    }
}
