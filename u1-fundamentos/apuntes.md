# U1 · Fundamentos de IA Generativa

---

## 1. Ecosistema IA → ML → DL → LLM  [clase] [libro: Raschka, cap. 1.1]
**Resumen.** Los LLM son una aplicación concreta del deep learning, que a su vez es un subconjunto del machine learning dentro de la IA. GenAI es el uso de redes profundas para *crear* contenido nuevo (texto, imagen, audio).

**Conceptos clave.** AI · machine learning · deep learning · LLM · GenAI · feature extraction

**Explicación.**
```
AI ─ sistemas con inteligencia "humana" (incluye reglas, sistemas expertos, lógica difusa…)
 └─ ML ─ algoritmos que aprenden reglas desde datos
     └─ DL ─ ML con redes neuronales de muchas capas (≥3)
         └─ LLM ─ red profunda que procesa y genera texto     ← GenAI cruza DL: crear contenido
```
- **ML tradicional vs DL** [libro]: en ML tradicional un experto define las *features* a mano (p. ej. para spam: frecuencia de "gratis", número de "!", mayúsculas). En DL la red las aprende sola. **Ambos siguen necesitando etiquetas** en el aprendizaje supervisado (spam / no spam).
- **NLP antes de los LLM** [clase]: modelos específicos por tarea (clasificar, traducir) que **no generaban texto original**. Los LLM cubren muchas tareas con un solo modelo.

**Leer en el libro.** Raschka 1.1 (fig. 1.1).

**Preguntas de repaso.** 1.1 · 1.2

---

## 2. ¿Qué es un LLM?  [clase] [libro: Raschka, cap. 1.1–1.2]
**Resumen.** Red neuronal profunda entrenada en una tarea simple: **predecir la siguiente palabra (token)** dado el contexto previo. De esa tarea trivial emergen capacidades complejas.

**Conceptos clave.** next-word prediction · parámetros (weights) · "large" · understanding

**Explicación.**
- **"Large" tiene dos ejes** [clase + libro]:
  - *Escala de parámetros (el motor):* los pesos ajustables de la red; decenas o cientos de miles de millones. GPT-3: 175B parámetros y 96 capas transformer.
  - *Escala de datos (el combustible):* volumen de texto crudo de entrenamiento (§6).
- **"Entender"** [libro]: el LLM procesa y genera texto coherente y contextual; no implica conciencia ni comprensión humana.
- **Por qué funciona la predicción de la siguiente palabra:** explota la naturaleza secuencial del lenguaje. Para acertar, el modelo tiene que internalizar sintaxis, semántica y conocimiento del mundo.
- **Aplicaciones** [libro 1.2]: traducción, generación de texto, análisis de sentimiento, resumen, código, chatbots y asistentes, recuperación de conocimiento en dominios especializados (medicina, derecho).

**Leer en el libro.** Raschka 1.1, 1.2.

**Preguntas de repaso.** 2.1 · 2.2

---

## 3. Etapas: pretraining y fine-tuning  [complemento] [libro: Raschka, cap. 1.3, 1.5]

**Resumen.** Un LLM se crea en dos fases. *Pretraining* sobre texto crudo sin etiquetas produce un **foundation (base) model**. *Fine-tuning* con un dataset etiquetado más pequeño lo especializa.

**Conceptos clave.** pretraining · self-supervised learning · foundation/base model · fine-tuning (instruction / classification) · custom LLM

**Explicación.**
```mermaid
flowchart LR
  A["Texto crudo, sin etiquetas<br/>(web, libros, Wikipedia…)"] -->|pretraining<br/>next-word prediction| B["Foundation model<br/>completa texto, few-shot"]
  B -->|fine-tuning<br/>dataset etiquetado| C["Instruction FT<br/>pares instrucción→respuesta<br/>(asistente/chat)"]
  B -->|fine-tuning| D["Classification FT<br/>texto→clase<br/>(spam)"]
```
- **Self-supervised:** la etiqueta sale del propio dato (la siguiente palabra). Por eso se pueden usar corpus enormes sin anotar.
- **Costo:** el pretraining de GPT-3 se estima en ~4,6 M USD de cómputo. Por eso se reutilizan pesos abiertos y solo se hace fine-tuning.
- **ChatGPT original** = GPT-3 + instruction fine-tuning (método InstructGPT).
- **Ventajas de un LLM propio** (1.3): privacidad de datos, despliegue local (menos latencia y costo) y control. Los modelos especializados (p. ej. BloombergGPT) pueden superar a los generales en su dominio.

**Leer en el libro.** Raschka 1.3, 1.5 (último párrafo), 1.6; 6.1 y 7.1 cuando toque profundizar.

**Preguntas de repaso.** 3.1 · 3.2 · 3.3

---

## 4. Arquitectura Transformer  [clase] [libro: Raschka, cap. 1.4]
**Resumen.** Arquitectura de 2017 ("Attention Is All You Need"), creada para traducción automática. Tiene un **encoder** que convierte el texto en vectores con contexto y un **decoder** que genera la salida palabra por palabra. Su pieza clave es el **mecanismo de (self-)attention**.

**Conceptos clave.** encoder · decoder · self-attention · contexto global · long-range dependencies

