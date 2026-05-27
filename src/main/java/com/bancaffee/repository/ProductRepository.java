package com.bancaffee.repository;
import com.bancaffee.model.Product;
import org.springframework.data.jpa.repository.*;
import java.math.BigDecimal;
import java.util.*;
public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    List<Product> findTop3ByOrderByPriceDesc();
    List<Product> findTop4BySubcategory_SubCategoryIdAndProductIdNot(String subcategoryId, String productId);
    List<Product> findTop4ByOrderByProductIdDesc();
    @Query("select p from Product p left join fetch p.subcategory s left join fetch s.category")
    List<Product> findAllWithCategory();
}
