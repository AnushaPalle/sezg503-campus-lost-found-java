package edu.bits.sezg503.auth;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.util.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins="*")
public class AuthController {
 private final UserRepository repo;
 public AuthController(UserRepository repo){this.repo=repo;}
 public record SignupRequest(@NotBlank String name,@Email String email,@NotBlank String password,@NotBlank String role){}
 public record LoginRequest(@Email String email,@NotBlank String password){}
 public record AuthResponse(Long id,String name,String email,String role,String token){}
 @PostMapping("/signup")
 public ResponseEntity<?> signup(@RequestBody SignupRequest req){
   if(repo.findByEmail(req.email()).isPresent()) return ResponseEntity.status(409).body(Map.of("message","Email already registered"));
   String role=req.role().toUpperCase();
   if(!List.of("STUDENT","STAFF","ADMIN").contains(role)) role="STUDENT";
   User u=repo.save(new User(req.name(),req.email().toLowerCase(),req.password(),role));
   return ResponseEntity.status(201).body(toResponse(u));
 }
 @PostMapping("/login")
 public ResponseEntity<?> login(@RequestBody LoginRequest req){
   return repo.findByEmail(req.email().toLowerCase()).filter(u -> u.password.equals(req.password()))
    .<ResponseEntity<?>>map(u -> ResponseEntity.ok(toResponse(u)))
    .orElseGet(() -> ResponseEntity.status(401).body(Map.of("message","Invalid credentials")));
 }
 @GetMapping("/me")
 public ResponseEntity<?> me(@RequestHeader(value="X-User-Email", required=false) String email){
   if(email==null) return ResponseEntity.status(401).body(Map.of("message","Missing X-User-Email header"));
   return repo.findByEmail(email.toLowerCase()).<ResponseEntity<?>>map(u -> ResponseEntity.ok(toResponse(u)))
    .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message","User not found")));
 }
 private AuthResponse toResponse(User u){ return new AuthResponse(u.id,u.name,u.email,u.role,"TOKEN-"+u.role+"-"+u.id); }
}
