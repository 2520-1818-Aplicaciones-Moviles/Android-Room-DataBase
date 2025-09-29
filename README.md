# Semana6_1_Room

Aplicación Android (Kotlin + Jetpack Compose + Room) que implementa un CRUD básico de estudiantes usando la librería de persistencia Room. El proyecto muestra cómo estructurar los componentes principales: Entity, DAO, DataBase (singleton), ViewModel y UI con navegación por Compose.

---
## ✅ Objetivos del proyecto
- Persistir datos localmente usando Room.
- Definir una entidad (`Student`).
- Crear un `DAO` con operaciones CRUD básicas.
- Configurar la base de datos Room usando patrón Singleton.
- Consumir la base de datos desde un `ViewModel`.
- Integrar una UI declarativa con Jetpack Compose y Navigation.

---
## 🗂️ Estructura relevante
```
app/src/main/java/com/example/semana6_1_room/
├── model/
│   ├── beans/Student.kt          # Entity Room
│   ├── dao/StudentDAO.kt         # DAO con operaciones CRUD
│   ├── db/AppDataBase.kt         # RoomDatabase + Singleton
│   └── view/
│       ├── Home.kt               # Pantalla para guardar estudiante
│       ├── ListUser.kt           # (Vacía, preparada para listar)
│       └── nav/Navigate.kt       # Gráfico de navegación Compose
├── viewmodel/UserViewModel.kt    # Lógica de acceso a datos
└── MainActivity.kt               # Punto de entrada: setContent()
```

---
## 🧱 Implementación de Room paso a paso
### 1. Entity (`Student`)
```kotlin
@Entity(tableName = "student")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int?,
    @ColumnInfo(name = "name") val name: String?,
    @ColumnInfo(name = "last_name") val lastName: String?,
    @ColumnInfo(name = "email") val email: String?
)
```
Notas:
- Todos los campos son opcionales (`String?`). En un escenario real convendría hacerlos no nulos y validar datos antes de insertar.
- El campo `lastName` se está usando en la UI para almacenar la "edad" (incongruencia a corregir).

### 2. DAO (`StudentDAO`)
```kotlin
@Dao
interface StudentDAO {
    @Query("select * from student")
    fun listStudents(): List<Student>

    @Insert
    fun insertStudent(student: Student)

    @Delete
    fun deleteStudent(student: Student)

    @Update
    fun updateStudent(student: Student)
}
```
Notas de mejora sugerida:
- Marcar métodos como `suspend` para correr en corrutinas de forma segura.
- Retornar `Flow<List<Student>>` o `LiveData<List<Student>>` para reactividad.

### 3. Base de datos (`AppDataBase`)
Usa `Room.databaseBuilder` y patrón Singleton para evitar múltiples instancias.
```kotlin
@Database(entities = [Student::class], version = 1)
abstract class AppDataBase: RoomDatabase() {
    abstract fun studentDAO(): StudentDAO
    companion object {
        @Volatile private var INSTACE: AppDataBase? = null
        fun getDatabase(context: Context): AppDataBase { /* ... */ }
    }
}
```

### 4. ViewModel (`UserViewModel`)
```kotlin
class UserViewModel: ViewModel() {
    var studentList: MutableList<Student> by mutableStateOf(arrayListOf())

    fun insertStudent(context: Context, student: Student) {
        val appDB = AppDataBase.getDatabase(context)
        GlobalScope.launch(Dispatchers.IO) { appDB.studentDAO().insertStudent(student) }
    }

    fun listStudents(context: Context) {
        val appDB = AppDataBase.getDatabase(context)
        GlobalScope.launch(Dispatchers.IO) {
            studentList = appDB.studentDAO().listStudents().toMutableList()
        }
    }
}
```
Observaciones:
- Se usa `GlobalScope` (NO recomendado). Debe cambiarse a `viewModelScope.launch { ... }`.
- `studentList` debería actualizarse en el hilo principal (usar `withContext(Dispatchers.Main)` si se mantiene este enfoque, o mejor exponer un `StateFlow`).

### 5. UI con Jetpack Compose
- `Home.kt`: formulario para crear un estudiante. Tras guardar, limpia los campos.
- `ListUser.kt`: todavía vacío; se espera que muestre la lista.
- `Navigate.kt`: define rutas "V1" (Home) y "V2" (Lista).

### 6. Navegación
```kotlin
NavHost(navController = saveScreen, startDestination = "V1") {
    composable("V1") { Home(viewModel, context, saveScreen) }
    composable("V2") { ListUser(viewModel, context, saveScreen) }
}
```

