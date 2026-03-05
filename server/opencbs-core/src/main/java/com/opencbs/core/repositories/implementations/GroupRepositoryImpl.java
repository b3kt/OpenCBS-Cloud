package com.opencbs.core.repositories.implementations;

import com.opencbs.core.domain.profiles.Group;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GroupRepositoryImpl extends ProfileBaseRepositoryImpl<Group> {
    @Autowired
    public GroupRepositoryImpl(EntityManager entityManager) {
        super(entityManager, Group.class);
    }
}