**Explicación.**
```mermaid
flowchart LR
  I["Texto de entrada<br/>'This is an example'"] --> P1[Preprocesamiento<br/>tokens → embeddings] --> E[ENCODER<br/>ve TODO el input]
  E -->|vectores con contexto| D[DECODER]
  O["Salida parcial<br/>'Das ist ein'"] --> P2[Preprocesamiento] --> D
  D --> N["siguiente palabra: 'Beispiel'"]
```
- **Encoder** [clase]: recibe el texto y lo traduce a vectores. **Decoder** [clase]: toma esos vectores y genera el texto de salida.
- **Atención** [clase]: permite evaluar la *importancia relativa* de cada palabra respecto de las demás.
  - **Contexto global:** se analiza toda la secuencia, no solo una ventana local.
  - **Resolución de ambigüedad:** el significado de una palabra se ajusta con los pesos de las palabras circundantes (p. ej. "banco" junto a "dinero" o junto a "parque").
- **Por qué revolucionó NLP** [complemento]: las RNN procesan token a token, en secuencia, y "olvidan" dependencias lejanas. La atención conecta cualquier par de posiciones directamente y se paraleliza en GPU. Desarrollo completo en §10–§14.
- **Transformer ≠ LLM** [libro, recuadro en 1.5]: hay transformers para visión, y hay LLMs basados en arquitecturas recurrentes o convolucionales, que buscan eficiencia. "LLM" suele usarse como sinónimo de LLM tipo GPT basado en transformer.

**Leer en el libro.** Raschka 1.4 y recuadro "Transformers vs. LLMs"; cap. 3 completo para la sem. 2.

**Preguntas de repaso.** 4.1 · 4.2 · 4.3

---

## 5. BERT vs GPT; GPT como modelo autorregresivo  [clase] [libro: Raschka, cap. 1.4, 1.6]
**Resumen.** BERT usa solo el **encoder** y se entrena con *masked word prediction*: sirve para comprender y clasificar. GPT usa solo el **decoder** y se entrena con *next-word prediction*: sirve para generar. GPT es **autorregresivo**, porque cada token generado se reinyecta como entrada.

**Conceptos clave.** BERT · GPT · masked LM · autoregressive · unidirectional · zero-shot · few-shot · emergent behavior

**Explicación.**
| | BERT | GPT |
|---|---|---|
| Parte del transformer | Encoder | Decoder |
| Entrenamiento | Rellenar palabras enmascaradas: "This is an __ of…" | Predecir la siguiente palabra |
| Dirección | **Bidireccional**: ve izquierda y derecha | **Unidireccional**: izquierda→derecha |
| Fuerte en | Clasificación, sentimiento (X lo usa para detectar toxicidad) | Generación, traducción, resumen, código |

```
Iteración 1:  "This is an"              → [GPT] → "example"
Iteración 2:  "This is an example"      → [GPT] → "of"
Iteración 3:  "This is an example of"   → [GPT] → ...      (la salida anterior es la nueva entrada)
```
- **Zero-shot:** resolver una tarea nueva sin ejemplos ("Translate English to German: breakfast =>"). **Few-shot:** a partir de unos pocos ejemplos en el input. En clase: "redacción y resolución de tareas sin entrenamiento".
- **Emergent behavior** [libro 1.6]: capacidades para las que el modelo no fue entrenado explícitamente (p. ej. traducir) y que surgen de la escala y de la diversidad de datos. Es un concepto central del RA de la U1.

**Leer en el libro.** Raschka 1.4 (fig. 1.5, 1.6), 1.6 (fig. 1.7, 1.8).

**Preguntas de repaso.** 5.1 · 5.2 · 5.3

---

## 6. Escala de datos: dataset de GPT-3  [clase] [libro: Raschka, cap. 1.5]
**Resumen.** Los LLM se preentrenan con cientos de miles de millones de tokens de fuentes diversas. Esa escala y esa diversidad son las que permiten la generalización.

**Explicación.** Tabla 1.1 de Raschka:
| Dataset | Tokens | % de tokens disponibles (calc.) | **Proporción en el entrenamiento** (libro) |
|---|---|---|---|
| CommonCrawl (filtrado) | 410 B | 82 % | 60 % |
| WebText2 | 19 B | 4 % | 22 % |
| Books1 | 12 B | 2 % | 8 % |
| Books2 | 55 B | 11 % | 8 % |
| Wikipedia | 3 B | 0,6 % | 3 % |

- **Disponible ≠ entrenado:** la tercera columna es la cuota de tokens disponibles y la cuarta la proporción de muestreo real. Las fuentes de mayor calidad (WebText2, Wikipedia) se *sobremuestrean*. De los 499 B tokens disponibles solo se entrenó con **300 B**.

- CommonCrawl ocupa ~570 GB. LLaMA añadió arXiv y StackExchange. Dolma (2024) es un corpus abierto comparable, de 3 T tokens.

**Leer en el libro.** Raschka 1.5, tabla 1.1 y recuadro "GPT-3 dataset details".

**Preguntas de repaso.** 6.1

---

## 7. Word embeddings  [clase] [libro: Raschka, cap. 2.1]
**Resumen.** Las redes neuronales solo operan con números. El texto es **categórico** y no estructurado, así que se mapea cada palabra (o token) a un **vector continuo** en un espacio de alta dimensión, donde la **cercanía geométrica refleja similitud semántica**.

**Conceptos clave.** embedding · espacio vectorial continuo · dimensión · Word2Vec · contextual embedding · cosine similarity

