# U1 · Ejercicios y preguntas de repaso

Numeración = sección de `apuntes.md`. Responde antes de leer la solución.

## 1. De la IA al LLM
**1.1** Ordena de más general a más específico: DL, LLM, IA, ML. ¿Dónde encaja GenAI?
> IA ⊃ ML ⊃ DL ⊃ LLM. GenAI es DL que crea contenido nuevo; los LLM son GenAI de texto, pero GenAI también incluye imagen y audio.

**1.2** En un filtro de spam, ¿qué cambia entre ML tradicional y deep learning? ¿Qué no cambia?
> Cambian las features: en ML las diseña un experto, en DL las aprende la red. No cambia que ambos necesitan etiquetas (spam / no spam) si el aprendizaje es supervisado.

## 2. Pretraining, modelos fundacionales y escala
**2.1** ¿Por qué el pretraining no necesita datos etiquetados? ¿Qué produce?
> Es self-supervised: la etiqueta de cada posición es la siguiente palabra del propio texto. Produce un foundation model, que completa texto y resuelve tareas few-shot; el fine-tuning lo especializa (instruction FT → asistente; classification FT → clasificador).

**2.2** ¿Qué significa "large"? Da un dato de cada escala.
> Parámetros: GPT-3 tiene 175B y 96 capas. Datos: 499B tokens disponibles, 300B usados en el entrenamiento.

**2.3** CommonCrawl es el 82 % de los tokens disponibles de GPT-3 pero el 60 % del entrenamiento. ¿Por qué?
> Las proporciones de entrenamiento son pesos de muestreo: las fuentes de mayor calidad (WebText2, Wikipedia) se sobremuestrean y CommonCrawl, más ruidoso, se submuestrea.

**2.4** ¿Qué es una capacidad emergente? ¿Qué relación tiene con la escala y qué límites se observan hoy?
> Una capacidad que el modelo no fue entrenado a hacer explícitamente (traducir, resolver tareas zero-shot o few-shot) y que surge de la escala de parámetros y de la diversidad de datos. Hoy, escalar muestra rendimientos decrecientes: las alucinaciones y los errores de razonamiento persisten en los modelos más grandes, y modelos más eficientes logran resultados comparables con menos cómputo (LangChain cap. 10).

## 3. Transformer, BERT y GPT
**3.1** Describe el rol del encoder y del decoder en una traducción EN→DE.
> El encoder ve toda la frase en inglés y produce vectores con contexto. El decoder usa esos vectores y la traducción parcial para generar la siguiente palabra en alemán, una a la vez.

**3.2** Compara BERT y GPT: parte del transformer, tarea de entrenamiento, dirección y uso típico.
> BERT: encoder, masked word prediction, bidireccional, comprender y clasificar. GPT: decoder, next-word prediction, unidireccional (máscara causal), generar. GPT es autorregresivo: cada token generado vuelve a la entrada.

**3.3** ¿Todo LLM es un transformer? ¿Todo transformer es un LLM?
> No en ambos casos: hay transformers de visión y LLMs recurrentes o convolucionales.

## 4. Por qué atención
**4.1** ¿Cuál es la limitación central de una RNN encoder-decoder en traducción?
> El encoder comprime toda la entrada en un único hidden state final; el decoder no accede a los estados intermedios, así que en frases largas se pierden el contexto y las dependencias lejanas.

**4.2** Diferencia entre la atención de Bahdanau y la self-attention. ¿Qué eliminó el transformer?
> Bahdanau relaciona dos secuencias (el decoder pondera los hidden states del encoder de una RNN). La self-attention relaciona posiciones de una misma secuencia. El transformer eliminó la recurrencia: permite paralelizar y conecta directamente cualquier par de tokens.

**4.3** Compara RNN, CNN y transformer en dependencias lejanas, paralelización y costo.
> RNN: secuencial, las dependencias lejanas se diluyen en el estado, costo lineal. CNN: paralela, pero solo ve ventanas locales y necesita muchas capas para relacionar tokens lejanos. Transformer: paralelo y con conexión directa entre cualquier par, a cambio de un costo cuadrático en la longitud de la secuencia.

