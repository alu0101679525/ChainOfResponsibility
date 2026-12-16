# Lumina Studio — Estudio de Revelado Fotográfico por Capas

Aplicación de escritorio multiplataforma (**Windows** y **Ubuntu/Linux**) desarrollada en **Java 17** y **JavaFX 21** para revelar y procesar fotografías mediante capas apilables y reordenables en tiempo real, implementada rigurosamente con el patrón de diseño **Chain of Responsibility (GoF)**.

---

## Características principales

- **Motor puro JavaFX multiplataforma:** procesamiento píxel a píxel con `WritableImage`, `PixelReader`, `PixelWriter` y `Color`, sin librerías nativas dependientes del sistema operativo.
- **Imagen de muestra integrada:** al iniciar la aplicación se genera por código una escena artística (`840 × 540 px`) con degradados cálidos/fríos, brillos y figuras geométricas nítidas para probar todos los filtros al instante.
- **Importación y exportación PNG / JPG:** apertura y guardado mediante `FileChooser` con `java.nio.file.Path` y `SwingFXUtils`.
- **Comparación instantánea:** botón **"Mantener para ver Original"** que activa un cortocircuito en el primer eslabón de la cadena mientras se mantiene pulsado.
- **Reordenamiento dinámico de capas:** botones **`↑`** y **`↓`** para modificar el orden de ejecución de la cadena y comprobar cómo cambia el resultado visual (por ejemplo, aplicar *Pixel Art* antes o después de *Desenfoque Suave* o *Modo Boceto Exclusivo*).

---

## Arquitectura del proyecto

El código fuente está organizado en tres paquetes bajo `src/main/java/com/luminastudio/`:

| Paquete | Responsabilidad | Clases principales |
|---|---|---|
| `com.luminastudio.model` | Encapsulación de la petición que recorre la cadena | `PeticionRevelado` |
| `com.luminastudio.pattern` | Jerarquía GoF de Chain of Responsibility y orquestador | `CapaFiltroHandler`, `VistaOriginalHandler`, `BrilloContrasteHandler`, `TemperaturaColorHandler`, `PixelArtHandler`, `DesenfoqueHandler`, `ModoBocetoExclusivoHandler`, `PipelineRevelado` |
| `com.luminastudio.ui` | Interfaz gráfica JavaFX, tarjetas de capa y generador de muestra | `LuminaStudioApp`, `TarjetaCapa`, `GeneradorImagenMuestra` |

---

## Patrón Chain of Responsibility aplicado

Cada petición de revelado (`PeticionRevelado`) contiene una referencia inmutable a la imagen original, una copia de trabajo mutable (`imagenTrabajo`) y el flag `verOriginal`.

La clase abstracta `CapaFiltroHandler` define el método plantilla `procesar(PeticionRevelado)`:
1. Si la capa está `activa`, ejecuta `aplicar(peticion)`.
2. Si `aplicar(peticion)` retorna `true` y existe `siguiente`, delega con `siguiente.procesar(peticion)`.
3. Si retorna `false`, **interrumpe la cadena (cortocircuito)**.

```mermaid
flowchart LR
    P["PeticionRevelado"] --> VO["VistaOriginalHandler (Fijo)"]
    VO -- "verOriginal == true (return)" --> FIN1["Fin: Imagen Original"]
    VO -- "siguiente" --> BC["BrilloContrasteHandler"]
    BC -- "siguiente" --> TC["TemperaturaColorHandler"]
    TC -- "siguiente" --> MB["ModoBocetoExclusivoHandler"]
    MB -- "Si activo: cortocircuito B/N (return)" --> FIN2["Fin: Boceto Monocromo"]
    MB -- "Si inactivo: siguiente" --> PA["PixelArtHandler"]
    PA -- "siguiente" --> DS["DesenfoqueHandler"]
    DS --> FIN3["Fin: Imagen Revelada"]
```

### Eslabones implementados
- **`VistaOriginalHandler`** *(eslabón fijo inicial)*: si `verOriginal` es `true`, restaura `imagenOriginal` en la petición y corta la cadena sin procesar ningún filtro.
- **`BrilloContrasteHandler`**: ajusta contraste y luminosidad canal a canal.
- **`TemperaturaColorHandler`**: desplaza el balance cromático entre tonos fríos (azul) y cálidos (rojo/ámbar).
- **`PixelArtHandler`**: promedia bloques cuadrados de tamaño configurable (`1–24 px`).
- **`DesenfoqueHandler`**: aplica un suavizado *box blur* separable de dos pasadas (`0–8 px`).
- **`ModoBocetoExclusivoHandler`** *(cortocircuito artístico)*: calcula la luminancia, detecta bordes mediante operador Sobel 3×3 en alto contraste blanco/negro y detiene la propagación hacia las capas situadas debajo, que aparecen visualmente atenuadas en la interfaz.

`PipelineRevelado` re-enlaza dinámicamente todos los eslabones mediante `setSiguiente(...)` cada vez que el usuario reordena, activa o desactiva una capa.

---

## Requisitos previos

- **JDK 17** (o superior, ej. Eclipse Temurin 17 / OpenJDK 17).
- **Apache Maven 3.8+** (en Linux/Ubuntu también requiere las librerías gráficas estándar de escritorio/GTK incluidas en entornos con sesión X11/Wayland).

---

## Ejecución multiplataforma

Gracias a `javafx-maven-plugin`, Maven resuelve automáticamente los binarios de JavaFX para el sistema operativo actual (`win` o `linux`) sin configuraciones manuales de SDK.

### Windows (PowerShell o CMD)

```powershell
git clone https://github.com/alu0101679525/ChainOfResponsibility.git
cd ChainOfResponsibility
mvn clean javafx:run
```

### Ubuntu / Linux

```bash
sudo apt update && sudo apt install -y openjdk-17-jdk maven
git clone https://github.com/alu0101679525/ChainOfResponsibility.git
cd ChainOfResponsibility
mvn clean javafx:run
```

Para compilar únicamente sin lanzar la ventana:

```bash
mvn clean compile
```
