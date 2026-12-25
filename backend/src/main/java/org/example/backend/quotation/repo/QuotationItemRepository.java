
package org.example.backend.quotation.repo;

import org.example.backend.quotation.entity.QuotationItem;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationItemRepository extends JpaRepository<QuotationItem, Long> {

    // ==========================================
    // FIND ITEMS BY QUOTATION
    // ==========================================

    List<QuotationItem> findByQuotationId(Long quotationId);


    // ==========================================
    // FIND ITEMS ORDERED BY ID
    // ==========================================

    List<QuotationItem> findByQuotationIdOrderByIdAsc(Long quotationId);


    // ==========================================
    // FIND ITEM BY ID AND QUOTATION
    // ==========================================

    Optional<QuotationItem> findByIdAndQuotationId(
            Long id,
            Long quotationId
    );


    // ==========================================
    // COUNT ITEMS IN QUOTATION
    // ==========================================

    long countByQuotationId(Long quotationId);


    // ==========================================
    // CHECK PRODUCT EXISTS IN QUOTATION
    // ==========================================

    boolean existsByQuotationIdAndProductId(
            Long quotationId,
            Long productId
    );


    // ==========================================
    // FIND ITEM BY ID, QUOTATION AND PRODUCT
    // ==========================================

    Optional<QuotationItem> findByIdAndQuotationIdAndProductId(
            Long id,
            Long quotationId,
            Long productId
    );

}
