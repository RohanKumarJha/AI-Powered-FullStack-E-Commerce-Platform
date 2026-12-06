
package com.ecommerce.repository;

import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.regex.Pattern;

@Repository
@RequiredArgsConstructor
public class ProductQueryRepositoryImpl implements ProductQueryRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Page<Product> filterProducts(
            ProductFilterRequest request,
            Pageable pageable) {

        Query query = new Query();

        if (request.getKeyword() != null
                && !request.getKeyword().isBlank()) {

            String keyword = Pattern.quote(request.getKeyword().trim());

            query.addCriteria(
                    Criteria.where("name").regex(keyword, "i")
            );
        }

        if (request.getCategoryId() != null) {
            query.addCriteria(
                    Criteria.where("categoryId")
                            .is(request.getCategoryId())
            );
        }

        if (request.getBrandId() != null) {
            query.addCriteria(
                    Criteria.where("brandId")
                            .is(request.getBrandId())
            );
        }

        if (request.getMinPrice() != null
                || request.getMaxPrice() != null) {

            Criteria priceCriteria = Criteria.where("price");

            if (request.getMinPrice() != null) {
                priceCriteria.gte(request.getMinPrice());
            }

            if (request.getMaxPrice() != null) {
                priceCriteria.lte(request.getMaxPrice());
            }

            query.addCriteria(priceCriteria);
        }

        if (request.getMinimumRating() != null) {
            query.addCriteria(
                    Criteria.where("averageRating")
                            .gte(request.getMinimumRating())
            );
        }

        if (request.getActive() != null) {
            query.addCriteria(
                    Criteria.where("active")
                            .is(request.getActive())
            );
        }

        long total = mongoTemplate.count(query, Product.class);

        query.with(pageable);

        List<Product> products =
                mongoTemplate.find(query, Product.class);

        return new PageImpl<>(products, pageable, total);
    }
}
