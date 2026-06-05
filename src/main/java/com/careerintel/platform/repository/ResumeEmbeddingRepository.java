package com.careerintel.platform.repository;

import com.careerintel.platform.model.ResumeEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface ResumeEmbeddingRepository extends JpaRepository<ResumeEmbedding, Long> {

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO resume_embeddings (resume_id, chunk_text, embedding) VALUES (:resumeId, :chunkText, CAST(:embeddingString AS vector))", nativeQuery = true)
    void saveWithVector(@Param("resumeId") Long resumeId,
                        @Param("chunkText") String chunkText,
                        @Param("embeddingString") String embeddingString);

    @Query(value = "SELECT chunk_text FROM resume_embeddings WHERE resume_id = :resumeId ORDER BY embedding <-> CAST(:queryEmbedding AS vector) LIMIT :limit", nativeQuery = true)
    List<String> findSimilarChunks(@Param("resumeId") Long resumeId,
                                   @Param("queryEmbedding") String queryEmbedding,
                                   @Param("limit") int limit);
}