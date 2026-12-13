import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Sign-up form (register.html) -> stores the user in the "register" table,
 * then sends them to the login page.
 *
 * @author iiit
 */
public class register_succ extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String uname = request.getParameter("uname");
        String email = request.getParameter("email");
        String pass = request.getParameter("pass");
        uname = uname == null ? "" : uname.trim();
        email = email == null ? "" : email.trim();

        boolean emailTaken;
        boolean nameTaken;
        try (Connection con = Db.connect()) {
            // Usernames must be unique too, because users can log in with either one
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT SUM(email = ?), SUM(uname = ?) FROM register WHERE email = ? OR uname = ?")) {
                check.setString(1, email);
                check.setString(2, uname);
                check.setString(3, email);
                check.setString(4, uname);
                try (ResultSet rs = check.executeQuery()) {
                    rs.next();
                    emailTaken = rs.getInt(1) > 0;
                    nameTaken = rs.getInt(2) > 0;
                }
            }
            if (!emailTaken && !nameTaken) {
                try (PreparedStatement insert = con.prepareStatement("INSERT INTO register VALUES (?, ?, ?)")) {
                    insert.setString(1, uname);
                    insert.setString(2, email);
                    insert.setString(3, Passwords.hash(pass));   // never store the plain password
                    insert.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Could not register user", e);
        }

        if (emailTaken) {
            Page.render(response, "Email already registered", true, "envelope-circle-check",
                    "Email already registered",
                    "An account with " + email + " already exists. Log in instead, or use a different email.",
                    null, null,
                    Page.button("login.html", "Log in", true)
                    + Page.button("register.html", "Use another email", false));
        } else if (nameTaken) {
            Page.render(response, "Username taken", true, "user-xmark",
                    "Username already taken",
                    "Someone is already using the username \"" + uname + "\". Please choose a different one.",
                    null, null,
                    Page.button("register.html", "Choose another username", true)
                    + Page.button("login.html", "Log in", false));
        } else {
            response.sendRedirect("login.html");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    public String getServletInfo() {
        return "User registration";
    }
}
