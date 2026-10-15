# API GraphQL de personas y profesiones

## Preparar el proyecto

Abre una terminal en la carpeta `graphql-mysql`:

```powershell
cd "C:\Users\usuario\Desktop\10-15 Grapql\graphql-mysql"
npm install
npm run dev
```

Antes de ejecutar el servidor, asegúrate de que MySQL esté iniciado y que exista la base `bd_agenda_api` con la tabla `personas`. El archivo de conexión de este proyecto usa `root` sin contraseña en `localhost`; si tu instalación de MySQL tiene otras credenciales, actualiza `database.js`.

La tabla `profesiones` debe tener las columnas `id`, `nombre` y `nivel`, además de `created_at` y `updated_at`. En la base de datos que ya tiene `profesiones`, agrega `nivel` una sola vez:

```sql
ALTER TABLE profesiones
ADD COLUMN nivel VARCHAR(50) NOT NULL DEFAULT '' AFTER nombre;
```

No ejecutes el `ALTER TABLE` si la columna `nivel` ya existe. La aplicación queda disponible en <http://localhost:4000/graphql>; abre esa dirección en el navegador para usar GraphiQL.

## Consultas y mutaciones para las asignaciones

### 1. Listar todas las personas con nombre

```graphql
query {
  personas {
    id
    nombres
  }
}
```

### 2. Consultar a la persona con ID 40 y mostrar nombre y apellidos

```graphql
query {
  persona(id: "40") {
    id
    nombres
    apellidos
  }
}
```

Si la respuesta es `null`, revisa en MySQL si existe una persona con `id = 40`. El volcado SQL entregado con este proyecto contiene personas con IDs del 1 al 30, así que el ID 40 podría no existir en tu base.

### 3. Crear una persona

Reemplaza los valores de ejemplo por los datos que quieras registrar. `nombres` y `documento_identidad` son obligatorios.

```graphql
mutation {
  addPersona(
    nombres: "Ana"
    apellidos: "Lopez"
    documento_identidad: "12345678"
    sexo: "Femenino"
    fecha_nacimiento: "2000-01-15"
    celular: "70000000"
  ) {
    id
    nombres
    apellidos
    documento_identidad
  }
}
```

### 4. Editar una persona con los datos del docente

Sustituye el ID y los valores por los datos que indique el docente. No envíes campos que no quieras modificar.

```graphql
mutation {
  updatePersona(
    id: "1"
    nombres: "NOMBRE_DEL_DOCENTE"
    apellidos: "APELLIDOS_DEL_DOCENTE"
    documento_identidad: "DOCUMENTO_DEL_DOCENTE"
    sexo: "Masculino"
    fecha_nacimiento: "1980-01-01"
    celular: "70000000"
  ) {
    id
    nombres
    apellidos
    documento_identidad
  }
}
```

### 5. Esquema GraphQL de profesión

El tipo `Profesion` está definido en `schema.js` con los campos `id`, `nombre` y `nivel`. Su modelo de base de datos se encuentra en `database.js`.

### 6. Consultar todas las profesiones

```graphql
query {
  profesiones {
    id
    nombre
    nivel
  }
}
```

### 7. Crear una profesión

```graphql
mutation {
  addProfesion(nombre: "Ingeniería de Sistemas", nivel: "Licenciatura") {
    id
    nombre
    nivel
  }
}
```

## Evidencia para el PDF

Para cada asignación, toma una captura de GraphiQL donde se vea la operación ejecutada y su respuesta. Incluye también una captura del servidor activo en la terminal y, para los puntos 5 a 7, una captura del tipo/modelo o de la estructura de `profesiones`. Organiza las capturas en el PDF en el mismo orden de los puntos e indica el título de cada una.
