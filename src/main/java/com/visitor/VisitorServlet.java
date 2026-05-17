package com.visitor;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/visit")
public class VisitorServlet extends HttpServlet {

    Connection con = null;

    public void init() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://127.0.0.1:3306/visitor_db",
                    "root",
                    "shivji1"
            );

            System.out.println("Database Connected Successfully");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();

        if (con == null) {
            out.println("<h2 style='color:red;'>Database Connection Failed ❌</h2>");
            return;
        }

        try {

            Statement st = con.createStatement();

            String name = request.getParameter("username");

            if (name == null || name.trim().isEmpty()) {
                name = "Guest";
            }

            int count = 1;

            ResultSet rs = st.executeQuery(
                    "SELECT * FROM visitors WHERE username='" + name + "'"
            );

            if (rs.next()) {
                count = rs.getInt("visit_count") + 1;

                st.executeUpdate(
                        "UPDATE visitors SET visit_count=" + count +
                                " WHERE username='" + name + "'"
                );

            } else {
                st.executeUpdate(
                        "INSERT INTO visitors(username, visit_count) " +
                                "VALUES('" + name + "',1)"
                );
            }

            ResultSet totalRs = st.executeQuery(
                    "SELECT SUM(visit_count) AS total FROM visitors"
            );

            int total = 0;

            if (totalRs.next()) {
                total = totalRs.getInt("total");
            }

            out.println("<html><body style='font-family:Arial;background:linear-gradient(to right,#4facfe,#00f2fe);'>");

            out.println("<div style='width:500px;margin:auto;margin-top:100px;background:white;padding:30px;border-radius:15px;text-align:center;'>");

            out.println("<h1>Smart Visitor Management System</h1>");

            out.println("<h2>Welcome " + name + "</h2>");

            out.println("<h3>Your Visit Count: " + count + "</h3>");

            out.println("<h3>Total Visits: " + total + "</h3>");

            out.println("<p>Time: " + new Date() + "</p>");

            out.println("</div></body></html>");

        } catch (Exception e) {
            e.printStackTrace();
            out.println("<h3 style='color:red;'>Error: " + e.getMessage() + "</h3>");
        }
    }

    public void destroy() {
        try {
            if (con != null) con.close();
            System.out.println("DB Connection Closed");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}