package com.opencbs.core.repositories.implementations;

import com.opencbs.core.domain.BaseEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;


public abstract class BaseRepository<Tentity extends BaseEntity> {

    private EntityManager entityManager;
    protected Class<Tentity> clazz;

    public BaseRepository(EntityManager entityManager, Class<Tentity> clazz) {
        this.entityManager = entityManager;
        this.clazz = clazz;
    }

    protected CriteriaBuilder getCriteriaBuilder() {
        return entityManager.getCriteriaBuilder();
    }

    protected CriteriaQuery<Tentity> createCriteriaQuery() {
        return getCriteriaBuilder().createQuery(clazz);
    }

    protected CriteriaQuery<Tentity> createCriteriaQuery(Class<Tentity> entityClass) {
        return getCriteriaBuilder().createQuery(entityClass);
    }

    protected Root<Tentity> createRoot(CriteriaQuery<Tentity> criteriaQuery) {
        return criteriaQuery.from(clazz);
    }

    protected Root<Tentity> createRoot(CriteriaQuery<Tentity> criteriaQuery, Class<Tentity> entityClass) {
        return criteriaQuery.from(entityClass);
    }

    protected EntityManager getEntityManager() {
        return this.entityManager;
    }

    private Session getSession() {
        return entityManager.unwrap(Session.class);
    }
}
