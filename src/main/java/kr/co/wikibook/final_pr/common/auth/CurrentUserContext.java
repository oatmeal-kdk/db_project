package kr.co.wikibook.final_pr.common.auth;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import kr.co.wikibook.final_pr.user.exception.UserNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserContext {

    public static final String CURRENT_USER_ATTRIBUTE = "CURRENT_USER";

    public Long getCurrentUserId() {
        HttpServletRequest request = getCurrentRequest();
        Object attribute = request.getAttribute(CURRENT_USER_ATTRIBUTE);
        if (!(attribute instanceof AuthenticatedUser authenticatedUser)) {
            throw new UserNotFoundException(null);
        }

        return authenticatedUser.id();
    }

    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new UserNotFoundException(null);
        }
        return attributes.getRequest();
    }
}
