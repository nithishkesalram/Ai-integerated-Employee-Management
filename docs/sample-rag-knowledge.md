# Enterprise AI Project Knowledge

This system combines employee management, product catalog, order management, payment simulation, RAG, and MCP-style tools.

RAG is used when the assistant needs answers from uploaded company documents. The backend stores document chunks and retrieves the most relevant chunks before asking the AI model to answer.

MCP-style tools expose useful application actions to AI clients. This project exposes employee search, product catalog, order metrics, and RAG question answering as callable tools.

Kafka events are published when orders are created, paid, failed, cancelled, or fulfilled. Redis caches the active product catalog so repeated catalog reads are faster in the Docker profile.
