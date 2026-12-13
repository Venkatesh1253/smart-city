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
 * College admission form (education.html) -> stores the student in the "colleges" table.
 *
 * @author iiit
 */
public class colleges extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("stu_name");
        String father = request.getParameter("stu_father");
        String dob = request.getParameter("stu_dob");
        String branch = request.getParameter("stu_class");
        String college = request.getParameter("stu_college");
        String email = request.getParameter("stu_email");

        boolean alreadyRegistered;
        try (Connection con = Db.connect()) {
            try (PreparedStatement check = con.prepareStatement("SELECT COUNT(*) FROM colleges WHERE stu_email = ?")) {
                check.setString(1, email);
                try (ResultSet rs = check.executeQuery()) {
                    rs.next();
                    alreadyRegistered = rs.getInt(1) > 0;
                }
            }
            if (!alreadyRegistered) {
                try (PreparedStatement insert = con.prepareStatement("INSERT INTO colleges VALUES (?, ?, ?, ?, ?, ?)")) {
                    insert.setString(1, name);
                    insert.setString(2, father);
                    insert.setString(3, email);
                    insert.setString(4, dob);
                    insert.setString(5, branch);
                    insert.setString(6, college);
                    insert.executeUpdate();
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Could not save college admission", e);
        }

        if (alreadyRegistered) {
            Page.render(response, "Already registered", true, "circle-exclamation",
                    "Already registered",
                    "A student with this email address has already applied to a college.",
                    null, null,
                    Page.button("education.html#colleges", "Back to colleges", true)
                    + Page.button("home.html", "Home", false));
            return;
        }

        Page.render(response, "Application received", false, "circle-check",
                "Application received",
                "The student has been registered for college admission.",
                new String[][]{
                    {"Student name", name},
                    {"Father's name", father},
                    {"Email", email},
                    {"Date of birth", dob},
                    {"Branch / year", branch},
                    {"College", college}
                },
                "Take a screenshot of this page and visit the college to complete the admission.",
                Page.button("home.html", "Back to home", true)
                + Page.button("education.html#colleges", "Colleges", false));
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
        return "College admission";
    }
}
