package Service.github;

import Dto.github.GithubRepoDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service

public class GithubService {
    private static final int PER_PAGE = 100;
    private static final int MAX_PAGES = 10; // safety limit: max 1000 repos

    private final RestClient restClient;

    public GithubService(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28")
                .build();
    }

    public List<GithubRepoDto> listRepos(String accessToken) {
        List<GithubRepoDto> all = new ArrayList<>();

        for (int page = 1; page <= MAX_PAGES; page++) {
            final int currentPage = page;

            List<GithubRepoDto> batch = restClient.get()
                    .uri(uri -> uri.path("/user/repos")
                            .queryParam("per_page", PER_PAGE)
                            .queryParam("page", currentPage)
                            .queryParam("sort", "updated")
                            .queryParam("affiliation", "owner,collaborator,organization_member")
                            .build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<GithubRepoDto>>() {});

            if (batch == null || batch.isEmpty()) break;
            all.addAll(batch);
            if (batch.size() < PER_PAGE) break; // last page
        }
        return all;
    }
}
