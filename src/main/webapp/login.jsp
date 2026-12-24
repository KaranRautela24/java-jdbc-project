<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>CyberWatch | Account</title>
    <link rel="stylesheet" href="operations.css">
</head>
<body class="auth">
<% if (session.getAttribute("userId") != null) { %>
    <main class="account-home">
        <header class="toolbar">
            <%@ include file="WEB-INF/brand.jspf" %>
            <%@ include file="WEB-INF/logout.jspf" %>
        </header>
        <%@ include file="WEB-INF/devices.jspf" %>
    </main>
<% } else { %>
    <main class="login card">
        <%@ include file="WEB-INF/brand.jspf" %>
        <h1>Sign in</h1>
        <p class="subtitle">Access your security workspace.</p>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <% if (session.getAttribute("loginToken") == null) {
                session.setAttribute("loginToken", java.util.UUID.randomUUID().toString());
            } %>
            <input type="hidden" name="loginToken" value="${sessionScope.loginToken}">
            <label>Username<input name="username" autocomplete="username" required autofocus></label>
            <label>Password<input name="password" type="password" autocomplete="current-password" required></label>
            <p class="error" role="alert">${requestScope.error}</p>
            <button class="primary">Sign in</button>
        </form>
    </main>
<% } %>
</body>
</html>
