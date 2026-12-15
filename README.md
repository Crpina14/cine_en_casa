# Cine en casa

1. Ejecuta `sql/cine_en_casa.sql` en MySQL Workbench.
2. En `util/ConexionBD.java` pon tu usuario y clave de MySQL.
3. Abre la carpeta en IntelliJ como proyecto Maven y ejecuta `cl.cineencasa.Launcher`
   (o `mvn javafx:run`).

Arquitectura: controlador -> PeliculaRepository -> DAO (interfaz) -> DAOImpl -> MySQL.

Otros archivos:
- `docs/MER_cine_en_casa.png`: diagrama entidad-relación.
- `extras/module-info.java`: descriptor de módulo (ver instrucciones dentro del archivo).
