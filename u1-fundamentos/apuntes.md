# U1 · Fundamentos de IA Generativa

> Entra en la **sumativa 1**. RA del sílabo: Transformers frente a RNN/CNN, rol de la atención y del escalado en las capacidades emergentes de los modelos fundacionales.

---

## 1. De la IA al LLM  [clase] [libro: Raschka, cap. 1.1–1.2]
**Resumen.** Un LLM es una red neuronal profunda entrenada para **predecir el siguiente token** a partir del contexto anterior. De esa tarea simple emergen capacidades complejas.

**Conceptos clave.** IA ⊃ ML ⊃ DL ⊃ LLM · GenAI · features · next-token prediction · parámetros

**Explicación.**
```
IA ─ sistemas con comportamiento "inteligente" (también reglas, sistemas expertos)
 └─ ML ─ aprende reglas a partir de datos
     └─ DL ─ ML con redes de muchas capas
         └─ LLM ─ red profunda que procesa y genera texto     GenAI = DL que crea contenido (texto, imagen, audio)
```
- **ML tradicional frente a DL**: en ML un experto diseña las *features* (en spam: "gratis", "!", mayúsculas); en DL la red las aprende. **Los dos** necesitan etiquetas si el aprendizaje es supervisado.
- **NLP antes de los LLM** [clase]: un modelo por tarea (clasificar, traducir), sin generar texto original. Un LLM cubre muchas tareas.
- **Por qué funciona predecir la siguiente palabra**: para acertar en corpus enormes, el modelo tiene que internalizar sintaxis, semántica y conocimiento del mundo. "Entender" = generar texto coherente y contextual, no conciencia.
- **Aplicaciones**: traducción, generación, resumen, sentimiento, código, chatbots, recuperación de conocimiento en dominios (medicina, derecho).

**Leer en el libro.** Raschka 1.1–1.2.

**Preguntas de repaso.** 1.1 · 1.2

---

## 2. Pretraining, modelos fundacionales y escala  [clase] [libro: Raschka, cap. 1.3, 1.5, 1.6] [libro: LangChain, cap. 10]
**Resumen.** El **pretraining** sobre texto crudo produce un **foundation (base) model**; el **fine-tuning** con datos etiquetados lo especializa. "Large" se refiere a dos escalas: parámetros y datos. De la escala surgen **capacidades emergentes**.

**Conceptos clave.** pretraining · self-supervised · foundation model · fine-tuning (instruction / classification) · escala de parámetros y de datos · emergent behavior · zero-shot · few-shot

**Explicación.**
```
texto crudo sin etiquetas ──pretraining (next-token)──▶ foundation model ──fine-tuning──▶ instruction FT (asistente/chat)
                                                        (completa texto, few-shot)   └──▶ classification FT (spam)
```
- **Self-supervised**: la etiqueta es la siguiente palabra del propio texto, así que se pueden usar corpus enormes sin anotar. ChatGPT original = GPT-3 + instruction fine-tuning.
- **Escala de parámetros (el motor)**: GPT-3 tiene 175B parámetros y 96 capas.
- **Escala de datos (el combustible)** [clase, tabla 1.1]: GPT-3 tenía 499B tokens disponibles y entrenó con **300B**. CommonCrawl aporta el 82 % de los tokens disponibles pero solo el 60 % del muestreo; las fuentes de calidad (WebText2: 4 % → 22 %; Wikipedia) se **sobremuestrean**.
- **Emergent behavior** [libro 1.6]: capacidades no entrenadas explícitamente (p. ej. traducir) que surgen de la escala y de la diversidad de los datos. Se ven en el **zero-shot** (tarea sin ejemplos: "Translate to German: breakfast =>") y el **few-shot** (unos pocos ejemplos en el prompt).
- **Límites del escalado** [LangChain 10]: en 2024–2025 la "hipótesis del escalado" (más parámetros, datos y cómputo → modelos mejores sin límite) muestra rendimientos decrecientes: las alucinaciones y los errores de razonamiento persisten en los modelos más grandes, y modelos más pequeños o eficientes (DeepSeek, Mistral) alcanzan rendimientos comparables con mucho menos cómputo.