## 5. Embeddings y similitud
**5.1** ¿Por qué un LLM no procesa texto directamente? ¿Qué diferencia un embedding Word2Vec de uno contextual?
> El texto es categórico y la red opera con vectores continuos. Word2Vec da un vector fijo por palabra; el contextual depende de la oración ("banco" cambia según el contexto).

**5.2** ¿Por qué los LLM entrenan su propia capa de embedding? ¿Qué compromiso implica la dimensión?
> Para que los embeddings queden optimizados para su tarea y sus datos. Más dimensión captura más matices con más costo (GPT-2 pequeño: 768; GPT-3: 12 288).

**5.3** Compara producto punto, cosine similarity y distancia coseno. ¿Cuándo coinciden los dos primeros?
> Producto punto: no acotado, depende de la magnitud. Coseno: [−1, 1], solo mide la dirección. Distancia coseno: 1 − cos, [0, 2], menor es más parecido. Con vectores normalizados (norma 1), el producto punto es igual al coseno.

## 6. Tokenización y BPE
**6.1** ¿Por qué el número de tokens suele ser mayor o igual que el de palabras? ¿Cuántos tokens da el tokenizador simple con "Hello, world. This is a test."?
> Los signos son tokens propios y BPE parte las palabras raras en subpalabras. 9 tokens: Hello · , · world · . · This · is · a · test · .

**6.2** ¿Para qué sirven `<|unk|>` y `<|endoftext|>`? ¿Por qué GPT no usa `<|unk|>`?
> `<|unk|>` reemplaza palabras fuera del vocabulario; `<|endoftext|>` separa documentos concatenados (y sirve de padding). GPT usa BPE, que descompone cualquier palabra en subpalabras o caracteres conocidos.

**6.3** Explica cómo construye BPE su vocabulario.
> Parte de los caracteres individuales y fusiona iterativamente el par adyacente más frecuente en un token nuevo (caracteres → subpalabras → palabras frecuentes) hasta el tamaño objetivo (GPT-2: 50 257).

**6.4** Compara un vocabulario de palabras completas con BPE en tamaño, palabras nuevas y longitud de las secuencias.
> Palabras completas: vocabulario enorme y abierto, las palabras nuevas dan `<|unk|>`, secuencias cortas. BPE: vocabulario fijo y moderado, sin palabras desconocidas, secuencias algo más largas para palabras raras.

## 7. Token embeddings y posición
**7.1** GPT-2 pequeño: `vocab_size = 50 257`, `d = 768`. ¿Qué forma tiene la embedding layer, cuántos parámetros aporta y cómo se obtiene el embedding del token 42?
> 50 257 × 768 ≈ 38,6 M parámetros. Se toma la fila 42 (lookup), equivalente a multiplicar un one-hot por la matriz.

**7.2** ¿Por qué hacen falta embeddings posicionales? ¿Absolutos o relativos? ¿Cuál usa GPT?
> La embedding layer da el mismo vector a un token en cualquier posición y la self-attention no ve el orden: "el perro mordió al hombre" y "el hombre mordió al perro" darían los mismos vectores. Se suma un vector de posición. Absolutos: uno por posición exacta; relativos: codifican la distancia y generalizan mejor a longitudes no vistas. GPT usa absolutos aprendidos (el transformer original, fijos con senos y cosenos).

## 8. Self-attention simplificada
**8.1** Con Your = [0.43, 0.15, 0.89] y journey = [0.55, 0.87, 0.66], calcula ω21 = journey·Your.
> 0.43·0.55 + 0.15·0.87 + 0.89·0.66 = 0.2365 + 0.1305 + 0.5874 = **0.9544**.

**8.2** ¿Por qué softmax y no dividir cada score por la suma? ¿Qué es el context vector?
> Softmax da pesos positivos aunque haya scores negativos, suma 1 y acentúa las diferencias; dividir por la suma falla con negativos o suma cercana a cero. El context vector z(i) es la suma de todos los embeddings ponderada por esos pesos: un embedding de i enriquecido con el contexto.