**Explicación.**
- **Embedding en general** [libro]: mapeo de objetos discretos (palabras, imágenes, documentos) a puntos de un espacio continuo. Cada tipo de dato necesita su propio modelo de embedding: uno de texto no sirve para audio.
- **Word2Vec** [clase + libro]: entrena una red que predice el contexto de una palabra (o la palabra a partir de su contexto). Idea: *palabras que aparecen en contextos similares tienen significados similares*. Asigna un **vector fijo por palabra, sin importar el contexto**.
- **Contextual embedding** [clase]: el vector de una palabra depende de la oración. "banco" tiene vectores distintos en "banco de peces" y en "banco central". Los LLM los producen como embeddings de salida mediante la atención (Raschka cap. 3).
- **En los LLM** [libro]: la capa de embedding es **parte del modelo y se entrena junto con él**, en lugar de usar Word2Vec preentrenado. Así queda optimizada para la tarea y los datos.
- **Dimensión:** es un compromiso entre expresividad y costo. GPT-2 pequeño (117M/125M): **768**. GPT-3 175B: **12 288**.
- **Relación con RAG** [libro]: para RAG se usan sobre todo embeddings de **oración, párrafo o documento**, no de palabra (Raschka 2.1). RAG busca fragmentos por similitud de embeddings (U3).

```
2D (ilustrativo, fig. 2.3):   eagle·duck·goose   (aves juntas)
                              Germany–Berlin  ≈  England–London   (relación país→capital)
                              long·longer·longest
```

**En Java.** La similitud semántica se mide con **cosine similarity**, que es la base de la búsqueda vectorial en RAG:
```java
static double cosine(double[] a, double[] b) {
    double dot = 0, na = 0, nb = 0;
    for (int i = 0; i < a.length; i++) {
        dot += a[i] * b[i];
        na  += a[i] * a[i];
        nb  += b[i] * b[i];
    }
    return dot / (Math.sqrt(na) * Math.sqrt(nb));   // 1 = misma dirección, 0 = ortogonales
}
```

**Leer en el libro.** Raschka 2.1 (fig. 2.2, 2.3); 2.7 y 2.8 para la sem. 4.

**Preguntas de repaso.** 7.1 · 7.2 · 7.3

---

## 8. Tokenización y token IDs  [clase] [libro: Raschka, cap. 2.2–2.4]
**Resumen.** Tokenizar es partir el texto en **tokens** (palabras, subpalabras o signos) y asignar a cada uno un **token ID** entero mediante un **vocabulario**. Los special tokens marcan límites y casos especiales. Es la primera etapa del pipeline de entrada del LLM.

**Conceptos clave.** token · tokenizer · vocabulario · token ID · encode/decode · special tokens (`<|unk|>`, `<|endoftext|>`, BOS, EOS, PAD)

**Explicación.**
Pipeline de entrada:
| Etapa | Formato | Propósito |
|---|---|---|
| Tokenización | Strings | Dividir el texto en unidades |
| Token IDs | Enteros | Representación numérica: índice en el vocabulario |
| Special tokens | Marcadores de control | Gestionar límites y casos especiales (palabra desconocida, separación de documentos, relleno) |
| Embeddings (§9) | Vectores de punto flotante | Capturar semántica (y posición) |

```
"Hello, world. This is a test."
  → tokens    [Hello][,][world][.][This][is][a][test][.]      9 tokens (sin espacios)
  → IDs       vocab.get(token) por cada token
  → embeddings
```
- **Nº de tokens ≥ nº de palabras** [clase 14/10]: los signos son tokens propios, y con BPE (§8.1) una palabra rara se parte en varias subpalabras. Raschka 1.5: el nº de tokens es "aproximadamente" igual al de palabras más signos.
- **Tokenizador por regex** [clase + libro 2.2]: se divide por espacios y signos de puntuación. Raschka usa `re.split(r'([,.]|\s)', text)` y luego descarta los elementos que son solo espacio. **No** se pasa a minúsculas, porque las mayúsculas aportan información (nombres propios, estructura de la oración). Quitar los espacios ahorra memoria y cómputo, pero en código (Python, YAML) la indentación importa y conviene conservarlos.
  - En Java, `String.split` **descarta** los delimitadores (los grupos de captura de Python no aplican), así que hay que usar lookarounds (ver "En Java").
- **Vocabulario** [clase + libro 2.3]: se tokeniza todo el corpus, se eliminan duplicados, se ordena alfabéticamente y se asigna un ID consecutivo a cada token único. Con "The Verdict" salen 1 130 tokens únicos y las primeras entradas son `('!', 0)`, `('"', 1)`, …: los signos van primero por su orden en Unicode.
  - **encode:** texto → tokens → IDs (`vocab.get`). **decode:** IDs → tokens (vocabulario inverso `ID → token`) → texto, quitando el espacio antes de los signos.
  - El vocabulario se construye **una vez** a partir del corpus de entrenamiento. Una palabra que no está en él provoca error al codificar, y por eso existen los special tokens.
- **Special tokens** [clase + libro 2.4] (marcadores de contexto):

  | Token | Uso |
  |---|---|
  | `<\|unk\|>` | Reemplaza palabras fuera del vocabulario (*out-of-vocabulary*) |
  | `<\|endoftext\|>` | **Separa** documentos independientes concatenados para el entrenamiento; GPT también lo usa como padding |
  | `[BOS]` / `[EOS]` | Inicio y fin de secuencia (otros modelos) |
  | `[PAD]` | Relleno para igualar longitudes en un batch |

