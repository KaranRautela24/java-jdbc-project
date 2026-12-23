
<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html>
<head>
    <title>CyberWatch | Admin Dashboard</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            padding: 40px;
            background: #080808;
            color: #f5f5f5;
            font-family: sans-serif;
        }

        header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            border-bottom: 1px solid #303030;
            padding-bottom: 20px;
        }

        h1 {
            color: #22c55e;
        }

        .subtitle {
            color: #999;
        }

        .stats {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 18px;
            margin-top: 35px;
        }

        .card {
            background: #121212;
            border: 1px solid #303030;
            border-radius: 8px;
            padding: 25px;
        }

        .number {
            font-size: 32px;
            font-weight: bold;
            margin-top: 15px;
        }

        .label {
            color: #999;
            font-size: 14px;
        }

        .status {
            color: #22c55e;
        }

        @media (max-width: 800px) {
            .stats {
                grid-template-columns: repeat(2, 1fr);
            }
        }

        @media (max-width: 500px) {
            body {
                padding: 20px;
            }

            .stats {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>

<body>

<header>
    <div>
        <h1>CyberWatch</h1>
        <p class="subtitle">Security Operations Center</p>
    </div>

    <div>
        <span class="status">ADMIN</span>
    </div>
</header>

<h2>Security Overview</h2>
<p class="subtitle">
    Welcome, ${sessionScope.username}
</p>

<div class="stats">

    <div class="card">
        <div class="label">Registered Users</div>
        <div class="number">${totalUsers}</div>
    </div>

    <div class="card">
        <div class="label">Failed Logins (24 Hours)</div>
        <div class="number">${failedLogins}</div>
    </div>

    <div class="card">
        <div class="label">Open Incidents</div>
        <div class="number">${openIncidents}</div>
    </div>

    <div class="card">
        <div class="label">Blocked Accounts</div>
        <div class="number">${blockedAccounts}</div>
    </div>

</div>

</body>
</html>