**Leer en el libro.** Raschka 1.3, 1.5 (tabla 1.1), 1.6 (fig. 1.7–1.8) · LangChain cap. 10 *The scaling hypothesis challenged*.

**Preguntas de repaso.** 2.1 · 2.2 · 2.3 · 2.4

---

## 3. Transformer, BERT y GPT  [clase] [libro: Raschka, cap. 1.4]
**Resumen.** El transformer (2017, "Attention Is All You Need") nació para traducción: un **encoder** convierte la entrada en vectores con contexto y un **decoder** genera la salida token a token. Su pieza clave es la **self-attention**. BERT usa solo el encoder; GPT, solo el decoder.

**Conceptos clave.** encoder · decoder · self-attention · BERT · GPT · masked LM · autorregresivo · uni/bidireccional

**Explicación.**
| | BERT | GPT |
|---|---|---|
| Parte | Encoder | Decoder |
| Entrenamiento | Rellenar palabras enmascaradas ("This is an __ of…") | Predecir la siguiente palabra |
| Dirección | **Bidireccional** (ve izquierda y derecha) | **Unidireccional** (izq.→der., máscara causal §10) |
| Fuerte en | Comprender y clasificar (sentimiento, toxicidad) | Generar (texto, traducción, resumen, código) |
- **Atención** [clase]: pondera la importancia de cada palabra respecto de las demás en **toda** la secuencia (contexto global) y resuelve ambigüedades ("banco" junto a "dinero" o junto a "parque").
- **Autorregresivo**: cada token generado se agrega a la entrada para predecir el siguiente (`"This is an" → "example"`, luego `"This is an example" → "of"`…).
- **Transformer ≠ LLM** [libro 1.5, recuadro]: hay transformers de visión, y LLMs recurrentes o convolucionales.

**Leer en el libro.** Raschka 1.4 (fig. 1.5–1.6) y recuadro "Transformers vs. LLMs".

**Preguntas de repaso.** 3.1 · 3.2 · 3.3

---

## 4. Por qué atención: RNN, CNN y transformer  [clase] [libro: Raschka, cap. 3.1–3.2]
**Resumen.** Antes del transformer, la traducción usaba **RNN encoder-decoder**: el encoder comprime toda la frase en **un solo hidden state** y el decoder solo ve ese estado, así que se pierde contexto en frases largas. La atención permite que cada posición consulte **todas** las demás directamente.

**Conceptos clave.** RNN · hidden state · dependencia lejana · CNN · campo receptivo · Bahdanau attention · self-attention · paralelización

**Explicación.**
```
RNN encoder-decoder:  x1 → h1 → h2 → … → hT ──(solo hT)──▶ decoder        h1…hT-1 no llegan al decoder
```
- **No se traduce palabra por palabra** [clase]: "El gato se comió el pescado" → "The cat *itself* ate the fish". Hay que alinear la gramática y mirar palabras anteriores y posteriores.
- **Bahdanau (2014)**: atención sobre una RNN; el decoder pondera **todos** los hidden states del encoder. Relaciona **dos** secuencias (entrada ↔ salida).
- **Transformer (2017)**: elimina la recurrencia y usa solo atención. La **self**-attention relaciona posiciones de **la misma** secuencia.

| | RNN | CNN [complemento] | Transformer |
|---|---|---|---|
| Cómo procesa | Token a token, arrastrando un hidden state | Filtros sobre ventanas locales (kernel) | Todos los tokens a la vez con atención |
| Dependencias lejanas | Se diluyen (todo pasa por el estado) | Requieren apilar muchas capas (el campo receptivo crece con la profundidad) | Conexión directa entre cualquier par |
| Paralelización | No (secuencial) | Sí | Sí |
| Costo | Lineal en la longitud | Lineal | **Cuadrático** en la longitud (matriz n×n de scores) |
- **Embedding estático frente a contextual**: la self-attention convierte el vector fijo de cada token (§7) en uno que depende de la frase.

