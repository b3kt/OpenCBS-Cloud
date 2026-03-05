package com.opencbs.core.repositories.implementations;

import com.opencbs.core.domain.trees.PaymentMethod;
import com.opencbs.core.repositories.customs.PaymentMethodRepositoryCustom;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.List;

@SuppressWarnings("unused")
public class PaymentMethodRepositoryImpl extends TreeEntityRepositoryImpl<PaymentMethod> implements PaymentMethodRepositoryCustom {

    @Autowired
    protected PaymentMethodRepositoryImpl(EntityManager entityManager) {
        super(entityManager, PaymentMethod.class);
    }

    @Override
    public Page<PaymentMethod> search(String query, Pageable pageable) {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<PaymentMethod> criteriaQuery = createCriteriaQuery();
        Root<PaymentMethod> payment = createRoot(criteriaQuery);

        // Add ilike condition for name search
        Predicate namePredicate = cb.like(
            cb.lower(payment.get("name")), 
            "%" + query.toLowerCase() + "%"
        );
        criteriaQuery.where(namePredicate);

        // Execute query with pagination
        List<PaymentMethod> paymentMethods = getEntityManager()
            .createQuery(criteriaQuery)
            .setFirstResult(pageable.getPageNumber() * pageable.getPageSize())
            .setMaxResults(pageable.getPageSize())
            .getResultList();

        // Count total records
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<PaymentMethod> countRoot = countQuery.from(PaymentMethod.class);
        Predicate countPredicate = cb.like(
            cb.lower(countRoot.get("name")), 
            "%" + query.toLowerCase() + "%"
        );
        countQuery.select(cb.count(countRoot)).where(countPredicate);

        Long totalCount = getEntityManager().createQuery(countQuery).getSingleResult();

        return new PageImpl<>(paymentMethods, pageable, totalCount);
    }
}
