# CrediManager

Sistema web para la gestión de una empresa de **préstamos personales**. Lleva el control completo
de cada crédito: registro de clientes, solicitud, evaluación de la capacidad de pago, aprobación,
desembolso con plan de cuotas (sistema francés), cobro de cuotas con cálculo de mora, garantías,
fiadores y reportes en PDF.

Proyecto de **Programación Avanzada II** — Universidad Tecnológica de Honduras.

## Funciones principales

- **Dashboard** con indicadores de la cartera, gráfico por estado y cuotas vencidas por cobrar.
- **Clientes**: registro, búsqueda, activar/desactivar y eliminar (solo si no tienen préstamos).
- **Préstamos**: solicitud, aprobación (la cuota no puede superar el 40 % del ingreso), rechazo,
  desembolso con fecha elegible y plan de pagos generado automáticamente.
- **Pagos**: cobro de la cuota más antigua con su mora al día y emisión de recibo.
- **Garantías y fiadores**, **simulador de cuota**, **tipos de préstamo** y **usuarios**.
- **Reportes PDF**: cartera por estado, cuotas en mora, clientes con préstamo y recibos.

## Tecnologías

| Área | Tecnología |
| --- | --- |
| Lenguaje y web | Java 17, Jakarta Servlets y JSP, Apache Tomcat 11 |
| Construcción | Maven, NetBeans |
| Base de datos | Microsoft SQL Server (Azure SQL) con JDBC (`mssql-jdbc`) |
| Interfaz | Bootstrap 5, Bootstrap Icons, Chart.js |
| Reportes | OpenPDF |
| Seguridad | Contraseñas con PBKDF2-HMAC-SHA256, bloqueo tras 5 intentos, permisos por rol |

## Cómo ejecutarlo

1. Crear la base **CrediManager** y ejecutar, en este orden, desde SSMS:
   - `database/CrediManagerDB.sql` — tablas, procedimientos, vistas, triggers y usuarios del sistema.
   - `database/02_DatosPrueba.sql` — *(opcional)* clientes, tipos y préstamos de ejemplo.
   - `database/03_ZonaHorariaHonduras.sql` — solo si la base ya existía antes de este cambio
     (ajusta fechas y horas a la zona de Honduras).
2. Copiar `src/main/resources/config.properties.example` como `config.properties`
   y escribir el usuario y la contraseña de la base (este archivo no se sube a GitHub).
3. Abrir el proyecto en NetBeans con Tomcat 11 configurado, hacer *Clean and Build* y *Run*.
4. Entrar a `http://localhost:8080/CrediManager` con un usuario de prueba:

| Usuario | Contraseña | Rol |
| --- | --- | --- |
| `admin` | `Admin2026` | Administrador |
| `asesor` | `Asesor2026` | Asesor de créditos |
| `cajero` | `Cajero2026` | Cajero |

## Roles y módulos

| Módulo | Administrador | Asesor | Cajero |
| --- | :---: | :---: | :---: |
| Dashboard, perfil y reportes PDF | ✔ | ✔ | ✔ |
| Clientes, préstamos, garantías y simulador | ✔ | ✔ | Consulta de préstamos |
| Pagos y cobros | ✔ | | ✔ |
| Tipos de préstamo y usuarios | ✔ | | |

## Estructura

```
database/       Scripts SQL (estructura, datos de prueba y ajuste de zona horaria)
docs/           Diagramas: entidad-relación, arquitectura, estados, casos de uso y clases UML
src/main/java
├── controlador  Servlets (una ruta por módulo)
├── filtro       FiltroSesion: sesión activa y permisos por rol
├── servicio     Reglas de negocio, amortización y reportes PDF
├── dao          Interfaces de persistencia (y dao/impl con JDBC)
├── conexion     ConexionDB
├── modelo       Entidades y enums
├── excepciones  Excepciones propias
└── util         Configuración, validaciones, formato, sesión y cifrado
src/main/webapp  Vistas JSP, estilos (assets/css) y validaciones (assets/js)
```

## Integrantes

- Mairon Omar Licona Duarte
- Cristhian Yahir Mayorga Martinez
- Cristopher André Romero Martinez

Repositorio: <https://github.com/Mairon198/CrediManager>
