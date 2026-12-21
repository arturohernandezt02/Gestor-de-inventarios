# Sistema de Inventario y Ventas

Aplicación de escritorio desarrollada en JavaFX para administrar inventario y ventas de productos.

## Tecnologías

- Java 25 (LTS)
- JavaFX
- Maven
- MySQL
- JDBC
- iText PDF
- Apache POI
- CSS

## Funcionalidades

- CRUD de productos
- Registro de ventas
- Actualización automática del stock
- Reportes PDF
- Exportación a Excel
- Navegación entre ventanas
- Interfaz gráfica con JavaFX

## Capturas

<img width="802" height="631" alt="image" src="https://github.com/user-attachments/assets/98f0dc18-b2d5-43b2-8f8e-ff1d7607403d" />

Ventana Principal - Inventario

---

<img width="803" height="630" alt="image" src="https://github.com/user-attachments/assets/283523d1-0dbc-43d0-a8d2-9e767051d308" />

Ventana de Ventas

## Cómo ejecutar

1. Crear la base de datos ejecutando `database.sql` en MySQL
2. Copiar `src/main/resources/config.properties.example` como `config.properties` (en la raíz del proyecto o en `src/main/resources/`) y colocar tus credenciales de MySQL (o definir las variables de entorno `DB_URL`, `DB_USER` y `DB_PASS`)
3. Ejecutar `MainApp` (o `mvn clean javafx:run`)
