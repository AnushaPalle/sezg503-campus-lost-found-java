package edu.bits.sezg503.claim;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class Claim {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public Long itemId;
 public String claimantEmail;
 public String claimantName;
 @Column(length=1000) public String proofText;
 public String status;
 public String adminComment;
 public LocalDateTime createdAt;
 public LocalDateTime decidedAt;
 public Claim(){ }
}
