package com.pm.gittask;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
class GitHubService {
    private final GitHubClient gitHubClient;

    public GitHubService(GitHubClient gitHubClient) {
        this.gitHubClient = gitHubClient;
    }

    public List<RepositoryDetails> getAllRepositoriesInfo(String username) {
        List<GitHubRepoResponse> notForkRepositories = gitHubClient.fetchRepositories(username).stream()
                .filter((r) -> !r.fork())
                .toList();

        List<RepositoryDetails> repositoriesDetails = new ArrayList<>();

        notForkRepositories.forEach(r -> {
            List<GitHubBranchResponse> branches = gitHubClient.fetchBranches(
                    r.owner().login(), r.name()
            );

            List<BranchDetails> branchesDetails = branches.stream()
                    .map(b -> new BranchDetails(b.name(), b.commit().sha()))
                    .toList();

            RepositoryDetails repositoryDetails = new RepositoryDetails(
                    r.name(), r.owner().login(), branchesDetails);

            repositoriesDetails.add(repositoryDetails);
        });

        return repositoriesDetails;
    }
}