**En Java.** Las dos variantes reproducen la división del libro:
```java
import java.util.*;
import java.util.regex.*;

// Variante corta, para "Hello, world. This is a test." → 9 tokens (probado con JDK 25)
// \s+ consume los espacios; los lookarounds cortan antes y después de "," y "." sin perderlos.
String[] tokens = text.split("\\s+|(?<=[,.])|(?=[,.])");

// Variante completa (todos los signos de Raschka 2.2, incluido "--")
static List<String> tokenize(String text) {
    List<String> tokens = new ArrayList<>();
    Matcher m = Pattern.compile("--|[,.:;?_!\"()']|(?:(?!--)[^\\s,.:;?_!\"()'])+").matcher(text);
    while (m.find()) tokens.add(m.group());
    return tokens;   // "Hello, world. Is this-- a test?" → [Hello, ,, world, ., Is, this, --, a, test, ?]
}

// Vocabulario: únicos + orden alfabético + ID consecutivo
static Map<String, Integer> buildVocab(List<String> tokens) {
    List<String> unique = new ArrayList<>(new TreeSet<>(tokens));   // TreeSet: sin duplicados y ordenado
    unique.addAll(List.of("<|endoftext|>", "<|unk|>"));             // special tokens al final, como en el libro
    Map<String, Integer> vocab = new LinkedHashMap<>();
    for (int i = 0; i < unique.size(); i++) vocab.put(unique.get(i), i);
    return vocab;
}
```

**Leer en el libro.** Raschka 2.2–2.4 (fig. 2.4–2.10, listados 2.3 y 2.4 `SimpleTokenizerV1/V2`).

**Preguntas de repaso.** 8.1 · 8.2 · 8.3

### 8.1 Byte pair encoding (BPE)  [clase] [libro: Raschka, cap. 2.5]
**Resumen.** Algoritmo de tokenización por **subpalabras** usado por GPT-2, GPT-3 y el ChatGPT original. Construye el vocabulario fusionando iterativamente los pares de caracteres o subpalabras más frecuentes. Así el vocabulario tiene tamaño fijo (50 257 en GPT-2) y **cualquier palabra** se puede codificar, aunque no haya aparecido en el entrenamiento.

**Explicación.**
- **Origen** [clase + complemento]: BPE nació como algoritmo de **compresión de datos** (Gage, 1994), que reemplazaba el par de bytes más frecuente por un byte nuevo. La tokenización adapta esa idea: el par de símbolos más frecuente se fusiona en un token nuevo.
- **Cómo se construye** [libro 2.5]:
  ```
  1. Vocabulario inicial = caracteres individuales (a, b, …, " ", …)
  2. Contar los pares adyacentes más frecuentes en el corpus   ("d"+"e" → "de", común en define, depend, made, hidden)
  3. Fusionarlos en un nuevo token y repetir                   (caracteres → subpalabras → palabras frecuentes)
  4. Parar al llegar al tamaño de vocabulario deseado (GPT-2: 50 257)
  ```
- **Palabras desconocidas:** `"someunknownPlace"` se parte en subpalabras conocidas o, en el peor caso, en caracteres sueltos. Por eso no hace falta `<|unk|>`.
- **"Reduce el tamaño del vocabulario"** (notas): es cierto **comparado con un vocabulario de palabras completas**, que tendría que contener todas las palabras, flexiones y nombres propios y aun así fallaría con palabras nuevas. El compromiso: palabras frecuentes = 1 token; raras = varios tokens (secuencias más largas).
- **En la práctica** [libro]: no se implementa a mano. Se usa `tiktoken` (OpenAI, Python/Rust). En el curso se usa su equivalente en Java, **jtokkit** (práctica `practicas/taller3/01.tokenizer`).

**En Java** [práctica 01.tokenizer]. Probado con jtokkit 1.1.0 y JDK 25:
```java
EncodingRegistry registry = Encodings.newDefaultEncodingRegistry();
Encoding tokenizer = registry.getEncodingForModel(ModelType.TEXT_DAVINCI_001);   // → r50k_base
// equivalente y más explícito: registry.getEncoding(EncodingType.R50K_BASE)

IntArrayList ids = tokenizer.encode("Hello, do you like tea? someunknowplace");
// 11 tokens: [15496, 11, 466, 345, 588, 8887, 30, 617, 2954, 2197, 5372]
//            [Hello][,][ do][ you][ like][ tea][?][ some][unk][now][place]
String back = tokenizer.decode(ids);   // reconstruye el texto exacto
```
- `r50k_base` es el vocabulario de GPT-2/GPT-3 (50 257 tokens), el mismo que `tiktoken.get_encoding("gpt2")` en Raschka: los IDs coinciden con el libro (15496 = "Hello"). `cl100k_base` (GPT-3.5/4) da otros IDs.
- **El espacio va dentro del token** (`" do"`, `" you"`). A diferencia del tokenizador regex de §8, BPE no descarta los espacios, y por eso `decode` reconstruye el texto exacto.
- **La palabra inventada no da error:** se parte en `some + unk + now + place`. Esto demuestra en la práctica por qué no hace falta `<|unk|>`.
- **Diferencia con tiktoken:** en jtokkit 1.1.0, `encode` lanza `UnsupportedOperationException` si el texto contiene `<|endoftext|>`, y `encodeOrdinary` lo trata como texto normal (`<`, `|`, `end`, …). No hay forma de obtener el ID 50256 como hace Raschka con `allowed_special={"<|endoftext|>"}`.

