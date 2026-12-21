package u4.tapproyecto2026.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = loadProperties();

    private static Properties loadProperties() {
        Properties props = new Properties();

        // 1. Intentar cargar desde archivo externo en el directorio de trabajo
        try (InputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            return props;
        } catch (IOException ignored) {
            // Si no existe en el directorio de trabajo, intentar desde el classpath
        }

        // 2. Intentar cargar desde src/main/resources/config.properties
        try (InputStream is = Conexion.class.getResourceAsStream("/" + CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException ignored) {
            // Se resolverá mediante variables de entorno si están definidas
        }

        return props;
    }

    private static String resolve(String envKey, String propKey) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isBlank()) {
            return envVal.trim();
        }
        String propVal = PROPERTIES.getProperty(propKey);
        return (propVal != null && !propVal.isBlank()) ? propVal.trim() : null;
    }

    private static String resolveAllowEmpty(String envKey, String propKey) {
        String envVal = System.getenv(envKey);
        if (envVal != null) {
            return envVal;
        }
        if (PROPERTIES.containsKey(propKey)) {
            return PROPERTIES.getProperty(propKey);
        }
        return null;
    }

    public static Connection getConnection() throws SQLException {
        String url = resolve("DB_URL", "db.url");
        String user = resolve("DB_USER", "db.user");
        String pass = resolveAllowEmpty("DB_PASS", "db.pass");

        if (url == null || user == null || pass == null) {
            throw new SQLException(
                    "Faltan credenciales de base de datos. Configura config.properties " +
                    "(a partir de config.properties.example) o las variables de entorno DB_URL, DB_USER y DB_PASS."
            );
        }

        return DriverManager.getConnection(url, user, pass);
    }
}
