import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Renders the confirmation / error pages shown after a form is submitted,
 * using the same look as the static pages (web/site.css).
 */
final class Page {

    private Page() {
    }

    /** Escape user input before writing it into HTML. */
    static String esc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(s.length());
        for (char c : s.toCharArray()) {
            switch (c) {
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '&': out.append("&amp;"); break;
                case '"': out.append("&quot;"); break;
                case '\'': out.append("&#39;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }

    /** A link styled as a button. */
    static String button(String href, String label, boolean primary) {
        return "<a class=\"" + (primary ? "btn-main" : "btn-outline") + "\" href=\"" + href + "\">" + label + "</a>";
    }

    /**
     * @param error   true for the red error style, false for the green success style
     * @param icon    Font Awesome icon name without the "fa-" prefix, e.g. "circle-check"
     * @param details label/value pairs to list (values are escaped here), or null
     * @param note    optional highlighted note, or null
     * @param actions HTML for the buttons (see {@link #button})
     */
    static void render(HttpServletResponse response, String title, boolean error, String icon,
            String heading, String message, String[][] details, String note, String actions) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            out.println("<!DOCTYPE html><html lang=\"en\"><head>");
            out.println("<meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
            out.println("<title>" + esc(title) + " · Madanapalli</title>");
            out.println("<link href=\"https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap\" rel=\"stylesheet\">");
            out.println("<link rel=\"stylesheet\" href=\"https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css\">");
            out.println("<link rel=\"stylesheet\" href=\"site.css\">");
            out.println("</head><body class=\"result-page\">");
            out.println("<main class=\"result-card" + (error ? " is-error" : "") + "\">");
            out.println("<div class=\"result-icon\"><i class=\"fa-solid fa-" + icon + "\"></i></div>");
            out.println("<h1>" + esc(heading) + "</h1>");
            out.println("<p>" + esc(message) + "</p>");
            if (details != null && details.length > 0) {
                out.println("<dl class=\"details\">");
                for (String[] row : details) {
                    out.println("<div><dt>" + esc(row[0]) + "</dt><dd>" + esc(row[1]) + "</dd></div>");
                }
                out.println("</dl>");
            }
            if (note != null) {
                out.println("<div class=\"result-note\"><i class=\"fa-solid fa-circle-info\"></i><span>" + esc(note) + "</span></div>");
            }
            out.println("<div class=\"result-actions\">" + actions + "</div>");
            out.println("</main></body></html>");
        }
    }
}
