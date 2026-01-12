# Traductor en ANTLR para el Lenguaje Ru
**Nombre:** Mónica Betsabé Mejía Escutia\
**Matricula:** 2213026176

**Nombre:** Mariana Abarca Antonio\
**Matricula:** 2213064265

## Descripción 
Este proyecto implementa un intérprete para el lenguaje Ru usando ANTLR4 para el análisis léxico y sintáctico, y JavaFX para proporcionar una interfaz gráfica. 

## Características del Lenguaje Ru
El lenguaje Ru permite:
- Declaración de variables con var
- Funciones con parámetros y retorno implícito
- Estructuras de control: if, else, while, for
- Operaciones aritméticas, lógicas y relacionales
- Entrada/salida básicas
- Soporte para funciones anidadas y recursión

## 📦 Estructura del Proyecto
```
src/
├── Ru.g4                 # Contiene la Gramática
├── MyVisitor.java        # Visitor que interpreta el lenguaje
├── RuInterprete.java     # Clase principal para ejecución
├── Main.java             # Interfaz gráfica con JavaFX
```

---

## Compilación y ejecución en IntelliJ
1. Abre el proyecto en IntelliJ
2. Navega a `TareaExamen/src`
3. Dentro del archivo `Ru.g4` haz clic derecho y selecciona **Generate ANTLR Recognizer**
4. Ejecuta `Main.java` dando clic derecho y selecciona **run**


## 🔍 Descripción de Componentes
### 1. Ru.g4
Define la gramática del lenguaje Ru (sintaxis de funciones, ciclos, expresiones, etc.).

### 2. RuLexer.java
Este es el analizador léxico, es generado automáticamente por ANTLR a partir del archivo `Ru.g4`. Se encarga de dividir el código fuente en tokens válidos del lenguaje ru.

### 3. RuParser.java
También generado por ANTLR. Construye el árbol de análisis sintáctico (parse tree) a partir de los tokens generados por el lexer, validando la estructura gramatical del programa Ru.

### 4. MyVisitor.java
Implementa la lógica de interpretación del lenguaje Ru recorriendo el árbol sintáctico y ejecuta las acciones correspondientes. Cada método sobrescribe el comportamiento para nodos específicos como `if`, `while`, `asignación`, `expr`, `funcion`, etc.


### 5. Main.java (Interfaz Gráfica)
Actúa como lanzadorde la aplicación, integrando todos los componentes. Inicializa la interfaz gráfica construida con JavaFX. Usa objetos como `RuLexer`, `RuParser`, `MyVisitor`, y componentes de JavaFX (`TextArea`, `Button`, etc.).

Permite:
- Iniciar traducción
- Salir del programa 
![alt text](src/imagenes/interfazP.jpg)

Al ingresar a `Iniciar Traducción` permite:
- Ejecutar 
- Abrir un archivo 
- Limpiar la ventana de código fuente
- Salir 
![alt text](src/imagenes/interfazP2.jpg)

Al ingresar a `Abrir archivo`:
- Abre una ventana que permite elegir archivos con extensión .ru
![alt text](src/imagenes/interfazP3.jpg)

Finalmente, al presionar el botón `Ejecutar`:
- Muestra un recuadro con el resultado en pantalla. 
![alt text](src/imagenes/interfazP4.jpg)

### 6. RuInterprete.java
 RuInterprete.java es la clase que coordina todo el proceso de ejecución del lenguaje Ru desde archivos .ru. Se encarga de leer el código fuente, aplicar el lexer y parser generados por ANTLR, recorrer el árbol de sintaxis con MyVisitor, y mostrar la salida generada directamente desde consola, sin necesidad de interfaz gráfica.

---

## 🔁 Explicación del Flujo
1. Se lanza la aplicación JavaFX con la clase `Main`.
2. El usuario puede escribir código directamente o cargar un archivo `.ru` desde el explorador de archivos.
3. Al presionar el botón de ejecutar:
   - Se obtiene el código fuente desde el área de texto.
   - Se pasa ese código a la clase RuInterprete.
4. En RuInterprete
    - Se crea un CharStream con el texto fuente. 
    - Se genera un conjunto de tokens con RuLexer
    - Se construye el árbol sintáctico con RuParser
    - Se crea un objeto MyVisitor, que recorre el árbol y ejecuta el código Ru interpretando cada sentencia.
5. Finalmente, la salida acumulada se muestra en el panel inferior de la interfaz.