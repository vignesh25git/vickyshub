package com.vickyshub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.entity.PersonalState;

public interface PersonalStateRepository extends JpaRepository<PersonalState, Long> {
}
