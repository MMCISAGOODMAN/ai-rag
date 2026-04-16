-- Complete RAG database schema
-- This migration creates all necessary tables and extensions for the RAG application

-- Enable required extensions
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create documents table for storing uploaded documents
CREATE TABLE IF NOT EXISTS documents (
    id BIGSERIAL PRIMARY KEY,
    content TEXT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for documents table
CREATE INDEX IF NOT EXISTS idx_documents_created_at ON documents(created_at);
CREATE INDEX IF NOT EXISTS idx_documents_file_name ON documents(file_name);

-- Create knowledge table for pgvector embeddings
-- This table stores document embeddings for similarity search
CREATE TABLE IF NOT EXISTS knowledge (
    embedding_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    embedding vector(1536) NOT NULL,
    text TEXT NOT NULL,
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for knowledge table
-- HNSW index for fast similarity search
CREATE INDEX IF NOT EXISTS idx_knowledge_embedding ON knowledge
USING hnsw (embedding vector_l2_ops)
WITH (m = 16, ef_construction = 64);

-- GIN index for metadata queries
CREATE INDEX IF NOT EXISTS idx_knowledge_metadata ON knowledge USING GIN (metadata);

-- Index for timestamp-based queries
CREATE INDEX IF NOT EXISTS idx_knowledge_created_at ON knowledge(created_at);


-- Add table comments for documentation
COMMENT ON TABLE documents IS 'Stores uploaded document files and their metadata';
COMMENT ON TABLE knowledge IS 'Stores document embeddings for RAG similarity search';
COMMENT ON COLUMN knowledge.embedding IS 'Vector embedding of the document content (1536 dimensions)';
COMMENT ON COLUMN knowledge.text IS 'Original text content of the document segment';
COMMENT ON COLUMN knowledge.metadata IS 'Additional metadata about the document segment';

-- Verification query (runs at the end of migration)
DO $$
BEGIN
    RAISE NOTICE '=== RAG Database Schema Created Successfully ===';
    RAISE NOTICE '✓ pgvector extension enabled';
    RAISE NOTICE '✓ documents table created with indexes';
    RAISE NOTICE '✓ knowledge table created with HNSW index';
END
$$;