**Leer en el libro.** Raschka 2.5 (fig. 2.11) y el enlace a la implementación de BPE desde cero. Documentación de jtokkit: https://jtokkit.knuddels.de/docs/getting-started/usage

**Preguntas de repaso.** 8.4 · 8.5

---

## 9. Token embeddings: la embedding layer  [clase] [libro: Raschka, cap. 2.7–2.8]
**Resumen.** La **embedding layer** es una matriz de pesos de tamaño `vocab_size × d` (una fila por token, una columna por dimensión). Se inicializa con valores aleatorios y **se aprende durante el entrenamiento** junto con el resto del LLM. Obtener el embedding de un token es **indexar la fila** con su ID.

**Conceptos clave.** embedding layer · weight matrix · lookup · output_dim · positional embedding (absolute/relative) · input embedding

**Explicación.**
```
IDs de la frase: [2, 3, 5, 1]

Matriz de embeddings (vocab=6, d=3), aleatoria al inicio y ajustada al entrenar:
  fila 0  [ 0.34, -0.18, -0.17]
  fila 1  [ 0.92,  1.58,  1.30]  ←─┐
  fila 2  [ 1.28, -0.20, -0.16]  ←─┤  lookup: la fila i es el embedding del token con ID i
  fila 3  [-0.40,  0.97, -1.15]  ←─┤
  fila 4  [-1.16,  0.33, -0.63]    │
  fila 5  [-2.84, -0.78, -1.41]  ←─┘
Resultado: matriz 4×3 (una fila por token de la frase)
```
- **Dimensión fija** [clase]: la dimensión es un hiperparámetro. En clase se usó 128; Raschka usa 3 en el ejemplo de juguete y 256 en el de GPT. Los modelos reales usan 768 (GPT-2 pequeño) o 12 288 (GPT-3).
- **Lookup = one-hot × matriz** [libro]: indexar la fila *i* equivale a multiplicar un vector one-hot por la matriz, pero sin hacer la multiplicación. Por eso es una capa entrenable como cualquier capa lineal.
- **Embeddings posicionales** [libro: Raschka 2.8]: la self-attention (§11) no sabe en qué orden vienen los tokens, porque el mismo token tiene el mismo vector en cualquier posición. Por eso se **suma** un vector de posición:
  ```
  input embedding = token embedding (según el ID) + positional embedding (según la posición 0,1,2…)
  ```
  - **Absolute** (GPT): un vector aprendido por cada posición hasta `context_length`.
  - **Relative**: codifican la distancia entre tokens y generalizan mejor a secuencias de longitud no vista.
  - El transformer original (2017) usaba codificación posicional **fija** (senos y cosenos) [complemento]; GPT la aprende [libro].

**Leer en el libro.** Raschka 2.7 y 2.8 (fig. 2.15–2.19).

**Preguntas de repaso.** 9.1 · 9.2 · 9.3

---

## 10. Por qué atención: el problema de las RNN  [clase] [libro: Raschka, cap. 3.1–3.2]
**Resumen.** Antes del transformer, la traducción automática usaba **RNN encoder-decoder**. El encoder comprime toda la frase en **un solo hidden state** final y el decoder solo trabaja con ese estado, así que se pierde contexto en frases largas. La atención (primero Bahdanau 2014 sobre RNN, luego el transformer 2017 sin RNN) deja que cada paso de salida consulte **todas** las posiciones de entrada.

**Conceptos clave.** RNN · hidden state · encoder-decoder · long-range dependency · Bahdanau attention · self-attention

**Explicación.**
- **No se puede traducir palabra por palabra** [clase]: "El gato se comió el pescado" traducido literalmente da "The cat **itself** ate the fish". El "se" no tiene equivalente directo; traducir bien exige alinear la gramática y mirar palabras anteriores o posteriores. El ejemplo del libro es alemán→inglés: "Kannst du mir helfen…" → "Can you me help…".
- **RNN encoder-decoder** [libro 3.1]:
  ```
  ENCODER:  x1 → h1 → h2 → h3 → … → hT  ──(solo hT)──▶  DECODER: s1 → s2 → …  → salida
                     (h1…hT-1 se pierden para el decoder)
  ```
  - **La limitación** [libro 3.1]: el decoder **no puede acceder a los hidden states anteriores del encoder**; depende solo del estado final, que debe resumir toda la frase, y por eso pierde contexto cuando las dependencias son lejanas.
- **Bahdanau (2014)** [libro 3.2]: añade atención a la RNN. En cada paso, el decoder pondera **todos** los hidden states del encoder. Es la atención "tradicional": relaciona **dos secuencias distintas** (entrada ↔ salida).
- **Transformer (2017)** [clase + libro]: **elimina la RNN** y se queda solo con atención. La *self*-attention relaciona posiciones **dentro de una misma secuencia** (de ahí el "self"). Eso permite el procesamiento en paralelo y conecta directamente cualquier par de tokens.
- **Encoder vs decoder** [clase 21/10]: el encoder procesa la entrada y modela la relación entre todas sus palabras (**bidireccional**, cf. BERT). El decoder es "el creativo": genera la salida token a token (cf. GPT, §5).
- **Embedding estático vs contextual** [clase]: estático = vector fijo por token (Word2Vec, o la embedding layer de §9). Contextual = vector que cambia según la frase; **la self-attention es justamente lo que convierte uno en otro**.

