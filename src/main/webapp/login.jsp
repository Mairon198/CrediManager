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
                radial-gradient(circle at 52% 45%, #0d4a80 0%, #07284a 45%, #041529 100%);
            display: grid;
            place-items: center;
            padding: 24px 16px;
            position: relative;
            overflow-x: hidden;
            color: #e2f1ff;
        }

        /* Reflejo suave de piso como en la imagen de referencia */
        body::after {
            content: "";
            position: fixed;
            left: 0;
            right: 0;
            bottom: 0;
            height: 22vh;
            background: linear-gradient(180deg, transparent 0%, rgba(76, 201, 255, 0.08) 55%, rgba(4, 20, 38, 0.65) 100%);
            pointer-events: none;
        }

        /* Tarjeta central translúcida con destellos laterales */
        .glass-card {
            position: relative;
            z-index: 2;
            width: min(390px, 94vw);
            padding: 44px 36px 40px;
            border-radius: 38px;
            background: linear-gradient(165deg, rgba(21, 97, 163, 0.58) 0%, rgba(8, 56, 108, 0.72) 100%);
            backdrop-filter: blur(18px);
            -webkit-backdrop-filter: blur(18px);
            border: 1.5px solid rgba(94, 204, 255, 0.38);
            box-shadow:
                0 28px 65px rgba(2, 12, 27, 0.65),
                inset 0 1px 1px rgba(255, 255, 255, 0.22);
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
            background: linear-gradient(180deg, transparent, #7ee0ff, #ffffff, #7ee0ff, transparent);
            box-shadow: 0 0 18px 4px rgba(94, 215, 255, 0.85);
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
            background: linear-gradient(180deg, transparent, #7ee0ff, #ffffff, #7ee0ff, transparent);
            box-shadow: 0 0 20px 5px rgba(94, 215, 255, 0.9);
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
            border: 2px solid #4cc9ff;
            background: radial-gradient(circle, rgba(76, 201, 255, 0.14) 0%, rgba(5, 40, 82, 0.25) 100%);
            box-shadow:
                0 0 24px rgba(76, 201, 255, 0.28),
                inset 0 0 16px rgba(76, 201, 255, 0.14);
            display: grid;
            place-items: center;
            color: #5cd6ff;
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
            color: #5cd6ff;
            font-weight: 600;
        }

        .app-subtitle {
            margin-top: 5px;
            font-size: 11px;
            font-weight: 600;
            letter-spacing: 2px;
            text-transform: uppercase;
            color: rgba(186, 226, 255, 0.72);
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

        /* Barras de entrada azul profundo como en la imagen */
        .input-bar {
            display: flex;
            align-items: center;
            height: 48px;
            background: rgba(3, 34, 76, 0.82);
            border: 1px solid rgba(76, 201, 255, 0.18);
            border-radius: 6px;
            padding: 0 14px;
            margin-bottom: 14px;
            transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
        }

        .input-bar:focus-within {
            border-color: #5cd6ff;
            background: rgba(2, 28, 65, 0.94);
            box-shadow: 0 0 14px rgba(76, 201, 255, 0.28);
        }

        .input-bar i.lead-icon {
            color: #b8dcff;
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
            color: rgba(176, 212, 245, 0.68);
            font-weight: 400;
        }

        /* Evitar fondo blanco del autocompletado del navegador */
        .input-bar input:-webkit-autofill,
        .input-bar input:-webkit-autofill:focus {
            -webkit-text-fill-color: #ffffff;
            -webkit-box-shadow: 0 0 0px 1000px #042450 inset;
            transition: background-color 5000s ease-in-out 0s;
        }

        .btn-eye {
            border: 0;
            background: transparent;
            color: rgba(184, 220, 255, 0.72);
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
            color: rgba(203, 230, 255, 0.8);
        }

        .remember-label {
            display: inline-flex;
            align-items: center;
            gap: 7px;
            cursor: pointer;
            user-select: none;
        }

        .remember-label input {
            accent-color: #052652;
            width: 14px;
            height: 14px;
            cursor: pointer;
        }

        .forgot-link {
            color: rgba(203, 230, 255, 0.78);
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
            border: 1px solid rgba(92, 214, 255, 0.28);
            border-radius: 10px;
            background: linear-gradient(90deg, #032552 0%, #0958a6 55%, #0d74d1 100%);
            color: #ffffff;
            font-family: inherit;
            font-size: 13px;
            font-weight: 700;
            letter-spacing: 1.8px;
            text-transform: uppercase;
            cursor: pointer;
            box-shadow: 0 10px 24px rgba(2, 18, 42, 0.48);
            transition: transform 0.16s ease, box-shadow 0.16s ease, filter 0.16s ease;
        }

        .btn-login:hover {
            filter: brightness(1.12);
            transform: translateY(-1px);
            box-shadow: 0 14px 28px rgba(9, 104, 196, 0.45);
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
