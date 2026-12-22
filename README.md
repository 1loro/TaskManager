# TaskManager

App de estudio en **Jetpack Compose** que consume una API local hecha en **Node.js**, con los datos en un archivo JSON.
Parte de [Navegacion_migrate](https://github.com/1loro/Navegacion_migrate).

## Evidencia de funcionamiento

La app corriendo en el emulador y la API local respondiendo sus peticiones:

![App en el emulador y servidor respondiendo](docs/Screenshot_1.png)

## Cómo correrlo

1. Levantar la API (requiere Node 18 o superior):

   ```
   cd server
   npm install
   npm start
   ```

2. Abrir la carpeta en Android Studio y ejecutar `app` en un emulador.

La app usa `http://10.0.2.2:3000/`, que es como el emulador ve el `localhost` del PC.

## API

| Método | Ruta         | Acción           |
|--------|--------------|------------------|
| GET    | `/tasks`     | Lista las tareas |
| POST   | `/tasks`     | Crea una tarea   |
| PUT    | `/tasks/:id` | Actualiza        |
| DELETE | `/tasks/:id` | Borra            |

Los cambios se guardan en `server/tasks.json`.

## Qué practica


- **Corrutinas** con `viewModelScope.launch`.
- **MVVM + LiveData**, con estados de carga, error y éxito.
- **Navigation Compose** con rutas tipadas y argumentos.
- **ConstraintLayout** para Compose, sin `Column` ni `Row`.

