# LoginComponente

Componente JavaFX que añade una ventana de login a cualquier aplicación de escritorio. Valida el usuario y la contraseña contra una tabla de una base de datos MySQL, local o remota.

Está pensado para desarrolladores Java que necesitan un login en su aplicación sin programarlo desde cero.

El servidor, la base de datos, la tabla y los campos se configuran desde la propia ventana (pestaña **Configuración**) y se guardan en el archivo `logincomponente.properties`. Así, el componente funciona con cualquier base de datos sin modificar su código fuente.

## Contenido

| Ruta | Contenido |
|---|---|
| `logincomponente.jar` | Componente: clases, código fuente y `Login.fxml` |
| `lib/` | Driver JDBC de MySQL |
| `src/` | Código fuente |
| `ejemplo/EjemploApp.java` | Ejemplo de integración |
| `doc/` | Documentación Javadoc |
| `tests/` | Código fuente de los tests unitarios |

## Dependencias

- **Entorno de compilación**: JDK 21 (bytecode Java 17) y JavaFX SDK 17.
- **Ejecución**: Java 17 o superior y JavaFX 17 o superior, con los módulos `javafx.base`, `javafx.graphics`, `javafx.controls` y `javafx.fxml`.
- **Paquetes estándar de Java**: `java.sql` (JDBC), `java.nio.file` y `java.util`.
- **Driver de MySQL**: MySQL Connector/J 9.4.0 (`lib/mysql-connector-j-9.4.0.jar`). Se carga automáticamente si la carpeta `lib` está junto al jar.
- **Base de datos**: servidor MySQL o MariaDB con una tabla de usuarios que tenga una columna para el nombre y otra para la contraseña.

## Uso

1. Añade `logincomponente.jar` al classpath de tu proyecto, junto con la carpeta `lib`. En NetBeans: *Properties → Libraries → Add JAR/Folder*.
2. En el método `start` de tu aplicación, escucha la propiedad `isValidated` y muestra el login:

```java
LoginComponente.isValidated.addListener((obs, antes, validado) -> {
    if (validado) {
        // abrir la ventana principal
        LoginComponente.login_stage.close();
    }
});
new LoginComponente().login();
```

3. La primera vez, el login se abre en la pestaña **Configuración**. Introduce los datos de tu servidor y pulsa **Comprobar conexión y guardar**. La configuración se guarda en el directorio de trabajo y se reutiliza en las siguientes ejecuciones.

Para comprobar el resultado del login desde otra clase, el componente ofrece:

| Miembro | Descripción |
|---|---|
| `isValidated` | Propiedad que pasa a `true` cuando el login es correcto |
| `isValidado()` | Devuelve `true` si el usuario está validado |
| `getUsuario()` | Nombre del usuario validado |
| `login()` / `login(Path)` | Muestra el login con la configuración por defecto o con otro archivo |
| `login_stage` | Ventana del login |

Ejemplo de `logincomponente.properties`:

```properties
host=localhost
puerto=3306
baseDatos=employees
usuarioBd=root
passwordBd=Root123!
tabla=employees
campoUsuario=first_name
campoPassword=last_name
```

La contraseña de MySQL se guarda sin cifrar. Se recomienda usar un usuario de MySQL con permiso de solo lectura.

### Ejemplo

`ejemplo/EjemploApp.java` muestra el login y, tras validar al usuario, abre una ventana de bienvenida. Para ejecutarlo desde la raíz del repositorio, con `FX` apuntando a la carpeta `lib` de JavaFX:

```bash
javac --module-path $FX --add-modules javafx.controls,javafx.fxml \
      -cp logincomponente.jar -sourcepath ejemplo -d ejemplo ejemplo/EjemploApp.java

java --module-path $FX --add-modules javafx.controls,javafx.fxml \
     -cp logincomponente.jar:ejemplo EjemploApp
```

En Windows, separa el classpath con `;` en lugar de `:`.

## Documentación

Documentación Javadoc de clases y métodos en [`doc/`](doc). Para consultarla, abre `doc/index.html` en el navegador.

## Tests

Tests unitarios con **JUnit 4.10** (`junit-4.10.jar`, que incluye Hamcrest):

- `ConfiguracionTest`: guardado y carga de la configuración, y rechazo de valores no válidos.
- `MySQLTest`: consulta SQL generada y validación de usuarios.
- `LoginComponenteTest`: acceso público al estado del login.

Las pruebas de validación contra la base de datos usan la base de ejemplo [employees](https://github.com/datacharmer/test_db) y el `logincomponente.properties` del directorio actual. Si no hay conexión, se omiten.

```bash
javac --module-path $FX --add-modules javafx.controls,javafx.fxml \
      -cp logincomponente.jar:junit-4.10.jar -sourcepath tests -d test-bin tests/logincomponente/*.java

java --module-path $FX --add-modules javafx.controls,javafx.fxml \
     -cp logincomponente.jar:junit-4.10.jar:test-bin org.junit.runner.JUnitCore \
     logincomponente.ConfiguracionTest logincomponente.MySQLTest logincomponente.LoginComponenteTest
```

## Autor

Daniel Clavijo