**Leer en el libro.** Raschka 3.1–3.2 (fig. 3.3–3.6).

**Preguntas de repaso.** 10.1 · 10.2

---

## 11. Self-attention simplificada: context vectors  [clase] [libro: Raschka, cap. 3.3]
**Resumen.** Para cada token *i* se calcula un **context vector** `z(i)`: un embedding enriquecido que es el **promedio ponderado de todos los embeddings de la frase**. Los pesos salen de la similitud (producto punto) entre el token *i* y cada token *j*, normalizada con softmax.

**Conceptos clave.** attention score ω · attention weight α · softmax · context vector z · producto punto

**Explicación.** Con la frase de la clase y del libro, "Your journey starts with one step", y la *query* = "journey" = x(2):
```
1. Scores    ω2j = x(2) · x(j)           → [0.95, 1.50, 1.48, 0.84, 0.71, 1.09]
2. Pesos     α2j = softmax(ω2j)          → [0.14, 0.24, 0.23, 0.12, 0.11, 0.16]   (suman 1)
3. Contexto  z(2) = Σj α2j · x(j)        → [0.44, 0.65, 0.57]
             = α21·x(1) + α22·x(2) + … + α26·x(6)
```
- **α = importancia** de cada palabra para la palabra actual [clase].
- **Softmax** [clase + libro]: `softmax(xi) = e^xi / Σj e^xj`. Normaliza los scores para que sean positivos y sumen 1, y así se pueden interpretar como probabilidades o proporciones. Frente a dividir por la suma, maneja mejor los valores extremos y negativos.
- **Producto punto como similitud** [clase]:
  - Valores del libro: journey·starts = x(2)·x(3) = **1.4754**; journey·Your = x(2)·x(1) = **0.9544**.
  - "Similares = 1, distintas = 0" vale para la **cosine similarity** (vectores normalizados). El producto punto **no está acotado**: journey·journey = 1.495 > 1, y puede ser negativo (vectores opuestos). Coseno: 1 = misma dirección, 0 = ortogonales, −1 = opuestos.
- **Matricialmente** (todas las queries a la vez): `Ω = X·Xᵀ`, `A = softmax(Ω)` por filas, `Z = A·X`.

**En Java.** Reproduce los números del libro (probado con JDK 25):
```java
static double dot(double[] a, double[] b) {
    double s = 0;
    for (int i = 0; i < a.length; i++) s += a[i] * b[i];
    return s;
}

static double[] softmax(double[] x) {
    double max = Arrays.stream(x).max().orElseThrow(), sum = 0;   // restar el máximo evita overflow de exp
    double[] e = new double[x.length];
    for (int i = 0; i < x.length; i++) { e[i] = Math.exp(x[i] - max); sum += e[i]; }
    for (int i = 0; i < x.length; i++) e[i] /= sum;
    return e;
}

static double[] contextVector(double[][] x, int q) {
    double[] scores = new double[x.length];
    for (int j = 0; j < x.length; j++) scores[j] = dot(x[q], x[j]);
    double[] alpha = softmax(scores);
    double[] z = new double[x[0].length];
    for (int j = 0; j < x.length; j++)
        for (int c = 0; c < z.length; c++) z[c] += alpha[j] * x[j][c];
    return z;   // q=1 ("journey") → [0.4419, 0.6515, 0.5683]
}
```

**Leer en el libro.** Raschka 3.3.1–3.3.2 (fig. 3.7–3.11).

**Preguntas de repaso.** 11.1 · 11.2 · 11.3

---

## 12. Self-attention con pesos entrenables (Q, K, V)  [clase] [libro: Raschka, cap. 3.4]
**Resumen.** La versión real (*scaled dot-product attention*) proyecta cada embedding con tres matrices entrenables `Wq`, `Wk`, `Wv`, que producen query, key y value. Los scores son `q·k`, se **escalan por √d_k**, se normalizan con softmax y el context vector es la suma ponderada de los **values**.

**Conceptos clave.** W_query · W_key · W_value · query · key · value · scaled dot-product attention · d_k

**Explicación.**
```
Paso 1  q(i) = x(i)·Wq     k(j) = x(j)·Wk     v(j) = x(j)·Wv      (Wq, Wk, Wv: d_in × d_out, entrenables)
Paso 2  ωij = q(i) · k(j)                                          attention scores
Paso 3  αij = softmax_j( ωij / √d_k )                              attention weights (suman 1)
Paso 4  z(i) = Σj αij · v(j)                                       context vector

Matricial:  Z = softmax( Q·Kᵀ / √d_k ) · V
```
- **Por qué √d_k:** en el paso 3 los scores se dividen por **√d_k** (dimensión de las keys) **antes** del softmax. Sin esa división, con dimensiones grandes (>1 000 en GPT) los productos punto crecen, el softmax se vuelve casi un escalón y los gradientes se acercan a cero, lo que frena o estanca el entrenamiento. Por eso se llama **scaled** dot-product attention.
- **Notación** [libro]: **ω (omega)** para los scores sin normalizar y **α** para los pesos normalizados. No confundir ω con las matrices de pesos W.

