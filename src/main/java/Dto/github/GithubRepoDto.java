package Dto.github;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)

public record GithubRepoDto(
        long id,
        String name,
        @JsonAlias("full_name") String fullName,
        String description,
        @JsonAlias("private") boolean privateRepo,
        boolean fork,
        String language,
        @JsonAlias("default_branch") String defaultBranch,
        @JsonAlias("html_url") String htmlUrl,
        @JsonAlias("stargazers_count") int stars,
        @JsonAlias("pushed_at") String pushedAt,
        long size
) { }
