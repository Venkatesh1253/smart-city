import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Login form (login.html). The user can type either their email or their username.
 * Success -> starts a session and goes to home.html, failure -> login_failed.html.
 *
 * @author iiit
 */
public class login_succ extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String login = request.getParameter("email1");     // email or username
        String password = request.getParameter("pass1");
        login = login == null ? "" : login.trim();

        // Emails always contain '@'; usernames never do (register.html only allows letters and spaces)
        String column = login.contains("@") ? "email" : "uname";

        String name = null;
        String email = null;
        try (Connection con = Db.connect()) {
            String stored = null;
            int matches = 0;
            try (PreparedStatement st = con.prepareStatement(
                    "SELECT uname, email, pass FROM register WHERE " + column + " = ? LIMIT 2")) {
                st.setString(1, login);
                try (ResultSet rs = st.executeQuery()) {
                    while (rs.next()) {
                        matches++;
                        name = rs.getString(1);
                        email = rs.getString(2);
                        stored = rs.getString(3);
                    }
                }
            }

            boolean valid;
            if (matches != 1) {
                // No account, or (for old data) two accounts share this username: don't guess which one
                valid = false;
            } else if (Passwords.isHashed(stored)) {
                valid = Passwords.verify(password, stored);
            } else {
                // Account created before passwords were hashed: compare once, then upgrade it to a hash.
                valid = stored != null && stored.equals(password);
                if (valid) {
                    try (PreparedStatement up = con.prepareStatement("UPDATE register SET pass = ? WHERE email = ?")) {
                        up.setString(1, Passwords.hash(password));
                        up.setString(2, email);
                        up.executeUpdate();
                    }
                }
            }
            if (!valid) {
                name = null;
            }
        } catch (SQLException e) {
            throw new ServletException("Could not check login", e);
        }

        if (name == null) {
            response.sendRedirect("login_failed.html");
            return;
        }

        // New session id on login (prevents session fixation)
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(AuthFilter.USER_NAME, name);
        session.setAttribute(AuthFilter.USER_EMAIL, email);
        response.sendRedirect("home.html");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect("login.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "Login";
    }
}
