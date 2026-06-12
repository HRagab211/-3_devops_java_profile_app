<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${dashboard.appName}</title>
    <style>
        :root {
            --bg: #0f172a;
            --panel: #111827;
            --panel-soft: #1f2937;
            --text: #f8fafc;
            --muted: #94a3b8;
            --line: rgba(148, 163, 184, 0.24);
            --green: #22c55e;
            --red: #ef4444;
            --blue: #38bdf8;
            --yellow: #facc15;
        }

        * {
            box-sizing: border-box;
        }

        body {
            margin: 0;
            min-height: 100vh;
            font-family: Inter, Arial, Helvetica, sans-serif;
            color: var(--text);
            background:
                radial-gradient(circle at top left, rgba(56, 189, 248, 0.18), transparent 36rem),
                radial-gradient(circle at bottom right, rgba(34, 197, 94, 0.14), transparent 32rem),
                var(--bg);
        }

        .page {
            width: min(1120px, 92vw);
            margin: 0 auto;
            padding: 54px 0;
        }

        .hero {
            display: grid;
            grid-template-columns: 1.4fr 0.8fr;
            gap: 28px;
            align-items: stretch;
        }

        .card {
            background: linear-gradient(180deg, rgba(17, 24, 39, 0.92), rgba(17, 24, 39, 0.76));
            border: 1px solid var(--line);
            border-radius: 24px;
            box-shadow: 0 24px 80px rgba(0, 0, 0, 0.32);
            padding: 28px;
            backdrop-filter: blur(10px);
        }

        .eyebrow {
            display: inline-flex;
            align-items: center;
            gap: 10px;
            color: var(--blue);
            font-weight: 700;
            letter-spacing: 0.08em;
            text-transform: uppercase;
            font-size: 12px;
        }

        .dot {
            width: 9px;
            height: 9px;
            border-radius: 999px;
            background: var(--blue);
            box-shadow: 0 0 18px var(--blue);
        }

        h1 {
            font-size: clamp(34px, 5vw, 62px);
            line-height: 1.02;
            margin: 20px 0 18px;
            letter-spacing: -0.04em;
        }

        .subtitle {
            color: var(--muted);
            font-size: 18px;
            line-height: 1.7;
            max-width: 760px;
            margin: 0;
        }

        .profile-box {
            margin-top: 28px;
            padding: 22px;
            border: 1px solid var(--line);
            border-radius: 18px;
            background: rgba(31, 41, 55, 0.58);
        }

        .profile-box h2 {
            margin: 0 0 8px;
            font-size: 24px;
        }

        .profile-box p {
            margin: 7px 0;
            color: var(--muted);
            line-height: 1.6;
        }

        .badge {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-width: 88px;
            padding: 8px 12px;
            border-radius: 999px;
            font-weight: 800;
            font-size: 12px;
            letter-spacing: 0.08em;
            text-transform: uppercase;
        }

        .badge-up {
            color: #052e16;
            background: var(--green);
        }

        .badge-down {
            color: #450a0a;
            background: var(--red);
        }

        .badge-soft {
            color: #422006;
            background: var(--yellow);
        }

        .status-list {
            display: grid;
            gap: 16px;
        }

        .status-item {
            padding: 18px;
            border-radius: 18px;
            border: 1px solid var(--line);
            background: rgba(31, 41, 55, 0.58);
        }

        .status-head {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 12px;
            margin-bottom: 12px;
        }

        .status-title {
            font-weight: 800;
            font-size: 17px;
        }

        .status-message {
            color: var(--muted);
            line-height: 1.5;
            overflow-wrap: anywhere;
            margin: 0;
        }

        .meta-grid {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 14px;
            margin-top: 26px;
        }

        .meta {
            padding: 18px;
            border: 1px solid var(--line);
            border-radius: 18px;
            background: rgba(15, 23, 42, 0.58);
        }

        .meta span {
            display: block;
            color: var(--muted);
            font-size: 12px;
            text-transform: uppercase;
            letter-spacing: 0.08em;
            margin-bottom: 8px;
        }

        .meta strong {
            display: block;
            font-size: 15px;
            overflow-wrap: anywhere;
        }

        code {
            color: #e2e8f0;
            background: rgba(15, 23, 42, 0.72);
            border: 1px solid var(--line);
            padding: 2px 8px;
            border-radius: 10px;
        }

        .footer {
            color: var(--muted);
            font-size: 13px;
            text-align: center;
            margin-top: 26px;
        }

        @media (max-width: 860px) {
            .hero, .meta-grid {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
<body>
<main class="page">
    <section class="hero">
        <article class="card">
            <div class="eyebrow"><span class="dot"></span> Maven WAR running on Tomcat</div>
            <h1>${dashboard.appName}</h1>
            <p class="subtitle">
                This is a deployable Java profile application. It renders a real index page, connects to MySQL,
                uses Memcached to cache the page hit counter, and checks RabbitMQ messaging from the dashboard.
            </p>

            <div class="profile-box">
                <h2>${dashboard.profileFullName}</h2>
                <p><strong>Role:</strong> ${dashboard.profileRoleTitle}</p>
                <p><strong>Stack:</strong> ${dashboard.profileStackSummary}</p>
            </div>
        </article>

        <aside class="card status-list">
            <div class="status-item">
                <div class="status-head">
                    <div class="status-title">MySQL</div>
                    <span class="badge ${dashboard.database.up ? 'badge-up' : 'badge-down'}">${dashboard.database.up ? 'UP' : 'DOWN'}</span>
                </div>
                <p class="status-message">${dashboard.database.message}</p>
                <p class="status-message"><code>${dashboard.dbEndpoint}</code></p>
            </div>

            <div class="status-item">
                <div class="status-head">
                    <div class="status-title">Memcached</div>
                    <span class="badge ${dashboard.cache.up ? 'badge-up' : 'badge-down'}">${dashboard.cache.up ? 'UP' : 'DOWN'}</span>
                </div>
                <p class="status-message">${dashboard.cache.message}</p>
                <p class="status-message"><code>${dashboard.memcachedEndpoint}</code></p>
            </div>

            <div class="status-item">
                <div class="status-head">
                    <div class="status-title">RabbitMQ</div>
                    <span class="badge ${dashboard.messaging.up ? 'badge-up' : 'badge-down'}">${dashboard.messaging.up ? 'UP' : 'DOWN'}</span>
                </div>
                <p class="status-message">${dashboard.messaging.message}</p>
                <p class="status-message"><code>${dashboard.rabbitmqEndpoint}</code></p>
            </div>

            <div class="status-item">
                <div class="status-head">
                    <div class="status-title">Cache Event</div>
                    <span class="badge badge-soft">${dashboard.cache.event}</span>
                </div>
                <p class="status-message">Index page hits from cache key: <strong>${dashboard.cache.indexHits}</strong></p>
            </div>

            <div class="status-item">
                <div class="status-head">
                    <div class="status-title">Queue Event</div>
                    <span class="badge badge-soft">${dashboard.messaging.event}</span>
                </div>
                <p class="status-message">RabbitMQ queue: <strong>${dashboard.messaging.queueName}</strong></p>
                <p class="status-message">Messages before health publish: <strong>${dashboard.messaging.queueMessageCount}</strong></p>
            </div>
        </aside>
    </section>

    <section class="meta-grid">
        <div class="meta"><span>Environment</span><strong>${dashboard.appEnvironment}</strong></div>
        <div class="meta"><span>Server</span><strong>${dashboard.serverInfo}</strong></div>
        <div class="meta"><span>Java</span><strong>${dashboard.javaVersion}</strong></div>
        <div class="meta"><span>Rendered At</span><strong>${dashboard.renderedAt}</strong></div>
    </section>

    <div class="footer">
        Root URL opens this index page. No API endpoint is required for the first test.
    </div>
</main>
</body>
</html>