- **Analogía de base de datos** [libro]: la *query* es lo que el token busca, la *key* es la etiqueta con la que cada token se ofrece para ser encontrado y el *value* es el contenido que entrega si lo eligen. Separar los tres roles da al modelo más libertad que usar el mismo `x` para todo (§11).
- **Qué se entrena** [clase]: las matrices `Wq`, `Wk`, `Wv`. Son lo que permite "asignar diferentes niveles de atención" aprendidos de los datos. **Weight parameters** (valores de W, se entrenan) ≠ **attention weights** (α, se recalculan con cada entrada).

**Leer en el libro.** Raschka 3.4.1–3.4.2 (fig. 3.14–3.18, recuadros "The rationale behind scaled-dot product attention" y "Why query, key, and value?").

**Preguntas de repaso.** 12.1 · 12.2 · 12.3

---

## 13. Causal attention y dropout  [clase] [libro: Raschka, cap. 3.5]
**Resumen.** En un modelo generativo tipo GPT, el token *i* **solo puede atender a los tokens j ≤ i**: no puede ver el futuro que tiene que predecir. Para eso se aplica una **máscara causal**. El **dropout** apaga al azar algunos pesos de atención durante el entrenamiento para reducir el overfitting.

**Conceptos clave.** causal (masked) attention · máscara triangular · −∞ · dropout · overfitting

**Explicación.**
```
Scores con máscara (antes del softmax):     Pesos tras softmax (cada fila suma 1):
         Your  journey starts …                      Your  journey starts …
Your     s11   -inf    -inf                 Your     1.00  0       0
journey  s21   s22     -inf                 journey  α21   α22     0
starts   s31   s32     s33                  starts   α31   α32     α33
```
- **Cómo se implementa** [libro]: se ponen a **−∞** los scores por encima de la diagonal **antes** del softmax (`e^−∞ = 0`). Así los pesos futuros valen 0 y las filas siguen sumando 1.
  - Poner ceros **después** del softmax rompe la suma 1 y obliga a renormalizar; con −∞ antes del softmax se hace en un paso. El resultado es el mismo y no hay "fuga" de información futura.
- **Por qué** [complemento]: en el entrenamiento se predicen todas las posiciones en paralelo. Sin máscara, la posición *i* vería la palabra *i+1*, que es la respuesta. Esto es lo que hace **unidireccional** a GPT (§5); BERT no usa máscara causal y por eso es bidireccional.
- **Dropout** [clase + libro 3.5.2]: durante el **entrenamiento** se anula al azar un porcentaje de unidades. En la atención se aplica normalmente a la **matriz de pesos α**. Los valores que sobreviven se escalan por `1/(1−p)` (con p = 0,5, ×2) para mantener la magnitud total. **Solo se usa al entrenar**; en inferencia se desactiva. GPT usa p = 0,1–0,2; el 50 % del libro es solo didáctico.

**Leer en el libro.** Raschka 3.5.1–3.5.3 (fig. 3.19–3.23, clase `CausalAttention`).

**Preguntas de repaso.** 13.1 · 13.2 · 13.3

---

## 14. Multi-head attention  [clase] [libro: Raschka, cap. 3.6]
**Resumen.** Se ejecutan **varias atenciones causales en paralelo** ("cabezas"), cada una con sus propias `Wq`, `Wk`, `Wv`. Cada cabeza aprende a fijarse en un tipo distinto de relación. Las salidas se **concatenan** y pasan por una proyección de salida.

**Conceptos clave.** head · num_heads · concatenación · out_proj · d_out = num_heads × head_dim

**Explicación.**
```
x ─┬─▶ head 1 (Wq1, Wk1, Wv1) ─▶ Z1 ─┐
   ├─▶ head 2 (Wq2, Wk2, Wv2) ─▶ Z2 ─┼─▶ concat [Z1|Z2|…|Zh] ─▶ out_proj (lineal) ─▶ Z
   └─▶ head h …               ─▶ Zh ─┘
```
- **Por qué varias cabezas** [clase + complemento]: con una sola atención, cada token tiene **una** distribución de pesos y debe promediar todas las relaciones. Con varias, una cabeza puede captar sintaxis (sujeto↔verbo), otra correferencia (pronombre↔sustantivo), otra proximidad, etc.
- **Implementación** [libro 3.6]:
  - Las salidas de las cabezas se **concatenan**: 2 cabezas de `d_out=2` dan un vector de 4.
  - La implementación eficiente no apila módulos: usa **una** matriz grande y la **divide** en cabezas (reshape). Después aplica `out_proj`, una capa lineal que combina la información de las cabezas.
  - Escala real: **GPT-2 pequeño (117M) = 12 cabezas, embeddings de 768**. GPT-2 más grande (1,5B) = 25 cabezas, 1 600.

**Leer en el libro.** Raschka 3.6.1–3.6.2 (fig. 3.24–3.26, clase `MultiHeadAttention`).

**Preguntas de repaso.** 14.1 · 14.2

---

## 15. Sentence embeddings con un modelo local (e5 + ONNX)  [práctica 02.embeddings] [complemento]
**Resumen.** Un **embedding model** convierte una frase completa en **un solo vector** de dimensión fija. En la práctica se usa `multilingual-e5-small` (384 dimensiones), exportado a ONNX y ejecutado localmente con LangChain4j, sin API ni red. La similitud entre frases se mide con cosine similarity. Es la base de la búsqueda semántica y del RAG (U3 §1).

