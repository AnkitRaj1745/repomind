package Service.github;

import Dto.github.GithubRepoDto;
import Dto.github.RepoPage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class RepoCatalogService {

    private static final Duration TTL = Duration.ofMinutes(5);

    private final GithubService githubService;

    // key = githubId, value = us user ki repos + kab fetch hui
    private final Map<Long, CachedRepos> cache = new ConcurrentHashMap<>();

    private record CachedRepos(List<GithubRepoDto> repos, Instant fetchedAt) {
        boolean expired() {
            return fetchedAt.plus(TTL).isBefore(Instant.now());
        }
    }

    public RepoPage search(long githubId, String token, String q, String language,
                           String visibility, boolean includeForks, String sort,
                           int page, int size, boolean refresh) {

        List<GithubRepoDto> all = getAll(githubId, token, refresh);

        List<String> languages = all.stream()
                .map(GithubRepoDto::language)
                .filter(l -> l != null && !l.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        List<GithubRepoDto> filtered = all.stream()
                .filter(r -> matchesQuery(r, q))
                .filter(r -> language == null || language.isBlank()
                        || language.equalsIgnoreCase(r.language()))
                .filter(r -> switch (visibility.toLowerCase()) {
                    case "public" -> !r.privateRepo();
                    case "private" -> r.privateRepo();
                    default -> true;
                })
                .filter(r -> includeForks || !r.fork())
                .sorted(comparatorFor(sort))
                .toList();

        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 1);
        int total = filtered.size();
        int totalPages = (int) Math.ceil(total / (double) safeSize);

        int from = Math.min((safePage - 1) * safeSize, total);
        int to = Math.min(from + safeSize, total);

        return new RepoPage(filtered.subList(from, to), safePage, safeSize,
                total, totalPages, languages);
    }

    private List<GithubRepoDto> getAll(long githubId, String token, boolean refresh) {
        CachedRepos cached = cache.get(githubId);
        if (refresh || cached == null || cached.expired()) {
            List<GithubRepoDto> fresh = githubService.listRepos(token);
            cache.put(githubId, new CachedRepos(fresh, Instant.now()));
            return fresh;
        }
        return cached.repos();
    }

    private boolean matchesQuery(GithubRepoDto r, String q) {
        if (q == null || q.isBlank()) return true;
        String needle = q.trim().toLowerCase();
        return contains(r.name(), needle)
                || contains(r.fullName(), needle)
                || contains(r.description(), needle);
    }

    private boolean contains(String text, String needle) {
        return text != null && text.toLowerCase().contains(needle);
    }

    private Comparator<GithubRepoDto> comparatorFor(String sort) {
        return switch (sort.toLowerCase()) {
            case "stars" -> Comparator.comparingInt(GithubRepoDto::stars).reversed();
            case "name" -> Comparator.comparing(GithubRepoDto::name, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparing(GithubRepoDto::pushedAt,
                    Comparator.nullsLast(Comparator.reverseOrder())); // latest pehle
        };
    }
}
