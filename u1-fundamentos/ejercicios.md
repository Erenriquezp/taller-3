# U1 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`. Intenta responder antes de leer la solución.

## 1. Ecosistema
**1.1** Ordena de más general a más específico: DL, LLM, IA, ML. ¿Dónde encaja GenAI?
> IA ⊃ ML ⊃ DL ⊃ LLM. GenAI es el uso de redes profundas para crear contenido nuevo; los LLM son GenAI de texto, pero GenAI también incluye imagen, audio y video.

**1.2** En un filtro de spam, ¿qué cambia entre ML tradicional y deep learning? ¿Qué no cambia?
> Cambia la extracción de features: en ML tradicional las diseña un experto (palabras gatillo, "!", mayúsculas) y en DL la red las aprende. No cambia que ambos necesitan **etiquetas** (spam / no spam) para el entrenamiento supervisado.

## 2. ¿Qué es un LLM?
**2.1** ¿Qué significa "large"? Da los dos ejes con un dato de cada uno.
> Parámetros (pesos ajustables): GPT-3 tiene 175B parámetros y 96 capas. Datos: GPT-3 dispuso de 499 B tokens y entrenó con 300 B.

**2.2** ¿Por qué es sorprendente que la predicción de la siguiente palabra produzca modelos tan capaces?
> Porque es una tarea muy simple y nunca apunta explícitamente a traducir, resumir o razonar. Para minimizar el error de predicción en corpus enormes, el modelo tiene que capturar sintaxis, semántica, contexto y conocimiento general, y de ahí emergen las demás capacidades.

## 3. Pretraining y fine-tuning
**3.1** ¿Por qué el pretraining no necesita datos etiquetados?
> Es *self-supervised*: la etiqueta de cada posición es la siguiente palabra del propio texto, así que las etiquetas se generan "al vuelo" a partir de texto crudo.

**3.2** Diferencia entre instruction fine-tuning y classification fine-tuning (dataset y resultado).
> Instruction FT: pares instrucción→respuesta; produce un asistente o chat. Classification FT: textos con etiqueta de clase; produce un clasificador (spam / no spam).

**3.3** Da tres razones para que una empresa entrene o ajuste su propio LLM en vez de usar una API.
> Privacidad (no enviar datos sensibles a terceros), despliegue local (menos latencia y costo de servidor) y control sobre las actualizaciones. Además, los modelos de dominio pueden superar a los generales (p. ej. BloombergGPT).

## 4. Transformer
**4.1** Describe el rol del encoder y del decoder en una traducción EN→DE.
> El encoder ve toda la frase en inglés y produce vectores con contexto. El decoder usa esos vectores más la traducción parcial ya generada para producir la siguiente palabra en alemán, una a la vez.

**4.2** ¿Qué problema resuelve el mecanismo de atención? Da un ejemplo de ambigüedad.
> Permite ponderar la importancia de cada token respecto de los demás en toda la secuencia: capta dependencias lejanas y resuelve ambigüedad. Ejemplo: "banco" junto a "dinero" o junto a "plaza"; las palabras vecinas definen el sentido.

**4.3** ¿Todo LLM es un transformer? ¿Todo transformer es un LLM?
> No en ambos casos. Hay transformers de visión (no son LLM) y LLMs recurrentes o convolucionales orientados a eficiencia (no son transformers). Raschka 1.5, recuadro.

## 5. BERT vs GPT
**5.1** Compara BERT y GPT: parte del transformer, tarea de entrenamiento, dirección y uso típico.
> BERT: encoder, masked word prediction, bidireccional, clasificación (sentimiento, toxicidad). GPT: decoder, next-word prediction, unidireccional (izq.→der.), generación.

**5.2** ¿Qué significa que GPT sea autorregresivo?
> Cada token generado se agrega a la entrada para predecir el siguiente: la salida de una iteración es la entrada de la próxima.

