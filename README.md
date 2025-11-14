# RAGPipeline – Retrieval-Augmented Generation Pipeline (Java + Ollama) 

This repository contains a complete Retrieval-Augmented Generation (RAG) pipeline built in Java.
It extracts text from PDF documents, processes it into semantic chunks, builds a TF-IDF retrieval engine, and finally queries a local Ollama LLM with the most relevant context.

The project demonstrates how to build a full RAG system without vector databases, using your own PDF data and offline LLM inference.


## Features

-> PDF Text Extraction – Extract text using a custom PDFTextExtractor.

-> Keyword Extraction – Identify keywords with real lemmatization.

-> Smart Chunking – Split text into meaning-aware chunk objects with metadata.

-> Chunk Storage – Store chunks and their relations in JPDB.

-> TF-IDF Ranking – Retrieve the most relevant chunk for a user query.

-> Context Expansion – Pull related chunks for stronger context windows.

-> LLM Querying (Ollama) – Send the final contextual prompt to an LLM (Gemma3).

#### Full End-to-End RAG Flow in clean Java code.