**Leer en el libro.** Raschka 3.1–3.2 (fig. 3.3–3.6).

**Preguntas de repaso.** 4.1 · 4.2 · 4.3

---

## 5. Embeddings y similitud  [clase] [libro: Raschka, cap. 2.1]
**Resumen.** Una red solo opera con números y el texto es categórico: cada token se mapea a un **vector continuo** donde la cercanía refleja similitud de significado.

**Conceptos clave.** embedding · Word2Vec · embedding contextual · dimensión · cosine similarity · producto punto · distancia coseno

**Explicación.**
- **Embedding**: mapeo de objetos discretos (palabras, documentos, imágenes) a un espacio continuo. Cada tipo de dato necesita su propio modelo.
- **Word2Vec**: aprende prediciendo el contexto de cada palabra ("palabras en contextos similares significan algo similar"). Da **un vector fijo por palabra**.
- **Contextual**: el vector depende de la oración ("banco de peces" ≠ "banco central"). Los LLM lo obtienen con la atención.
- Los LLM **entrenan su propia capa de embedding** con el resto del modelo, en lugar de usar Word2Vec, para que quede optimizada a su tarea y sus datos.
- **Dimensión**: compromiso entre expresividad y costo. GPT-2 pequeño: 768; GPT-3: 12 288.
- **Medidas de similitud** (base de la búsqueda vectorial, U3):
  | Medida | Fórmula | Rango | Nota |
  |---|---|---|---|
  | Producto punto | a·b | no acotado | depende de la magnitud |
  | Cosine similarity | a·b / (\|a\|\|b\|) | [−1, 1] | 1 = misma dirección, 0 = ortogonales, −1 = opuestos |
  | Distancia coseno | 1 − cos | [0, 2] | menor = más parecido |
  Con vectores **normalizados** (norma 1), coseno = producto punto.

**Leer en el libro.** Raschka 2.1 (fig. 2.2–2.3).

**Preguntas de repaso.** 5.1 · 5.2 · 5.3

---

## 6. Tokenización y BPE  [clase] [libro: Raschka, cap. 2.2–2.5]
**Resumen.** Tokenizar = partir el texto en **tokens** y asignar a cada uno un **ID** con un **vocabulario**. **BPE** construye un vocabulario de subpalabras de tamaño fijo con el que se puede codificar **cualquier** palabra.

**Conceptos clave.** token · token ID · vocabulario · encode/decode · special tokens · out-of-vocabulary · BPE · subpalabra

**Explicación.**
```
texto ──tokenizar──▶ tokens ──vocabulario──▶ token IDs ──embedding layer (§7)──▶ vectores
"Hello, world. This is a test." → [Hello][,][world][.][This][is][a][test][.]   9 tokens
```
- **Tokenizador simple** [libro 2.2]: divide por espacios y signos. No pasa a minúsculas (las mayúsculas informan). Descartar los espacios ahorra cómputo, pero en código la indentación importa.
- **Nº de tokens ≥ nº de palabras**: los signos son tokens y BPE parte las palabras raras en varias subpalabras.
- **Vocabulario** [libro 2.3]: tokens únicos del corpus, ordenados, con ID consecutivo. Se construye una vez: una palabra que no está en él no se puede codificar.
- **Special tokens** [libro 2.4]: `<|unk|>` (palabra desconocida), `<|endoftext|>` (separa documentos concatenados; GPT también lo usa como padding), `[BOS]`/`[EOS]` (inicio y fin), `[PAD]` (relleno de un batch).
- **BPE** [libro 2.5]: viene de un algoritmo de compresión (Gage, 1994).
  ```
  1. vocabulario inicial = caracteres sueltos
  2. contar el par adyacente más frecuente ("d"+"e" → "de")
  3. fusionarlo en un token nuevo y repetir (caracteres → subpalabras → palabras frecuentes)
  4. parar en el tamaño deseado (GPT-2: 50 257)
  ```
  - Una palabra desconocida se parte en subpalabras o caracteres conocidos ("someunknowplace" → some + unk + now + place), así que **no hace falta `<|unk|>`**.
  - Frente a un vocabulario de palabras completas: tamaño fijo y moderado, sin palabras desconocidas, a cambio de secuencias algo más largas para palabras raras.
  - El espacio va dentro del token (" do", " you"), así que decode reconstruye el texto exacto.

