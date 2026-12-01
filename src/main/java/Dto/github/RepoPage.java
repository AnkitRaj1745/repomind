package Dto.github;

import java.util.List;

public record RepoPage(List<GithubRepoDto> items,
                       int page,
                       int size,
                       int totalItems,
                       int totalPages,
                       List<String> languages ) // dropdown ke liye available languages)
                       {}
