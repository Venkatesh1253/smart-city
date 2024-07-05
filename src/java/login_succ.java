/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author iiit
 */
public class login_succ extends HttpServlet {

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, ClassNotFoundException, SQLException {
        response.setContentType("text/html;charset=UTF-8");
        String email=request.getParameter("email1");
         String password=request.getParameter("pass1");
         Class.forName("com.mysql.cj.jdbc.Driver");                
         Connection con=(Connection) DriverManager.getConnection("jdbc:mysql://localhost:3306/se_project","root","iiits123");
         Statement st1=con.createStatement();
        
     String query1="select count(*) from register where email='"+email+"';";
     ResultSet res1=st1.executeQuery(query1);
     res1.next();
     int status=0;
     int count=0;
     count=res1.getInt(1);
     if(count!=0){
         String query2="select count(*) from register where pass='"+password+"';";
         ResultSet res2=st1.executeQuery(query2);
         res2.next();
         status=res2.getInt(1);
         if(status!=0){
         response.sendRedirect("home.html");
         }
     }
     else{
         
     }
   
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet login_succ</title>");            
            out.println("</head>");
            out.println("<body style=\"background-color:green;\">");
             if(status==0){
                out.println("<h1 style=\"margin-top:200px; margin-left:200px; color:white;\" >Email and password are not matched.login again or Register into the page</h1> <form action=\"register.html\" ><button type=\"submit\" style=\"height:30px; width:100px; margin-left:500px;\" >Register</button></form> <form action=\"login.html\" ><br><button type=\"submit\" style=\"height:30px; width:100px; margin-left:500px;\" >Login</button></form> ");
            }
             
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(login_succ.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(login_succ.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            processRequest(request, response);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(login_succ.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(login_succ.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