---
## 🔄 Flujo de datos (actual)
Formulario (Home) → ViewModel.insertStudent() → DAO.insertStudent() → DB.
Para listar: se debería llamar a `viewModel.listStudents(context)` y luego usar `studentList` en la UI (aún no implementado en `ListUser`).

---
## 🧪 Posibles mejoras técnicas
| Tema | Situación actual | Mejora sugerida |
|------|------------------|-----------------|
| Corrutinas | `GlobalScope` | Usar `viewModelScope` |
| Reactividad | `listStudents()` devuelve lista inmediata | Cambiar a `Flow` / `StateFlow` |
| DAO | Métodos síncronos | Marcar `suspend` |
| Entity | Campos nullable | Hacer no nulos con validación previa |
| Naming | `lastName` usado como edad | Renombrar a `age` o corregir UI |
| Pantalla lista | Vacía | Implementar `LazyColumn` |
| Errores | Sin manejo | Try/catch + logging |
| Arquitectura | Sin Repository | Añadir capa Repository |

### Ejemplo DAO mejorado (sugerencia)
```kotlin
@Dao
interface StudentDAO {
    @Query("SELECT * FROM student")
    fun listStudents(): Flow<List<Student>>

    @Insert
    suspend fun insertStudent(student: Student)
}
```

### Ejemplo ViewModel mejorado (sugerencia)
```kotlin
class UserViewModel: ViewModel() {
    private val _students = MutableStateFlow<List<Student>>(emptyList())
    val students: StateFlow<List<Student>> = _students.asStateFlow()

    fun observeStudents(context: Context) {
        val dao = AppDataBase.getDatabase(context).studentDAO()
        viewModelScope.launch { dao.listStudents().collect { _students.value = it } }
    }

    fun insert(context: Context, student: Student) = viewModelScope.launch(Dispatchers.IO) {
        AppDataBase.getDatabase(context).studentDAO().insertStudent(student)
    }
}
```

---
## 🧩 Implementación sugerida para `ListUser.kt`
```kotlin
@Composable
fun ListUser(viewModel: UserViewModel, context: Context, saveScreen: NavHostController) {
    LaunchedEffect(Unit) { viewModel.listStudents(context) }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        items(viewModel.studentList) { student ->
            Text(text = "${student.name} - ${student.email}")
        }
    }
}
```
(O bien usando `StateFlow` como se sugiere arriba.)

---
## 📦 Dependencias clave (extracto `build.gradle.kts`)
```kotlin
val room_version = "2.6.1"
implementation("androidx.room:room-runtime:$room_version")
kapt("androidx.room:room-compiler:$room_version")
implementation("androidx.room:room-ktx:$room_version")
implementation("androidx.navigation:navigation-compose:2.8.6")
implementation(platform(libs.androidx.compose.bom))
```
Extras incluidos pero no utilizados aún: `room-rxjava2`, `room-rxjava3`, `room-guava`, `room-paging`.

---
## ▶️ Cómo ejecutar
1. Abrir el proyecto en Android Studio (Giraffe o superior).
2. Sincronizar Gradle (se descarga Room y Compose).
3. Ejecutar en emulador o dispositivo físico (minSdk 24).
4. Pantalla inicial (Home):
   - Ingresar nombre, (campo "Age" realmente se guarda en `lastName`), email.
   - Presionar "Save User".
5. (Pendiente) Navegar a la pantalla de lista para ver registros.

---
## 🛠️ Troubleshooting
| Problema | Posible causa | Solución |
|----------|---------------|----------|
| No se actualiza lista | Falta llamada a `listStudents()` | Invocar en `LaunchedEffect` o usar Flow |
| ANR / UI congelada | Operaciones DB en hilo principal (si se cambia el código) | Mantener operaciones en `Dispatchers.IO` |
| Datos nulos | Uso de campos `String?` | Validar antes de insertar |

---
## 📌 Próximos pasos recomendados
- Implementar pantalla de listado (`ListUser`).
- Corregir naming de `lastName` → `age` o ajustar formulario.
- Añadir botón para ir de Home a Lista.
- Añadir Repository para desacoplar ViewModel y DataBase.
- Migrar a `Flow` + `StateFlow` o `LiveData`.
- Añadir pruebas instrumentadas (`room-testing`).
- Añadir borrado y actualización desde la UI.

---
## ✨ Resumen
Este proyecto introduce los pilares de Room en Android: entity, DAO, base de datos y acceso desde un ViewModel dentro de una app Compose. Aunque funcional para insertar datos, requiere mejoras para listar, actualizar y observar cambios de manera reactiva. Las secciones anteriores sirven como guía para evolucionarlo a una arquitectura más robusta.


