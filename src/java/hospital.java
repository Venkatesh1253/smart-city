import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Patient registration form (hospitals.html) -> stores the patient in the "hospitals" table.
 *
 * @author iiit
 */
public class hospital extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("pat_name");
        String disease = request.getParameter("pat_disesase");
        String mobile = request.getParameter("pat_mobile");
        String dob = request.getParameter("pat_dob");
        String symptoms = request.getParameter("pat_symptoms");
        String hospitalName = request.getParameter("pat_hospital");

        try (Connection con = Db.connect();
             PreparedStatement insert = con.prepareStatement("INSERT INTO hospitals VALUES (?, ?, ?, ?, ?, ?)")) {
            insert.setString(1, name);
            insert.setString(2, disease);
            insert.setString(3, mobile);
            insert.setString(4, dob);
            insert.setString(5, symptoms);
            insert.setString(6, hospitalName);
            insert.executeUpdate();
        } catch (SQLException e) {
            throw new ServletException("Could not save patient registration", e);
        }

        Page.render(response, "Patient registered", false, "hospital-user",
                "Patient registered",
                "The patient has been registered with " + hospitalName + ".",
                new String[][]{
                    {"Patient name", name},
                    {"Illness / condition", disease},
                    {"Mobile", mobile},
                    {"Date of birth", dob},
                    {"Symptoms", symptoms},
                    {"Hospital", hospitalName}
                },
                "Take a screenshot of this page and show it at the hospital. Wishing you a speedy recovery!",
                Page.button("home.html", "Back to home", true)
                + Page.button("hospitals.html", "Hospitals", false));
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
        return "Patient registration";
    }
}
