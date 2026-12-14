package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // Inherited from JpaRepository: save, findById, findAll, existsById, deleteById, count ...

    // ─── Derived queries (Spring builds the SQL from the method name) ───
    Optional<Developer> findByEmail(String email);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    // Duplicate checks used when CREATING a developer
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    // Duplicate checks used when UPDATING: "does SOMEONE ELSE already have this email/phone?"
    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    // ─── Custom JPQL (uses ENTITY and FIELD names, not table names) ───
    // JOIN d.skills s  -> walks the Developer -> Skill relationship
    // s.name           -> the "name" field inside the Skill entity
    // DISTINCT         -> a developer with 2 matching skills must not appear twice
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skill)")
    List<Developer> getDeveloperBySkill(@Param("skill") String skill);
}