**5.3** Define zero-shot, few-shot y emergent behavior con un ejemplo de cada uno.
> Zero-shot: tarea sin ejemplos ("Translate to German: breakfast =>"). Few-shot: tarea con algunos ejemplos en el prompt ("gaot => goat, sheo => shoe, pohne =>"). Emergent: una capacidad no entrenada explícitamente, como la traducción en GPT, que surge de la escala y la diversidad de datos.

## 6. Datos
**6.1** CommonCrawl aporta el 82 % de los tokens disponibles de GPT-3, pero el 60 % del entrenamiento. ¿Por qué la diferencia?
> Las proporciones de entrenamiento son pesos de muestreo: fuentes de mayor calidad, como WebText2 (4 % de los tokens, 22 % del entrenamiento) y Wikipedia, se sobremuestrean, y CommonCrawl, más ruidoso, se submuestrea.

## 7. Embeddings
**7.1** ¿Por qué un LLM no puede procesar texto directamente?
> El texto es categórico y las redes requieren vectores numéricos continuos para operar (multiplicaciones matriciales, gradientes).

**7.2** ¿Qué diferencia un embedding Word2Vec de uno contextual?
> Word2Vec asigna un vector fijo por palabra, independiente de la oración. El contextual depende de las palabras vecinas, así que "banco" tiene vectores distintos según el contexto.

**7.3** ¿Por qué los LLM entrenan su propia capa de embedding en vez de usar Word2Vec? ¿Qué compromiso implica la dimensión?
> Porque así los embeddings se optimizan para la tarea y los datos concretos. A mayor dimensión hay más matices capturables, con más costo de cómputo y memoria (GPT-2 pequeño: 768; GPT-3: 12 288).

## 8. Tokenización
**8.1** ¿Por qué el número de tokens suele ser mayor o igual que el de palabras?
> Los signos de puntuación son tokens propios y, con BPE, las palabras poco frecuentes se dividen en varias subpalabras.

**8.2** ¿Para qué sirven `<|unk|>` y `<|endoftext|>`? ¿Por qué GPT no usa `<|unk|>`?
> `<|unk|>` reemplaza palabras fuera del vocabulario. `<|endoftext|>` separa textos independientes concatenados (y sirve de padding). GPT usa BPE, que descompone cualquier palabra en subpalabras o bytes conocidos, así que nunca hay palabras desconocidas.

**8.3** ¿Cuántos tokens produce el tokenizador simple con "Hello, world. This is a test."? ¿Por qué en Java no basta con `text.split("([,.]|\\s)")`?
> 9: Hello · , · world · . · This · is · a · test · . (sin contar espacios). En Java, `split` descarta lo que coincide con la regex, así que se perderían las comas y los puntos. Hay que cortar con lookarounds (`(?<=[,.])|(?=[,.])`) o recorrer las coincidencias con `Matcher.find`.

**8.4** Explica cómo construye BPE su vocabulario y por qué no necesita `<|unk|>`.
> Parte de los caracteres individuales y fusiona iterativamente los pares adyacentes más frecuentes en subpalabras, y las subpalabras frecuentes en palabras, hasta alcanzar el tamaño objetivo (50 257 en GPT-2). Una palabra desconocida siempre se puede descomponer en subpalabras o, en último caso, en caracteres que están en el vocabulario.

**8.5** Compara un vocabulario de palabras completas con BPE en tamaño, palabras nuevas y longitud de las secuencias.
> Palabras completas: vocabulario enorme y abierto; las palabras nuevas dan `<|unk|>`; secuencias cortas. BPE: vocabulario fijo y moderado, sin palabras desconocidas, a cambio de secuencias algo más largas para palabras raras (varios tokens por palabra).

## 9. Token embeddings
**9.1** La embedding layer de GPT-2 pequeño tiene `vocab_size = 50 257` y `d = 768`. ¿Qué forma tiene la matriz? ¿Cuántos parámetros aporta? ¿Cómo se obtiene el embedding del token con ID 42?
> 50 257 × 768 ≈ 38,6 M parámetros. Se toma la fila 42 (lookup), que equivale a multiplicar un one-hot de posición 42 por la matriz.

