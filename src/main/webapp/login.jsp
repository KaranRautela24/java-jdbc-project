
<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <title>CyberWatch | Login</title>

    <style>
        body {
            background: #080808;
            color: #f5f5f5;
            font-family: sans-serif;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            margin: 0;
        }

        .login-box {
            background: #121212;
            border: 1px solid #303030;
            border-radius: 8px;
            padding: 35px;
            width: 320px;
        }

        h1 {
            color: #22c55e;
        }

        input {
            width: 100%;
            box-sizing: border-box;
            padding: 12px;
            margin: 10px 0;
            background: #0c0c0c;
            color: white;
            border: 1px solid #303030;
            border-radius: 6px;
        }

        button {
            width: 100%;
            padding: 12px;
            margin-top: 15px;
            background: #22c55e;
            border: none;
            border-radius: 6px;
            font-weight: bold;
            cursor: pointer;
        }

        .error {
            color: #f87171;
        }
    </style>
</head>

<body>

<div class="login-box">

    <h1>CyberWatch</h1>
    <p>Sign in to your account</p>

    <p class="error">${requestScope.error}</p>

    <form action="${pageContext.request.contextPath}/login"
          method="post">

        <input type="text"
               name="username"
               placeholder="Username"
               required>

        <input type="password"
               name="password"
               placeholder="Password"
               required>

        <button type="submit">Sign In</button>

    </form>

</div>

</body>
</html>
