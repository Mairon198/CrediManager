# CrediManager

Sistema web para la gestión de una empresa de **préstamos**: clientes, solicitudes,
aprobación, plan de pagos, cobro de cuotas, garantías, fiadores y reportes.

## Tecnologías

- Java (Maven, NetBeans) con Servlets y JSP sobre Apache Tomcat
- Microsoft SQL Server (Azure SQL)

## Cómo ejecutarlo

1. Ejecutar `database/CrediManagerDB.sql` sobre la base **CrediManager**.
2. Copiar `src/main/resources/config.properties.example` como `config.properties` y escribir los datos de conexión.
3. Abrir el proyecto en NetBeans, hacer *Clean and Build* y ejecutar.

## Rutas principales

| Ruta | Módulo | Roles |
| --- | --- | --- |
| `/login` | Inicio y cierre de sesión | Todos |
| `/tablero` | Panel principal | Todos |
| `/clientes`, `/prestamos`, `/garantias`, `/simulador` | Gestión de cartera | Administrador, Asesor |
| `/pagos` | Cobro de cuotas | Administrador, Cajero |
| `/tipos`, `/usuarios` | Administración | Administrador |
| `/reportes`, `/perfil` | Reportes PDF y cuenta | Todos |

## Integrantes

- Mairon Omar Licona Duarte
- Cristhian Mayorga
- Cristopher Romero
