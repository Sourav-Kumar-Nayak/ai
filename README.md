# 🚀 AI-Powered Document Intelligence System (RAG)

An AI-based system that allows users to upload documents (PDFs) and interact with them using Retrieval-Augmented Generation (RAG).

---

## 🔥 Features

- 📄 Upload PDF documents
- ✂️ Automatic text extraction & chunking
- 🤖 Embedding generation using Ollama
- 🧠 Vector storage using PostgreSQL + pgvector
- 🔍 Semantic search & retrieval
- 🌐 Simple UI using Thymeleaf
- ⚡ REST APIs for ingestion

---

## 🏗️ Tech Stack

- Java 17 + Spring Boot
- Spring AI
- Ollama (Local LLM)
- PostgreSQL + pgvector
- Thymeleaf (UI)
- Docker

---


---

## ⚙️ Setup (Local)

### 1. Install Requirements
- Java 17
- Maven
- Docker
- Ollama

---

### 2. Pull Models

```bash
ollama pull llama3.2:1b
ollama pull snowflake-arctic-embed:m
