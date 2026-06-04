package com.pm.gittask;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
class GitHubClient {
    private final RestClient restClient;

    public GitHubClient(@Value("${github.api.url:https://api.github.com}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }


    public List<GitHubRepoResponse> fetchRepositories(String username) {
        try {
            return restClient.get()
                    .uri("/users/{username}/repos", username)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GitHubRepoResponse>>() {
                    });
        } catch(HttpClientErrorException.NotFound ex) {
            throw new UserNotFoundException("User not found on GitHub: " + username);
        }
    }

    public List<GitHubBranchResponse> fetchBranches(String owner, String repo) {
        return restClient.get()
                .uri("/repos/{owner}/{repo}/branches", owner, repo)
                .retrieve()
                .body(new ParameterizedTypeReference<List<GitHubBranchResponse>>() {
                });
    }

}