## 9. Q, K, V
**9.1** Escribe la fórmula de scaled dot-product attention y explica cada término.
> Z = softmax(Q·Kᵀ/√d_k)·V. Q, K y V son las entradas proyectadas por Wq, Wk y Wv (entrenables); Q·Kᵀ da los scores; √d_k escala; softmax por filas da los pesos α; multiplicar por V da los context vectors.

**9.2** ¿Qué pasa si no se divide por √d_k?
> Con dimensiones grandes los productos punto crecen, el softmax se satura y los gradientes se acercan a cero: el entrenamiento se frena.

**9.3** ¿Qué diferencia hay entre weight parameters y attention weights?
> Weight parameters (Wq, Wk, Wv) se aprenden al entrenar y quedan fijos en inferencia. Attention weights (α) se calculan para cada entrada concreta.

## 10. Causal attention y dropout
**10.1** ¿Por qué GPT necesita máscara causal y BERT no?
> GPT se entrena prediciendo el siguiente token: si la posición i viera la i+1, vería la respuesta. BERT predice palabras enmascaradas con ambos lados.

**10.2** ¿Por qué −∞ antes del softmax y no ceros después?
> e^−∞ = 0: los pesos futuros quedan en 0 y cada fila sigue sumando 1 en un paso. Con ceros después del softmax hay que renormalizar.

**10.3** Con dropout p = 0,5, ¿qué pasa con los pesos que sobreviven? ¿Se usa en inferencia?
> Se multiplican por 1/(1−p) = 2 para conservar la magnitud esperada. No: solo al entrenar.

## 11. Multi-head attention
**11.1** ¿Qué aporta tener varias cabezas frente a una sola atención con la misma dimensión total?
> Cada cabeza tiene sus propias Wq, Wk y Wv y su propia distribución de pesos, así que se especializa en un tipo de relación. Una sola cabeza tiene que promediarlo todo en una distribución.

**11.2** Con 12 cabezas y embeddings de 768, ¿qué dimensión tiene cada cabeza y qué se hace con sus salidas?
> 768/12 = 64. Se concatenan (12 × 64 = 768) y pasan por `out_proj`.

## 12. Embedding models
**12.1** ¿Qué diferencia hay entre la embedding layer de un GPT y un embedding model como e5?
> La layer es una matriz dentro del LLM que da un vector estático por token. El embedding model es un encoder completo que produce vectores contextuales por token y los resume con pooling en un vector por frase; ese vector se guarda en el vector store.

**12.2** e5 da 0,82 entre "¿qué hora es?" y "¿cuál es el área de un círculo?". ¿El modelo está mal?
> No. Sus cosenos se concentran entre ~0,7 y 1,0; importa el orden relativo (círculo–cuadrado 0,92 > círculo–hora 0,82). Un umbral fijo hay que calibrarlo para cada modelo.

**12.3** ¿Por qué e5 necesita `query:` y `passage:`? ¿Qué prefijo usas para comparar dos frases entre sí?
> Se entrenó así: el prefijo distingue la pregunta corta del pasaje a recuperar (tarea asimétrica). Para similitud entre frases (simétrica), `query:` en ambas.

## Ejercicios prácticos
- **E1**: en Java, implementa `tokenize` + vocabulario (`Map<String,Integer>`, orden alfabético) + `encode`/`decode`, como Raschka 2.3.
- **E2**: calcula a mano o en Java la cosine similarity de vectores 3D para *gato, perro, auto* y verifica que gato–perro > gato–auto.
- **E3**: implementa el context vector de §8 y extiéndelo con Wq, Wk y Wv aleatorias, escalado por √d_k y máscara causal; verifica que la fila 1 de pesos sea [1, 0, 0…] y que todas sumen 1.
- **E4** (01.tokenizer): tokeniza la misma frase con `R50K_BASE` y `CL100K_BASE` y compara el número de tokens.
- **E5** (02.embeddings): quita los prefijos `query:` en `SimilitudMain` y compara los cosenos.