**Leer en el libro.** Raschka 2.2–2.5 (fig. 2.4–2.11).

**Preguntas de repaso.** 6.1 · 6.2 · 6.3 · 6.4

---

## 7. Token embeddings y embeddings posicionales  [clase] [libro: Raschka, cap. 2.7–2.8]
**Resumen.** La **embedding layer** es una matriz entrenable `vocab_size × d`: el embedding de un token es la **fila de su ID** (lookup). Como la atención no ve el orden, se **suma** un embedding de posición.

**Conceptos clave.** embedding layer · lookup · one-hot · positional embedding (absoluto / relativo) · input embedding

**Explicación.**
- Se inicializa al azar y se **aprende** con el resto del LLM. Indexar la fila *i* equivale a multiplicar un one-hot por la matriz, sin hacer la multiplicación.
- La dimensión `d` es un hiperparámetro (en clase 128; Raschka usa 256 en su GPT; GPT-2 pequeño 768).
- `input embedding = token embedding (según el ID) + positional embedding (según la posición)`.
  - **Absoluto** (GPT): un vector **aprendido** por posición, hasta `context_length`.
  - **Relativo**: codifica la distancia entre tokens; generaliza mejor a longitudes no vistas.
  - El transformer original usaba posiciones **fijas** (senos y cosenos) [complemento].

**Leer en el libro.** Raschka 2.7–2.8 (fig. 2.15–2.19).

**Preguntas de repaso.** 7.1 · 7.2

---

## 8. Self-attention simplificada  [clase] [libro: Raschka, cap. 3.3]
**Resumen.** Para cada token *i* se calcula un **context vector** z(i): el promedio de todos los embeddings de la frase, ponderado por su similitud con *i*.

**Conceptos clave.** attention score ω · attention weight α · softmax · context vector z

**Explicación.** Frase "Your journey starts with one step", query = journey = x(2):
```
1. scores    ω2j = x(2)·x(j)        → [0.95, 1.50, 1.48, 0.84, 0.71, 1.09]
2. pesos     α2j = softmax(ω2j)     → [0.14, 0.24, 0.23, 0.12, 0.11, 0.16]   (suman 1)
3. contexto  z(2) = Σj α2j·x(j)     → [0.44, 0.65, 0.57]
Matricial:   Ω = X·Xᵀ,  A = softmax(Ω) por filas,  Z = A·X
```
- **Softmax**: `e^xi / Σj e^xj`. Pesos positivos que suman 1, aun con scores negativos; acentúa las diferencias.
- Ejemplo de cálculo: Your = [0.43, 0.15, 0.89], journey = [0.55, 0.87, 0.66] → journey·Your = 0.9544. journey·journey = 1.495 > 1: el producto punto no está acotado (§5).

**Leer en el libro.** Raschka 3.3.1–3.3.2 (fig. 3.7–3.11).

**Preguntas de repaso.** 8.1 · 8.2

---

## 9. Scaled dot-product attention (Q, K, V)  [clase] [libro: Raschka, cap. 3.4]
**Resumen.** Cada embedding se proyecta con tres matrices **entrenables** `Wq`, `Wk`, `Wv` en query, key y value. Los scores son q·k, se **dividen por √d_k**, pasan por softmax y ponderan los **values**.

