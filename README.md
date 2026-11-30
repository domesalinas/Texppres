# Texppres — Sistema inteligente de gestión logística y encomiendas

**Programación III · Grupo 9 · Progreso 2**  
Universidad de Las Américas (UDLA) — Docente: Ing. Paulo Guerra T.

## Descripción

Texppres es una aplicación de escritorio en Java Swing orientada a gestionar vehículos, rutas y guías de envío. Este avance integra dos módulos funcionales mediante una instancia compartida de `GestionFlota`, separando las interfaces gráficas de las entidades y las reglas de negocio.

## Integrantes y responsabilidades del Progreso 2

| Integrante | Responsabilidad |
| --- | --- |
| Doménica Salinas | Modelo de dominio, validaciones y retroalimentación |
| Isabella Albuja | Estructuras de datos, algoritmos y UML |
| Martín Cajas | Interfaz gráfica del módulo 1 |
| Martín Hinojosa | Interfaz gráfica del módulo 2 |
| Andrés Valarezo | README, demostración técnica, declaración de IA y bibliografía |
| Jordy Paz | Verificación funcional, repositorio y conclusiones |

## Funcionalidades implementadas

### Módulo 1 — Flota y rutas

- Registrar, buscar, listar y ordenar vehículos por capacidad; actualizar su estado o eliminar un vehículo.
- Registrar y consultar rutas por origen y destino; ordenar por distancia o tarifa.
- Asignar un vehículo disponible a una ruta. El sistema actualiza su estado a `En Ruta`.
- Mostrar mensajes de validación ante datos vacíos, placas duplicadas o vehículos inexistentes.

### Módulo 2 — Guías de envío y despacho

- Registrar guías con código de seguimiento, remitente, destinatario, origen, destino, peso, volumen y prioridad.
- Consultar el historial de guías y buscar por código de seguimiento (tracking ID).
- Mostrar la cola de pendientes ordenada por prioridad: alta (1), media (2) y baja (3).
- Despachar la siguiente guía prioritaria asignándola al primer vehículo disponible que cumpla los límites de peso y volumen, o realizar una asignación manual.
- Actualizar el estado de la guía de `REGISTRADA` a `ASIGNADA` y mostrar avisos ante errores.

La pestaña de reportes es un marcador de avance. La gestión de conductores, los reportes y la trazabilidad ampliada se mantienen pendientes. Los datos se almacenan en memoria; no existe persistencia en una base de datos en esta versión.

## Estructuras de datos y algoritmos

| Recurso | Aplicación real |
| --- | --- |
| `HashMap` | Vehículos por placa y rutas por código. Búsqueda por clave: O(1) promedio. |
| `ArrayList` | Listados e historial de guías; acceso por índice O(1). |
| `PriorityQueue` | Orden de despacho por prioridad y, en empate, tracking ID. `offer` y `poll`: O(log n); `peek`: O(1). |
| Búsqueda binaria | `buscarBinariaGuia()` realiza O(log n) comparaciones después de ordenar la lista. La operación completa incluye el costo de ordenamiento. |
| `List.sort` y `Comparator` | Ordenamiento de vehículos, rutas y guías. Costo general O(n log n) en el peor caso. |
| Recorrido secuencial | `despacharSiguienteGuia()` revisa vehículos hasta encontrar uno apto. O(v) en el peor caso, más extracción de la cola. |

## Requisitos y ejecución

- IntelliJ IDEA con soporte de Java y Swing UI Designer (formularios `.form`).
- JDK 24 (configurado originalmente como `temurin-24` en el proyecto). El código fuente también se compiló con JDK 21 en la revisión técnica.
- Git, si se desea clonar el repositorio.

### Ejecutar desde IntelliJ IDEA

1. En GitHub, seleccionar **Code → HTTPS** y copiar la URL del repositorio. Clonarlo con `git clone` seguido de esa URL, o descargarlo mediante **Code → Download ZIP** y extraerlo.
2. Abrir IntelliJ IDEA y seleccionar **File → Open**. Elegir la carpeta interna `Texppres` que contiene `Texppres.iml` y `src`.
3. En **File → Project Structure → Project**, seleccionar el JDK 24 o configurar el JDK disponible de forma compatible con el nivel de lenguaje.
4. Confirmar que `src` es una carpeta de código fuente y que Swing UI Designer está habilitado. Usar el compilador de IntelliJ para procesar los archivos `.form`.
5. Seleccionar **Build → Rebuild Project**.
6. Abrir `src/Main.java` y ejecutar `Main.main()` con el botón verde de ejecución.
7. En la ventana principal, elegir **Módulo 1: Flota y Rutas** o **Módulo 2: Encomiendas**.


```bash
javac -encoding UTF-8 -d out Texppres/src/*.java
java -cp out Main
```

El programa requiere un entorno gráfico de escritorio. No necesita conexión a una base de datos.

## Demostración rápida

1. En el módulo 1, abrir **Rutas y Asignación**. Seleccionar `RUT-101` y un vehículo disponible; pulsar **Asignar** y comprobar la placa en la tabla.
2. En Flota, buscar `ZZZ-9999` y comprobar el aviso de vehículo inexistente.
3. En el módulo 2, registrar `GUI-002` con prioridad Baja y `GUI-001` con prioridad Alta. Usar datos de prueba: Ana Demo, Luis Demo, Quito, Cuenca, 10 kg y 0.2 m³ para ambas.
4. Pulsar **Cola por prioridad** y luego **Despachar siguiente**. Verificar que `GUI-001` se atiende antes que `GUI-002` y cambia a `ASIGNADA`.
5. Buscar `GUI-999` y comprobar el aviso de tracking inexistente.

## Estructura del repositorio

```text
Texppres-main/
├── README.md
└── Texppres/
    ├── Texppres.iml
    └── src/
        ├── Main.java
        ├── VentanaPrincipal.java / .form
        ├── PanelModulo1FlotaRutas.java / .form
        ├── PanelModulo2GuiasDespacho.java / .form
        ├── GestionFlota.java
        ├── Vehiculo.java
        ├── Ruta.java
        └── GuiaEnvio.java
``
