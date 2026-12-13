import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Lets only logged-in users reach the city pages and the forms.
 * Which URLs it guards is set in WEB-INF/web.xml (filter-mapping).
 */
public class AuthFilter implements Filter {

    static final String USER_NAME = "userName";
    static final String USER_EMAIL = "userEmail";

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(USER_EMAIL) != null;
        if (loggedIn) {
            // Pages behind a login must not be served from the browser cache after logout
            response.setHeader("Cache-Control", "no-store");
            chain.doFilter(req, res);
        } else {
            response.sendRedirect(request.getContextPath() + "/login.html");
        }
    }
}
