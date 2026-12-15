// Descriptor de módulo (rúbrica EA2).
// Para usarlo: cópialo a src/main/java/module-info.java SOLO después de comprobar que la app ya funciona.
// Si IntelliJ marca "Module 'com.mysql.cj' not found", cambia esa línea por: requires mysql.connector.j;
module cl.cineencasa {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.mysql.cj;

    opens cl.cineencasa to javafx.graphics, javafx.fxml;
    opens cl.cineencasa.controlador to javafx.fxml;
    exports cl.cineencasa;
    exports cl.cineencasa.modelo;
}
