# Bibliografía por unidad

Mapeo hecho desde el índice (outline) de cada libro. "Leído" solo si se leyó el texto completo de la sección.
Estado: ⬜ sin leer · 🟨 en curso · ✅ leído · 🔁 repasado. "p." = página del PDF, no la impresa.

| Abrev. | Libro | Rol |
|---|---|---|
| **Raschka** | *Build a LLM (From Scratch)*, Manning 2025 | Teoría U1 (+ decodificación U2). Código en Python/PyTorch |
| **Walls-AI** | *Spring AI in Action*, Manning 2026 | Eje de U2–U4; su orden coincide con el sílabo. Prácticas en LangChain4j (equivalencias en u2 §1) y Spring AI (04.spring-ai, 05.spring-prompt + 06.chat-copilotkit, 07.spring-rag, 08.pgvector-rag). ⚠️ El libro usa Spring AI 1.0.3; la clase, 2.1.0-M1: diferencias en el anexo de u2 |
| **LangChain** | Auffarth y Kuligin, *GenAI with LangChain* 2e, Packt 2025 | Complemento conceptual (código en Python) |
| **Quarkus** | Štefanko y Martiška, *Quarkus in Action*, Manning 2025 | Apoyo Java/backend; no trata IA generativa |
| **Walls-Spring** | *Spring in Action* 6e, Manning 2022 | Apoyo Spring Boot para las prácticas |

## U1 · Fundamentos
| Libro | Secciones | Tema del sílabo | Estado |
|---|---|---|---|
| Raschka | cap. 1 completo (1.1–1.7, p. 23–38) | Qué es un LLM, aplicaciones, transformer, GPT, datasets, emergencia | ✅ |
| Raschka | 2.1 Word embeddings (p. 40) | Embeddings | ✅ |
| Raschka | 2.2–2.4 Tokenización, token IDs, special tokens (p. 43–55) | Tokenización | ✅ |
| Raschka | 2.5 Byte pair encoding (p. 55) | BPE | ✅ |
| Raschka | 2.6 Sliding window (p. 57) | Preparación de datos (no está en el sílabo) | ⬜ |
| Raschka | 2.7 Token embeddings · 2.8 Positional encoding (p. 63–70) | Token embeddings, posición | ✅ |
| Raschka | cap. 3 Attention (3.1 problema de secuencias largas/RNN · 3.3 self-attention · 3.5 causal · 3.6 multi-head, p. 72–113) | Transformers (sem. 2); RA: Transformers vs RNN | ✅ |
| Raschka | cap. 4 GPT desde cero (4.1–4.7, p. 114–149) | Bloque transformer, layer norm, GELU, shortcuts | ⬜ |
| Raschka | 6.1 Categorías de fine-tuning · 7.1 Instruction fine-tuning | Fine-tuning (complemento, no está en el sílabo) | ⬜ |
| Walls-AI | cap. 1 Getting started (1.1 Hello Spring AI · 1.2 Choosing a model, p. 23–41) | Sem. 1: entorno e interacción con APIs de LLMs; práctica 04.spring-ai (u2 §1) | ✅ |
| LangChain | cap. 1 *The modern LLM landscape* (p. 27) | Panorama de LLMs | ⬜ |
| LangChain | cap. 10 *Limitations of scaling* (p. 431) | RA: escalado y capacidades emergentes (u1 §2) | 🟨 (431–432 leídas) |

## U2 · Generación de texto
| Libro | Secciones | Tema del sílabo | Estado |
|---|---|---|---|
| Walls-AI | 3.1 Prompt templates (p. 51) | Prompt templates (sem. 5; u2 §3, práctica 05.spring-prompt). ⚠️ Errata en el listado 3.2: `{game}` frente a `param("gameTitle")` | ✅ |
| Walls-AI | 3.2 Stuffing the prompt with context (p. 58) | Contexto (sem. 6) | ✅ |
| Walls-AI | 3.3 Assigning prompt roles (p. 62) | Roles (sem. 6) | ✅ |
| Walls-AI | 3.4 Influencing response generation (p. 65) | Configuración: temperature, top-k, top-p (sem. 7; u2 §5); 3.4.2 salida estructurada (u2 §6) y 3.4.3 streaming (u2 §7) | ✅ |
| Walls-AI | 3.5 Response metadata (p. 77) | Metadatos (sem. 8; u2 §8) | ✅ |
| Raschka | 5.3 Decoding strategies to control randomness (p. 173) | Por qué funcionan temperature y top-k (sem. 7; u2 §5) | ✅ |
| Raschka | 5.1 Evaluating generative text models (p. 151) | Log-probs, cross-entropy, perplexity (sem. 8; u2 §8) | 🟨 (5.1.2 leído) |
| Walls-AI | cap. 2 Evaluating generated responses (p. 42) | Evaluación de respuestas (no está en el sílabo) | ⬜ |
| LangChain | cap. 3 *Prompt engineering* (p. 110) · *Short context windows* (p. 118) · *Trimming chat history* (p. 122) | Técnicas de prompting (u2 §2), context window (u2 §4) | ✅ |
| Walls-AI | 10.3 Adversarial prompting (p. 254) | Prompt injection (complemento) | ⬜ |

