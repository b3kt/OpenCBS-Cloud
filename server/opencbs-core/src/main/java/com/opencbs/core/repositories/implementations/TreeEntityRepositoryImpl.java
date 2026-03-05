package com.opencbs.core.repositories.implementations;

import com.opencbs.core.domain.trees.TreeEntity;
import com.opencbs.core.repositories.customs.TreeEntityRepositoryCustom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.List;

@SuppressWarnings("unused")
public abstract class TreeEntityRepositoryImpl<Tte extends TreeEntity> extends BaseRepository implements TreeEntityRepositoryCustom {

    protected TreeEntityRepositoryImpl(EntityManager entityManager, Class<Tte> tClass) {
        super(entityManager, tClass);
    }

    @Override
    public Page<Tte> findBy(String query, Pageable pageable) {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<Tte> criteriaQuery = createCriteriaQuery();
        Root<Tte> root = createRoot(criteriaQuery);

        Predicate queryPredicate = getValueRestriction(cb, root, query);
        Predicate leavesPredicate = getLeavesPredicate(cb, criteriaQuery, root);
        
        criteriaQuery.where(cb.and(queryPredicate, leavesPredicate));
        criteriaQuery.orderBy(cb.asc(root.get("name")));

        List<Tte> results = getEntityManager()
            .createQuery(criteriaQuery)
            .setFirstResult(pageable.getPageNumber() * pageable.getPageSize())
            .setMaxResults(pageable.getPageSize())
            .getResultList();

        long total = getTotal(queryPredicate, leavesPredicate);
        return new PageImpl<>(results, pageable, total);
    }

    @Override
    public Page<Tte> findLeaves(Pageable pageable) {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<Tte> criteriaQuery = createCriteriaQuery();
        Root<Tte> root = createRoot(criteriaQuery);

        criteriaQuery.orderBy(cb.asc(root.get("name")));

        List<Tte> results = getEntityManager()
            .createQuery(criteriaQuery)
            .setFirstResult(pageable.getPageNumber() * pageable.getPageSize())
            .setMaxResults(pageable.getPageSize())
            .getResultList();

        long total = getTotal(null, null);
        return new PageImpl<>(results, pageable, total);
    }

    private Predicate getValueRestriction(CriteriaBuilder cb, Root<Tte> root, String query) {
        return cb.like(
            cb.lower(root.get("name")), 
            "%" + query.toLowerCase() + "%"
        );
    }

    private long getTotal(Predicate queryPredicate, Predicate leavesPredicate) {
        CriteriaBuilder cb = getCriteriaBuilder();
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Tte> root = countQuery.from(clazz);

        countQuery.select(cb.count(root));

        if (queryPredicate != null && leavesPredicate != null) {
            countQuery.where(cb.and(queryPredicate, leavesPredicate));
        } else if (queryPredicate != null) {
            countQuery.where(queryPredicate);
        } else if (leavesPredicate != null) {
            countQuery.where(leavesPredicate);
        }

        return getEntityManager().createQuery(countQuery).getSingleResult();
    }

    private Predicate getLeavesPredicate(CriteriaBuilder cb, CriteriaQuery<Tte> criteriaQuery, Root<Tte> root) {
        Subquery<Long> subquery = criteriaQuery.subquery(Long.class);
        Root<Tte> subRoot = subquery.from(clazz);
        
        subquery.select(subRoot.get("parent").get("id"))
                .where(cb.isNotNull(subRoot.get("parent").get("id")));

        return cb.not(root.get("id").in(subquery));
    }
}
