package com.cyberwatch;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import javax.imageio.ImageIO;

@WebServlet("/operations")
public class OperationsServlet extends HttpServlet {
    private final ObjectMapper json = new ObjectMapper();

    @Override protected void doGet(HttpServletRequest req,HttpServletResponse res) throws IOException {
        handle(req,res,false);
    }

    @Override protected void doPost(HttpServletRequest req,HttpServletResponse res) throws IOException {
        handle(req,res,true);
    }

    private void handle(HttpServletRequest req,HttpServletResponse res,boolean post) throws IOException {
        res.setHeader("Cache-Control","no-store");
        req.setCharacterEncoding("UTF-8");
        HttpSession s = req.getSession(false);
        if (s==null || !(s.getAttribute("userId") instanceof Integer user)) {
            res.sendError(401);
            return;
        }
        if (post && (!(s.getAttribute("logoutToken") instanceof String token)
                || !token.equals(req.getHeader("X-CSRF-Token")))) {
            res.sendError(403);
            return;
        }
        String action = req.getParameter("action");
        String id = req.getParameter("id");
        if (action==null) { res.sendError(400); return; }
        if (!"ADMIN".equals(s.getAttribute("role")) && !action.equals("devices") && !action.equals("revoke")) {
            res.sendError(403);
            return;
        }
        try {
            if (post) {
                switch (action) {
                    case "decoy" -> Ops.decoy(req.getParameter("name"));
                    case "note" -> Ops.note(user,Integer.parseInt(id),req.getParameter("status"),req.getParameter("note"));
                    case "revoke" -> Ops.revoke(user,Long.parseLong(id));
                    default -> { res.sendError(400); return; }
                }
                res.setStatus(204);
                return;
            }
            if ("report".equals(action)) {
                res.setContentType("application/pdf");
                res.setHeader("Content-Disposition","attachment; filename=CyberWatch.pdf");
                SecurityReport.write(Overview.load(),res.getOutputStream());
                return;
            }
            if ("map".equals(action)) {
                res.setContentType("image/png");
                ImageIO.write(ThreatMap.render(Overview.recentSources()),"png",res.getOutputStream());
                return;
            }
            Object result = switch (action) {
                case "overview" -> Overview.load();
                case "alerts" -> Overview.alerts(Long.parseLong(id));
                case "timeline" -> Ops.timeline(Integer.parseInt(id));
                case "devices" -> Ops.devices(user,(String)s.getAttribute("deviceToken"));
                default -> throw new IllegalArgumentException();
            };
            res.setContentType("application/json");
            json.writeValue(res.getOutputStream(),result);
        } catch (IllegalArgumentException e) {
            res.sendError(400);
        } catch (SQLException e) {
            log("Unable to process security operation",e);
            res.sendError(409);
        }
    }
}
