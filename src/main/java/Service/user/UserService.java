package Service.user;

import Entity.user.AppUser;
import Repository.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;


import java.time.Instant;
import java.util.Map;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    //upsertFromGithub() – Create a new user or update an existing user.
    public AppUser upsertFromGithub(Map<String, Object> attributes) {
        Long githubId = ((Number) attributes.get("id")).longValue();

        AppUser user = userRepository.findByGithubId(githubId)
                .orElseGet(() -> {
                    AppUser u = new AppUser();
                    u.setGithubId(githubId);
                    return u;
                });

        user.setLogin((String) attributes.get("login"));
        user.setName((String) attributes.get("name"));
        user.setAvatarUrl((String) attributes.get("avatar_url"));
        user.setLastLoginAt(Instant.now());

        return userRepository.save(user);
    }

    @Transactional
    //getByGithubId() – Retrieve a user by their GitHub ID.
    public AppUser getByGithubId(Long githubId) {
        return userRepository.findByGithubId(githubId).orElseThrow();
    }

}
