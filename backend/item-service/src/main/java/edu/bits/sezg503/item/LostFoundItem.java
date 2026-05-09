package edu.bits.sezg503.item;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class LostFoundItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String title;
 public String category;
 @Column(length=1000) public String description;
 public String location;
 public String type;
 public String status;
 public String reportedByEmail;
 public String reportedByName;
 public LocalDateTime reportedAt;
 public LostFoundItem(){ }
}
