package Controller.me;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class meController {

    @GetMapping("/me")
    public Map<String, Object> me(
            @AuthenticationPrincipal OAuth2User user) {

            Long githubId = ((Number) user.getAttribute("id")).longValue();

            return Map.of(
                    "id", githubId,
                    "login", user.getAttribute("login") == null ? "" : user.getAttribute("login"),
                    "name", user.getAttribute("name") == null ? "" : user.getAttribute("name"),
                    "avatarUrl", user.getAttribute("avatar_url") == null ? "" : user.getAttribute("avatar_url")
            );
    }
}