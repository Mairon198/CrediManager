<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="util.Web"%>
<%
    String ctx = request.getContextPath();
    Object errorAttr = request.getAttribute("error");
    boolean sesionCerrada = "1".equals(request.getParameter("salida")) || "1".equals(request.getParameter("salir"));
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión | CrediManager</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" rel="stylesheet">
    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            min-height: 100vh;
            font-family: 'Plus Jakarta Sans', system-ui, -apple-system, sans-serif;
            background:
                radial-gradient(circle at 52% 45%, #22302a 0%, #151b18 48%, #0b0e0c 100%);
            display: grid;
            place-items: center;
            padding: 24px 16px;
            position: relative;
            overflow-x: hidden;
            color: #e4efe8;
        }

        /* Reflejo suave de piso */
        body::after {
            content: "";
            position: fixed;
            left: 0;
            right: 0;
            bottom: 0;
            height: 22vh;
            background: linear-gradient(180deg, transparent 0%, rgba(52, 211, 153, 0.05) 55%, rgba(6, 9, 7, 0.7) 100%);
            pointer-events: none;
        }

        /* Tarjeta central translúcida con destellos laterales */
        .glass-card {
            position: relative;
            z-index: 2;
            width: min(390px, 94vw);
            padding: 44px 36px 40px;
            border-radius: 38px;
            background: linear-gradient(165deg, rgba(40, 52, 45, 0.72) 0%, rgba(22, 28, 25, 0.86) 100%);
            backdrop-filter: blur(18px);
            -webkit-backdrop-filter: blur(18px);
            border: 1.5px solid rgba(52, 211, 153, 0.28);
            box-shadow:
                0 28px 65px rgba(0, 0, 0, 0.6),
                inset 0 1px 1px rgba(255, 255, 255, 0.12);
        }

        /* Destello de luz izquierdo */
        .glass-card::before {
            content: "";
            position: absolute;
            left: -2px;
            top: 28%;
            width: 3px;
            height: 92px;
            border-radius: 999px;
            background: linear-gradient(180deg, transparent, #6ee7b7, #ffffff, #6ee7b7, transparent);
            box-shadow: 0 0 18px 4px rgba(52, 211, 153, 0.7);
            pointer-events: none;
        }

        /* Destello de luz derecho */
        .glass-card::after {
            content: "";
            position: absolute;
            right: -2px;
            bottom: 20%;
            width: 3px;
            height: 105px;
            border-radius: 999px;
            background: linear-gradient(180deg, transparent, #6ee7b7, #ffffff, #6ee7b7, transparent);
            box-shadow: 0 0 20px 5px rgba(52, 211, 153, 0.75);
            pointer-events: none;
        }

        /* Círculo superior e identidad de CrediManager */
        .brand-header {
            text-align: center;
            margin-bottom: 28px;
        }

        .icon-circle {
            width: 96px;
            height: 96px;
            margin: 0 auto 16px;
            border-radius: 50%;
            border: 2px solid #34d399;
            background: radial-gradient(circle, rgba(52, 211, 153, 0.12) 0%, rgba(6, 30, 20, 0.3) 100%);
            box-shadow:
                0 0 24px rgba(52, 211, 153, 0.22),
                inset 0 0 16px rgba(52, 211, 153, 0.12);
            display: grid;
            place-items: center;
            color: #6ee7b7;
            font-size: 40px;
        }

        .app-title {
            font-size: 26px;
            font-weight: 800;
            letter-spacing: -0.5px;
            color: #ffffff;
            line-height: 1.15;
        }

        .app-title span {
            color: #6ee7b7;
            font-weight: 600;
        }

        .app-subtitle {
            margin-top: 5px;
            font-size: 11px;
            font-weight: 600;
            letter-spacing: 2px;
            text-transform: uppercase;
            color: rgba(209, 250, 229, 0.62);
        }

        /* Mensajes de error o salida */
        .alert-glass {
            padding: 10px 13px;
            border-radius: 10px;
            font-size: 12.5px;
            font-weight: 500;
            margin-bottom: 16px;
            display: flex;
            align-items: center;
            gap: 8px;
            line-height: 1.4;
        }

        .alert-error {
            background: rgba(220, 38, 38, 0.25);
            border: 1px solid rgba(252, 165, 165, 0.45);
            color: #fee2e2;
        }

        .alert-success {
            background: rgba(16, 185, 129, 0.22);
            border: 1px solid rgba(110, 231, 183, 0.45);
            color: #d1fae5;
        }

        /* Barras de entrada oscuras */
        .input-bar {
            display: flex;
            align-items: center;
            height: 48px;
            background: rgba(9, 13, 11, 0.72);
            border: 1px solid rgba(52, 211, 153, 0.16);
            border-radius: 6px;
            padding: 0 14px;
            margin-bottom: 14px;
            transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
        }

        .input-bar:focus-within {
            border-color: #34d399;
            background: rgba(7, 10, 8, 0.92);
            box-shadow: 0 0 14px rgba(52, 211, 153, 0.22);
        }

        .input-bar i.lead-icon {
            color: #a7d8c0;
            font-size: 17px;
            margin-right: 13px;
            flex-shrink: 0;
        }

        .input-bar input {
            width: 100%;
            border: 0;
            outline: none;
            background: transparent;
            color: #ffffff;
            font-family: inherit;
            font-size: 14px;
            font-weight: 500;
        }

        .input-bar input::placeholder {
            color: rgba(200, 225, 212, 0.55);
            font-weight: 400;
        }

        /* Evitar fondo blanco del autocompletado del navegador */
        .input-bar input:-webkit-autofill,
        .input-bar input:-webkit-autofill:focus {
            -webkit-text-fill-color: #ffffff;
            -webkit-box-shadow: 0 0 0px 1000px #0d120f inset;
            transition: background-color 5000s ease-in-out 0s;
        }

        .btn-eye {
            border: 0;
            background: transparent;
            color: rgba(200, 225, 212, 0.7);
            cursor: pointer;
            font-size: 16px;
            padding: 4px;
            margin-left: 6px;
            display: grid;
            place-items: center;
        }

        .btn-eye:hover {
            color: #ffffff;
        }

        /* Fila intermedia: Recordarme / Olvidé contraseña */
        .meta-row {
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin: 6px 2px 24px;
            font-size: 11.5px;
            color: rgba(220, 235, 227, 0.8);
        }

        .remember-label {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            cursor: pointer;
            user-select: none;
        }

        .remember-label input {
            accent-color: #059669;
            width: 14px;
            height: 14px;
            cursor: pointer;
        }

        .forgot-link {
            color: rgba(220, 235, 227, 0.78);
            font-style: italic;
            text-decoration: none;
            transition: color 0.15s ease;
        }

        .forgot-link:hover {
            color: #ffffff;
            text-decoration: underline;
        }

        /* Botón principal degradado */
        .btn-login {
            width: 100%;
            height: 48px;
            border: 1px solid rgba(110, 231, 183, 0.3);
            border-radius: 10px;
            background: linear-gradient(90deg, #064e3b 0%, #047857 55%, #059669 100%);
            color: #ffffff;
            font-family: inherit;
            font-size: 13px;
            font-weight: 700;
            letter-spacing: 1.8px;
            text-transform: uppercase;
            cursor: pointer;
            box-shadow: 0 10px 24px rgba(0, 0, 0, 0.45);
            transition: transform 0.16s ease, box-shadow 0.16s ease, filter 0.16s ease;
        }

        .btn-login:hover {
            filter: brightness(1.12);
            transform: translateY(-1px);
            box-shadow: 0 14px 28px rgba(5, 150, 105, 0.38);
        }

        .btn-login:active {
            transform: translateY(0);
        }

        @media (max-width: 420px) {
            .glass-card {
                padding: 36px 24px 32px;
                border-radius: 30px;
            }
            .icon-circle {
                width: 84px;
                height: 84px;
                font-size: 34px;
            }
        }
    </style>
</head>
<body>

    <main class="glass-card">
        <div class="brand-header">
            <div class="icon-circle">
                <i class="bi bi-wallet2"></i>
            </div>
            <h1 class="app-title">Credi<span>Manager</span></h1>
            <p class="app-subtitle">Sistema de Créditos</p>
        </div>

        <% if (errorAttr != null) { %>
            <div class="alert-glass alert-error" role="alert">
                <i class="bi bi-exclamation-circle-fill"></i>
                <span><%=Web.esc(errorAttr)%></span>
            </div>
        <% } %>

        <% if (sesionCerrada) { %>
            <div class="alert-glass alert-success" role="status">
                <i class="bi bi-check-circle-fill"></i>
                <span>Sesión cerrada correctamente.</span>
            </div>
        <% } %>

        <form method="post" action="<%=ctx%>/login" id="loginForm" autocomplete="on">
            <div class="input-bar">
                <i class="bi bi-person-fill lead-icon"></i>
                <input type="text" id="usuario" name="usuario" required maxlength="30"
                       placeholder="Usuario" autocomplete="username" autofocus>
            </div>

            <div class="input-bar">
                <i class="bi bi-lock-fill lead-icon"></i>
                <input type="password" id="contrasena" name="contrasena" required
                       placeholder="••••••••••••" autocomplete="current-password">
                <button type="button" class="btn-eye" id="verClave" aria-label="Mostrar contraseña">
                    <i class="bi bi-eye" id="iconoClave"></i>
                </button>
            </div>

            <div class="meta-row">
                <label class="remember-label">
                    <input type="checkbox" id="recordarUsuario">
                    <span>Recordarme</span>
                </label>
                <a href="#" class="forgot-link" id="olvidoClave">¿Olvidaste tu clave?</a>
            </div>

            <button type="submit" class="btn-login">Iniciar sesión</button>
        </form>
    </main>

    <script>
        (function () {
            const inputUsuario = document.getElementById('usuario');
            const inputClave = document.getElementById('contrasena');
            const chkRecordar = document.getElementById('recordarUsuario');
            const guardado = localStorage.getItem('cm_usuario');

            if (guardado) {
                inputUsuario.value = guardado;
                chkRecordar.checked = true;
                inputClave.focus();
            }

            document.getElementById('loginForm').addEventListener('submit', function () {
                if (chkRecordar.checked && inputUsuario.value.trim()) {
                    localStorage.setItem('cm_usuario', inputUsuario.value.trim());
                } else {
                    localStorage.removeItem('cm_usuario');
                }
            });

            document.getElementById('verClave').addEventListener('click', function () {
                const icono = document.getElementById('iconoClave');
                const mostrar = inputClave.type === 'password';
                inputClave.type = mostrar ? 'text' : 'password';
                icono.className = mostrar ? 'bi bi-eye-slash' : 'bi bi-eye';
            });

            document.getElementById('olvidoClave').addEventListener('click', function (e) {
                e.preventDefault();
                alert('Solicita al Administrador del sistema el restablecimiento o desbloqueo de tu cuenta en el módulo Usuarios.');
            });
        })();
    </script>
</body>
</html>