**Conceptos clave.** Wq · Wk · Wv · query · key · value · √d_k · weight parameters frente a attention weights

**Explicación.**
```
q(i) = x(i)·Wq    k(j) = x(j)·Wk    v(j) = x(j)·Wv
αij = softmax_j( q(i)·k(j) / √d_k )        z(i) = Σj αij·v(j)
Matricial:  Z = softmax( Q·Kᵀ / √d_k ) · V
```
- **Por qué √d_k**: con dimensiones grandes los productos punto crecen, el softmax se satura (casi un escalón) y los gradientes se acercan a cero, lo que frena el entrenamiento.
- **Analogía de base de datos** [libro]: query = lo que el token busca; key = la etiqueta con que se ofrece; value = el contenido que entrega. Separar los roles da más libertad que usar el mismo x para todo (§8).
- **Weight parameters** (Wq, Wk, Wv): se aprenden al entrenar y quedan fijos. **Attention weights** (α): se recalculan para cada entrada. Notación: ω = scores sin normalizar, α = pesos.

**Leer en el libro.** Raschka 3.4.1–3.4.2 (recuadros "The rationale behind scaled-dot product attention" y "Why query, key, and value?").

**Preguntas de repaso.** 9.1 · 9.2 · 9.3

---

## 10. Causal attention y dropout  [clase] [libro: Raschka, cap. 3.5]
**Resumen.** En GPT el token *i* solo atiende a los tokens j ≤ i (no puede ver lo que debe predecir): **máscara causal**. El **dropout** apaga pesos al azar durante el entrenamiento contra el overfitting.

**Conceptos clave.** máscara causal · −∞ · dropout · reescalado 1/(1−p) · overfitting

**Explicación.**
```
scores enmascarados (antes del softmax)        pesos (cada fila suma 1)
         Your  journey starts                           Your  journey starts
Your     s11   -inf    -inf                    Your     1.00  0       0
journey  s21   s22     -inf                    journey  α21   α22     0
starts   s31   s32     s33                     starts   α31   α32     α33
```
- **−∞ antes del softmax**: e^−∞ = 0, los pesos futuros valen 0 y las filas siguen sumando 1 en un solo paso. Poner ceros después del softmax obliga a renormalizar.
- **Por qué**: al entrenar se predicen todas las posiciones en paralelo; sin máscara, la posición *i* vería la respuesta (*i+1*). Esto hace **unidireccional** a GPT; BERT no usa máscara.
- **Dropout** [libro 3.5.2]: se aplica a la matriz de pesos α. Los que sobreviven se multiplican por **1/(1−p)** (p = 0,5 → ×2) para mantener la magnitud. **Solo al entrenar**. GPT usa p = 0,1–0,2.

**Leer en el libro.** Raschka 3.5.1–3.5.3 (fig. 3.19–3.23).

**Preguntas de repaso.** 10.1 · 10.2 · 10.3

---

## 11. Multi-head attention  [clase] [libro: Raschka, cap. 3.6]
**Resumen.** Varias atenciones causales en paralelo (**cabezas**), cada una con sus propias Wq, Wk y Wv; las salidas se **concatenan** y pasan por una proyección lineal (`out_proj`).

**Conceptos clave.** head · concatenación · out_proj · d_out = num_heads × head_dim

**Explicación.**
```
x ─┬─▶ head 1 ─▶ Z1 ─┐
   ├─▶ head 2 ─▶ Z2 ─┼─▶ concat [Z1|Z2|…|Zh] ─▶ out_proj ─▶ Z
   └─▶ head h ─▶ Zh ─┘
```
- **Por qué**: con una sola atención, cada token tiene **una** distribución de pesos y debe promediar todas las relaciones. Con varias, cada cabeza se especializa (sintaxis, correferencia, proximidad).
- **Implementación**: en vez de apilar módulos, una matriz grande se divide en cabezas (reshape). GPT-2 pequeño: **12 cabezas × 64 = 768**.

