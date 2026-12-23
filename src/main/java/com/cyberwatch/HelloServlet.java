
package com.cyberwatch;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/hello")
public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<html>");
        out.println("<head><title>CyberWatch</title></head>");
        out.println("<body style='background:#080808;color:#22c55e;"
                + "font-family:sans-serif;text-align:center;padding:80px;'>");

        out.println("<h1>CyberWatch</h1>");
        out.println("<h2>Servlet is working!</h2>");
        out.println("<p>Your first Java Servlet is running successfully.</p>");

        out.println("</body>");
        out.println("</html>");
    }
}