**9.2** ¿Por qué hacen falta embeddings posicionales si ya existe la embedding layer?
> Porque la embedding layer da el mismo vector a un token en cualquier posición, y la self-attention es invariante al orden: sin información posicional, "el perro mordió al hombre" y "el hombre mordió al perro" producirían los mismos context vectors (permutados). Se suma un vector de posición al token embedding.

**9.3** Absolute vs relative positional embeddings. ¿Cuál usa GPT y cómo?
> Absolute: un vector por posición exacta (0, 1, 2…). Relative: codifica la distancia entre tokens y generaliza mejor a longitudes no vistas. GPT usa absolutos **aprendidos** durante el entrenamiento; el transformer original los usaba fijos (senos y cosenos).

## 10. RNN y atención
**10.1** ¿Cuál es la limitación central de una RNN encoder-decoder en traducción?
> El encoder comprime toda la entrada en un único hidden state final. El decoder no puede acceder a los hidden states anteriores del encoder, así que, en frases largas, se pierde contexto y las dependencias lejanas.

**10.2** Diferencia entre la atención de Bahdanau y la self-attention. ¿Qué eliminó el transformer?
> Bahdanau (2014) relaciona dos secuencias: cada paso del decoder pondera todos los hidden states del encoder de la RNN. La self-attention relaciona las posiciones de una **misma** secuencia. El transformer eliminó la recurrencia, lo que permite paralelizar y conecta directamente cualquier par de tokens.

## 11. Self-attention simplificada
**11.1** Con x(1) = Your = [0.43, 0.15, 0.89] y x(2) = journey = [0.55, 0.87, 0.66], calcula el score ω21 = x(2)·x(1).
> 0.43·0.55 + 0.15·0.87 + 0.89·0.66 = 0.2365 + 0.1305 + 0.5874 = **0.9544**.

**11.2** ¿Por qué se usa softmax y no simplemente dividir cada score por la suma?
> Softmax garantiza pesos positivos aunque haya scores negativos, suma 1 y acentúa las diferencias (exponencial), con buen comportamiento en los gradientes. La división simple falla con valores negativos o con suma cercana a cero.

**11.3** ¿Por qué un producto punto de 1,495 no contradice que "similar = 1"?
> "1 = idénticos" vale para la cosine similarity (vectores normalizados). El producto punto depende también de las magnitudes y no está acotado.

## 12. Q, K, V
**12.1** Escribe la fórmula de scaled dot-product attention y explica cada término.
> Z = softmax(Q·Kᵀ / √d_k)·V. Q, K y V son las proyecciones de las entradas por Wq, Wk y Wv (entrenables). Q·Kᵀ da los scores. √d_k es la dimensión de las keys, usada para escalar. Softmax por filas da los pesos α. Multiplicar por V da los context vectors.

**12.2** ¿Qué pasa si no se divide por √d_k?
> Con dimensiones grandes, los productos punto crecen, el softmax se satura (casi un escalón) y los gradientes se acercan a cero, lo que frena o estanca el entrenamiento.

**12.3** ¿Qué diferencia hay entre weight parameters y attention weights?
> Weight parameters: los valores de Wq, Wk y Wv; se aprenden en el entrenamiento y quedan fijos en inferencia. Attention weights (α): se calculan para cada entrada concreta y dependen del contexto.

## 13. Causal attention y dropout
**13.1** ¿Por qué GPT necesita máscara causal y BERT no?
> GPT se entrena prediciendo el siguiente token: si la posición i viera la i+1, vería la respuesta. BERT predice palabras enmascaradas usando ambos lados, así que puede ser bidireccional.

**13.2** ¿Por qué se usa −∞ antes del softmax en lugar de poner ceros después?
> e^−∞ = 0, así que los pesos futuros quedan en 0 y cada fila sigue sumando 1 en un solo paso. Poner ceros después del softmax obliga a renormalizar las filas.

