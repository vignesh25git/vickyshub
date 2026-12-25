package com.vickyshub.personal.migration;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vickyshub.personal.migration.PersonalState;

public interface PersonalStateRepository extends JpaRepository<PersonalState, Long> {
}
