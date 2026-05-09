package edu.bits.sezg503.claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ClaimRepository extends JpaRepository<Claim,Long>{ List<Claim> findByStatusOrderByCreatedAtDesc(String status); List<Claim> findAllByOrderByCreatedAtDesc(); long countByStatus(String status); }