**13.3** Con dropout p = 0,5, ¿qué pasa con los pesos que sobreviven? ¿Se usa en inferencia?
> Se multiplican por 1/(1−p) = 2 para conservar la magnitud esperada. No: el dropout solo actúa durante el entrenamiento.

## 14. Multi-head attention
**14.1** ¿Qué aporta tener varias cabezas frente a una sola atención con la misma dimensión total?
> Cada cabeza tiene sus propias Wq, Wk y Wv y produce su propia distribución de pesos, así que puede especializarse en un tipo de relación (sintaxis, correferencia, proximidad). Una sola cabeza tiene que promediarlo todo en una única distribución.

**14.2** Con 12 cabezas y un embedding de 768 (GPT-2 pequeño), ¿qué dimensión tiene cada cabeza y qué se hace con sus salidas?
> 768 / 12 = 64 por cabeza. Las salidas se concatenan (12 × 64 = 768) y pasan por la proyección lineal `out_proj`.

## 15. Sentence embeddings (e5 + ONNX)
**15.1** ¿Qué diferencia hay entre la embedding layer de un GPT y un embedding model como e5?
> La embedding layer es una matriz `vocab × d` dentro del LLM: da un vector **por token** por lookup del ID y es estático (no depende de la frase). Un embedding model es una red completa (un encoder tipo BERT): produce vectores contextuales por token y los resume, con pooling, en **un vector por frase**. Ese vector es el que se guarda en un vector store.

**15.2** e5 da un coseno de 0,82 entre "¿Qué hora es?" y "¿Cuál es el área de un círculo?". ¿El modelo está mal? ¿Cómo se interpretan sus scores?
> No. e5 se entrenó con temperatura 0,01 en la loss contrastiva, y sus cosenos caen entre ~0,7 y 1,0. Lo que cuenta es el **orden relativo** (círculo–cuadrado 0,92 > círculo–hora 0,82), no el valor absoluto. Un umbral fijo hay que calibrarlo para cada modelo.

**15.3** ¿Por qué e5 necesita `query:` y `passage:`? ¿Qué prefijo usas para comparar dos frases entre sí?
> Porque se entrenó así: el prefijo le dice si el texto es una pregunta corta o un pasaje a recuperar (tarea asimétrica). Sin prefijos el rendimiento baja. Para similitud entre frases (tarea simétrica) se usa `query:` en ambas.

**15.4** El vector de LangChain4j tiene norma 1. ¿Qué consecuencia tiene para calcular la similitud?
> Con vectores unitarios, `cos(a,b) = a·b / (|a||b|) = a·b`. El producto punto ya es el coseno, y por eso los vector stores pueden usar producto punto, que es más barato.

## Ejercicios prácticos
- **E1** (sem. 3): implementa en Java `tokenize` + construcción de vocabulario (`Map<String,Integer>`, orden alfabético) + `encode`/`decode`, como en Raschka 2.3. Pruébalo con "The Verdict".
- **E2** (sem. 3): con vectores 3D inventados para *gato, perro, auto*, calcula la cosine similarity y verifica que gato–perro > gato–auto.
- **E3**: extiende `contextVector` (apuntes §11) a la versión con Wq, Wk y Wv aleatorias (d_in = 3, d_out = 2), escalado por √d_k y máscara causal. Verifica que la fila 1 de pesos sea [1, 0, 0, …] y que todas las filas sumen 1.
- **E4** (práctica 01.tokenizer): con jtokkit, tokeniza la misma frase en `R50K_BASE` y en `CL100K_BASE`, imprime cada token decodificado por separado y compara cuántos tokens da cada uno. Luego escribe a mano el par `encode`/`decode` del tokenizador regex de §8 (con `buildVocab`) y comprueba qué pasa con `someunknowplace` en cada enfoque.
- **E5** (práctica 02.embeddings): en `SimilitudMain`, quita los prefijos `query:` y compara los tres cosenos con y sin prefijo. Después agrega una cuarta frase parafraseada ("¿Cómo calculo la superficie de un círculo?") y verifica que quede como la más cercana a la 1.