## U3 · RAG
| Libro | Secciones | Tema del sílabo | Estado |
|---|---|---|---|
| Walls-AI | 4.1 Understanding RAG · 4.2 Vector store (p. 82–85) | Introducción, BD vectoriales (sem. 9) | ✅ |
| Walls-AI | 4.3 Loading documents · 4.4 Implementing RAG · 4.5 RAG with an advisor (p. 86–107) | Carga, RAG, advisors (sem. 10; u3 §3–4, práctica 07.spring-rag) | ✅ |
| Walls-AI | 4.6 Modular RAG (p. 108–114) | RAG avanzado (complemento; u3 §4) | ✅ |
| Walls-AI | 5.1–5.3 Conversational memory, conversation ID (p. 116–125) | Memoria conversacional (sem. 11) | ✅ |
| Walls-AI | 5.4 Persistent chat memory (p. 126) | Memoria persistente (sem. 12) | ⬜ |
| Walls-AI | 10.1 Controlling document access with RAG (p. 244) | Seguridad en RAG (complemento) | ⬜ |
| LangChain | cap. 4 completo (*Components of a RAG system*, *From embeddings to search*, *RAG pipeline*, *Troubleshooting*, p. 132–205) | Teoría de RAG, búsqueda vectorial, chunking, RAG avanzado, fallos (u3 §1, §3–4) | ✅ (salvo el chatbot en LangGraph, p. 186–201: código en Python) |
| LangChain | cap. 3 *Understanding memory mechanisms* (p. 122) | Memoria | 🟨 (trimming leído) |

## U4 · Tools y MCP
| Libro | Secciones | Tema del sílabo | Estado |
|---|---|---|---|
| Walls-AI | cap. 6 Tool-driven generation (6.1–6.3, p. 135–154) | Generación basada en herramientas (sem. 13); u4 §1 | ✅ |
| Walls-AI | 7.1 Introducing MCP (p. 156) | MCP introducción (sem. 14) | ⬜ |
| Walls-AI | 7.2 MCP clients (p. 158) | Clientes MCP (sem. 15) | ⬜ |
| Walls-AI | 7.3 Own MCP server · 7.4 HTTP+SSE transport · 7.5 Prompts and resources (p. 163–186) | Servidores MCP (sem. 16) | ⬜ |
| Walls-AI | 10.2 Securing tools (p. 251) | Seguridad de tools (complemento) | ⬜ |
| Walls-AI | cap. 12 Agents (p. 279) | Agentes (complemento); definición en u2 §7 | 🟨 (12.1 leído, p. 279–281) |
| LangChain | cap. 5 *What is a tool?*, *Defining tools*, *What are agents?* (p. 206–246) | Tool calling, agentes | ⬜ |

> MCP evoluciona rápido (p. ej. HTTP+SSE fue reemplazado por *Streamable HTTP* en la spec de 2025-03-26). Contrastar 7.4 con la especificación vigente.

## Apoyo
- **Walls-Spring 6e:** cap. 1 (Spring Boot), cap. 6 (configuration properties), cap. 7 (REST).
- **Quarkus:** solo si una práctica usa Quarkus (p. ej. Quarkus LangChain4j).

## Fuera del sílabo pero relevante
Raschka caps. 5–7 y apéndice E (LoRA) · Walls-AI caps. 8 (voz/imagen), 9 (observabilidad), 11 (patrones) · LangChain caps. 6–10.