**Conceptos clave.** embedding model · sentence embedding · ONNX · mean pooling · normalización L2 · prefijos `query:`/`passage:` · cosine similarity

**Explicación.**
```
"query: Hola, como estas?"
   │ tokenizer (tokenizer.json, subpalabras)
   ▼
[CLS] tok1 tok2 … [SEP]  ──▶ encoder tipo BERT, 12 capas ──▶ 1 vector de 384 por token (contextual, §10)
   │ mean pooling: promedio de los vectores de todos los tokens
   ▼
1 vector de 384 ──▶ normalización L2 (norma = 1) ──▶ Embedding
```
- **Embedding layer (§9) ≠ embedding model.** La embedding layer es la tabla de lookup de *un token* dentro del LLM. Un embedding model es una red completa (aquí, un **encoder** como BERT, §5) cuya salida contextual se resume en un vector por *frase*. Raschka 2.1 lo menciona: para RAG se usan embeddings de oración o párrafo.
- **Pooling** [complemento]: el encoder da un vector por token, y hay que reducirlos a uno solo. `PoolingMode.MEAN` promedia todos los tokens; `CLS` usaría solo el del token `[CLS]`. Hay que usar **el pooling con el que se entrenó el modelo**. e5 usa *average pool* según su ficha en Hugging Face, así que MEAN es lo correcto.
- **Normalización** [LangChain4j 1.23]: `OnnxBertBiEncoder` normaliza el vector (norma L2 = 1; la práctica lo imprime: `Norma L2 = 1.0000`). Con vectores unitarios, **coseno = producto punto** (cf. §11).
- **Prefijos de e5** [ficha del modelo, FAQ 1]: e5 se entrenó con `"query: "` y `"passage: "` al inicio del texto, y sin ellos rinde peor.
  - Tarea **asimétrica** (búsqueda: pregunta corta → documentos): `query:` en la consulta y `passage:` en los documentos.
  - Tarea **simétrica** (similitud entre frases, clustering, features): `query:` en todos los textos.
- **Rango de los cosenos de e5** [ficha, FAQ 3]: se concentran entre ~0,7 y 1,0, porque se entrenó con temperatura 0,01 en la loss contrastiva (InfoNCE). Por eso "Que hora es?" frente a "Cual es el area de un circulo?" da 0,82 y no ≈ 0. **Lo que importa es el orden relativo**, no el valor absoluto: un umbral fijo como "> 0,5 = parecido" no sirve con este modelo.
- **Textos largos**: el modelo acepta como máximo 512 tokens (la ficha dice que trunca). LangChain4j **no trunca**: parte el texto en trozos de 510 tokens, calcula un embedding por trozo y los promedia ponderando por longitud. Aun así, en RAG conviene trocear los documentos (*chunking*, U3) en vez de depender de ese promedio.
- **ONNX** [complemento]: formato abierto para redes ya entrenadas. Permite ejecutar en Java (ONNX Runtime) un modelo que se entrenó en PyTorch, sin Python. Se necesitan dos archivos: `.onnx` (pesos y grafo) y `tokenizer.json` (vocabulario y reglas del tokenizador).

**En Java** [práctica, LangChain4j 1.23.0, probado con JDK 25]:
```java
OnnxEmbeddingModel model = new OnnxEmbeddingModel(
        Path.of("modelos/multilingual-e5-small.onnx"),
        Path.of("modelos/multilingual-e5-small-tokenizer.json"),
        PoolingMode.MEAN);

Embedding e1 = model.embed("query: Cual es el area de un circulo?").content();   // Response<Embedding>
Embedding e2 = model.embed("query: Cual es el area de un cuadrado?").content();
Embedding e3 = model.embed("query: Que hora es?").content();

e1.dimension();                         // 384
CosineSimilarity.between(e1, e2);       // 0.922  círculo–cuadrado
CosineSimilarity.between(e1, e3);       // 0.817  círculo–hora
CosineSimilarity.between(e2, e3);       // 0.821  cuadrado–hora
```
Resultados reales de la práctica: el orden (círculo–cuadrado > el resto) es lo que tiene sentido semántico.

> El modelo (~470 MB) no está en el repositorio: hay que descargar `onnx/model.onnx` y `onnx/tokenizer.json` desde el enlace de `practicas/taller3/02.embeddings/src/main/resources/modelo.txt` y guardarlos en `practicas/taller3/modelos/` como `multilingual-e5-small.onnx` y `multilingual-e5-small-tokenizer.json`.

- **Correcciones a la práctica** [práctica]: (1) el código de clase usaba rutas absolutas del laboratorio (`/home/labcom/…`), que no existen en otra máquina. La clase `Modelos` busca la carpeta en este orden: `-Dmodelos.dir=…`, la variable `MODELOS_DIR` o `modelos/` en el directorio de trabajo o en alguno de sus padres (funciona al ejecutar desde la raíz o desde el módulo). (2) `SimilitudMain` comparaba la frase 1 con la 3 dos veces; la tercera similitud ahora es 2–3.

**Leer en el libro.** Raschka 2.1 (último párrafo: embeddings de oración para RAG). Walls-AI 4.1 (paso 2 del RAG: "coordinates… called embeddings"). LangChain cap. 4 *From embeddings to search*. Referencia de clase: modelo de sentence embeddings `sentence-transformers/all-MiniLM-L6-v2` en Hugging Face (https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2).

**Preguntas de repaso.** 15.1 · 15.2 · 15.3 · 15.4
