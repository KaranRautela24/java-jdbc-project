
<%@ page contentType="text/html;charset=UTF-8" %>

<%@ page import="com.cyberwatch.AdminDAO" %>
<%!
    private String escapeHtml(String value) {
        if (value == null) return "<span class='label'>NULL</span>";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>
<%
    AdminDAO.LogPage logs = (AdminDAO.LogPage) request.getAttribute("logPage");
    if (logs == null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>CyberWatch | Admin Dashboard</title>
    <link rel="stylesheet" href="operations.css">

</head>
<body class="dashboard">
<aside>
    <%@ include file="WEB-INF/brand.jspf" %>
    <nav aria-label="Dashboard">
        <span class="group">Monitoring</span>
        <a href="#traffic" data-panel="traffic"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z"/></svg>Overview</a>
        <a href="#risk" data-panel="risk"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h4l3-8 4 16 3-8h4"/></svg>Account risk</a>
        <a href="#cases" data-panel="cases"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M10 18a7 7 0 1 1 0-14 7 7 0 0 1 0 14 M15 16l6 6"/></svg>Investigations</a>
        <a href="#locations" data-panel="locations"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 22a10 10 0 1 1 0-20 10 10 0 0 1 0 20 M2 12h20 M12 2q-9 10 0 20 9-10 0-20"/></svg>Source IPs</a>
        <span class="group">Administration</span>
        <a href="#accounts" data-panel="accounts"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9 12a4 4 0 1 1 0-8 4 4 0 0 1 0 8 M2 21v-2q0-4 7-4t7 4v2 M16 5q6 3 0 6 M18 15q4 0 4 6"/></svg>Accounts</a>
        <a href="#logs" data-panel="logs"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 3h14v18H5z M9 8h6 M9 12h6 M9 16h4"/></svg>Security logs</a>
        <a href="#devices" data-panel="devices"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M2 4h20v13H2z M8 21h8 M12 17v4"/></svg>Sessions</a>
    </nav>
    <div class="identity">
        <div><strong><%= escapeHtml((String) session.getAttribute("username")) %></strong>
        <small>Administrator</small></div>
        <%@ include file="WEB-INF/logout.jspf" %>
    </div>
</aside>
<main>
    <header class="toolbar">
        <h1 id="title">Overview</h1>
        <button id="refresh">Refresh</button>
        <a class="primary" href="operations?action=report"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3v12m-5-5 5 5 5-5M4 16v5h16v-5"/></svg>Export PDF</a>
    </header>
    <p role="status" id="feed">Checking for incidents…</p>
<div class="stats">

    <div class="card">
        <div class="label">Registered users</div>
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9 12a4 4 0 1 1 0-8 4 4 0 0 1 0 8 M2 21v-2q0-4 7-4t7 4v2 M16 5q6 3 0 6 M18 15q4 0 4 6"/></svg>
        <div class="number" data-stat="totalUsers">${requestScope.stats.totalUsers()}</div>
    </div>

    <div class="card">
        <div class="label">Failed logins · 24h</div>
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h4l3-8 4 16 3-8h4"/></svg>
        <div class="number" data-stat="failedLogins">${requestScope.stats.failedLogins()}</div>
    </div>

    <div class="card">
        <div class="label">Open incidents</div>
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M10 18a7 7 0 1 1 0-14 7 7 0 0 1 0 14 M15 16l6 6"/></svg>
        <div class="number" data-stat="openIncidents">${requestScope.stats.openIncidents()}</div>
    </div>

    <div class="card">
        <div class="label">Blocked accounts</div>
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 10h14v11H5z M8 10V7a4 4 0 0 1 8 0v3 M12 14v3"/></svg>
        <div class="number" data-stat="blockedAccounts">${requestScope.stats.blockedAccounts()}</div>
    </div>

</div>

<%@ include file="WEB-INF/operations.jspf" %>
<%@ include file="WEB-INF/accounts.jspf" %>

<section id="logs">
    <h2>Security logs</h2>
    <nav aria-label="Security log type">
        <% for (AdminDAO.SecurityLog type : AdminDAO.SecurityLog.values()) { %>
            <a href="?log=<%= type.name() %>#logs" <%= type == logs.log() ? "aria-current='page'" : "" %>><%= type.title %></a>
        <% } %>
    </nav>
    <div class="card records" tabindex="0">
        <table aria-label="<%= logs.log().title %>">
            <thead><tr>
                <% for (String column : logs.log().columns) { %>
                    <th scope="col"><%= Character.toUpperCase(column.charAt(0)) + column.substring(1).replace('_', ' ') %></th>
                <% } %>
            </tr></thead>
            <tbody>
                <% if (logs.rows().isEmpty()) { %>
                    <tr><td colspan="<%= logs.log().columns.size() %>">No records on this page.</td></tr>
                <% } %>
                <% for (String[] row : logs.rows()) { %>
                    <tr>
                        <% for (int i = 0; i < row.length; i++) {
                            String column = logs.log().columns.get(i);
                            boolean detail = column.equals("description") || column.contains("reason");
                        %>
                            <td class="<%= detail ? "detail" : "" %>"><%= escapeHtml(row[i]) %></td>
                        <% } %>
                    </tr>
                <% } %>
            </tbody>
        </table>
    </div>
    <nav aria-label="Log pages">
        <% if (logs.number() > 1) { %>
            <a href="?log=<%= logs.log() %>&amp;page=<%= logs.number() - 1 %>#logs">Previous</a>
        <% } %>
        <span>Page <%= logs.number() %> · Newest first</span>
        <% if (logs.hasNext()) { %>
            <a href="?log=<%= logs.log() %>&amp;page=<%= logs.number() + 1 %>#logs">Next</a>
        <% } %>
    </nav>
</section>

</main>
</body>
</html>