**Leer en el libro.** Raschka 3.6.1–3.6.2 (fig. 3.24–3.26).

**Preguntas de repaso.** 11.1 · 11.2

---

## 12. Embedding models: embeddings de oración  [práctica 02.embeddings] [complemento]
**Resumen.** Un **embedding model** convierte una frase completa en **un solo vector** de dimensión fija. Es lo que usa la búsqueda semántica y el RAG (U3).

**Conceptos clave.** embedding model · sentence embedding · pooling · normalización L2 · prefijos query/passage · tarea simétrica/asimétrica

**Explicación.**
```
"query: Hola, ¿cómo estás?" → tokenizer → encoder tipo BERT → 1 vector por token (contextual)
                             → mean pooling (promedio) → 1 vector (384 en e5-small) → normalización (norma 1)
```
- **Embedding layer (§7) ≠ embedding model**: la layer es la tabla de lookup de *un token* dentro del LLM (estática). El embedding model es un **encoder** completo cuya salida contextual se resume en un vector por *frase*. Raschka 2.1: para RAG se usan embeddings de oración o párrafo.
- **Pooling**: reduce los vectores por token a uno (MEAN = promedio; CLS = el del token `[CLS]`). Hay que usar el del entrenamiento del modelo (e5: promedio).
- **Prefijos de e5**: se entrenó con `query:` y `passage:`. Búsqueda (**asimétrica**): `query:` en la consulta y `passage:` en los documentos. Similitud entre frases (**simétrica**): `query:` en todas.
- **Rango de los cosenos**: en e5 se concentran entre ~0,7 y 1,0 ("¿qué hora es?" frente a "área de un círculo" = 0,82). Lo que importa es el **orden relativo**; un umbral fijo hay que calibrarlo para cada modelo.
- **Límite de longitud**: 512 tokens; los documentos largos se trocean (*chunking*, U3).
- **ONNX**: formato abierto que permite ejecutar en Java un modelo entrenado en PyTorch.

**Leer en el libro.** Raschka 2.1 (último párrafo) · LangChain cap. 4 *Embeddings*.

**Preguntas de repaso.** 12.1 · 12.2 · 12.3

---

## Anexo: prácticas (no entra en el examen teórico)
- **01.tokenizer** (jtokkit 1.1.0): `getEncodingForModel(TEXT_DAVINCI_001)` = `r50k_base`, el vocabulario de GPT-2/3 (mismos IDs que Raschka: 15496 = "Hello"); `cl100k_base` (GPT-3.5/4) da otros. "Hello, do you like tea? someunknowplace" → 11 tokens. jtokkit no permite codificar `<|endoftext|>` como special token (`encode` lanza excepción). Documentación: https://jtokkit.knuddels.de/docs/getting-started/usage
- **Tokenizador regex en Java**: `String.split` descarta los delimitadores; para conservar los signos usar lookarounds (`\\s+|(?<=[,.])|(?=[,.])`) o `Matcher.find`.
- **02.embeddings** (LangChain4j 1.23, `multilingual-e5-small` en ONNX): el modelo (~470 MB) no está en el repositorio; el enlace está en `02.embeddings/src/main/resources/modelo.txt` y va en `practicas/taller3/modelos/`. La clase `Modelos` busca la carpeta en `-Dmodelos.dir`, `MODELOS_DIR` o `modelos/` en el directorio de trabajo o en sus padres (corrige las rutas absolutas del laboratorio). Corregido: `SimilitudMain` comparaba la frase 1 con la 3 dos veces. Resultados: círculo–cuadrado 0,922; círculo–hora 0,817; cuadrado–hora 0,821. LangChain4j parte los textos de más de 510 tokens y promedia los embeddings de cada trozo.
- Referencia de clase: `sentence-transformers/all-MiniLM-L6-v2` (https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2).
