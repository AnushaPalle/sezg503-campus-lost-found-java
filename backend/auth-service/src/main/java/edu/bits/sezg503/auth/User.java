package edu.bits.sezg503.auth;
import jakarta.persistence.*;
@Entity
@Table(name="users")
public class User {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String name;
 @Column(unique=true,nullable=false) public String email;
 @Column(nullable=false) public String password;
 @Column(nullable=false) public String role;
 public User(){}
 public User(String name,String email,String password,String role){this.name=name;this.email=email;this.password=password;this.role=role;}
}
