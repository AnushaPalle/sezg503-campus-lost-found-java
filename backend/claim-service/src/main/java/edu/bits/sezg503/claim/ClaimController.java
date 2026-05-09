package edu.bits.sezg503.claim;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/claims")
@CrossOrigin(origins="*")
public class ClaimController {
 private final ClaimRepository repo; private final RestTemplate rest;
 @Value("${item.service.url:http://localhost:8082}") private String itemServiceUrl;
 public ClaimController(ClaimRepository repo, RestTemplate rest){this.repo=repo; this.rest=rest;}
 public record ClaimRequest(Long itemId,String claimantEmail,String claimantName,String proofText){}
 @PostMapping
 public ResponseEntity<Claim> create(@RequestBody ClaimRequest req){
   Claim c=new Claim(); c.itemId=req.itemId(); c.claimantEmail=req.claimantEmail(); c.claimantName=req.claimantName(); c.proofText=req.proofText(); c.status="PENDING"; c.createdAt=LocalDateTime.now();
   return ResponseEntity.status(201).body(repo.save(c));
 }
 @GetMapping public List<Claim> list(@RequestParam(required=false) String status){ return status==null || status.isBlank()? repo.findAllByOrderByCreatedAtDesc() : repo.findByStatusOrderByCreatedAtDesc(status.toUpperCase()); }
 @PutMapping("/{id}/decision") public ResponseEntity<?> decide(@PathVariable Long id,@RequestBody Map<String,String> body){
   return repo.findById(id).<ResponseEntity<?>>map(c -> {
     String decision=body.getOrDefault("status","REJECTED").toUpperCase();
     c.status=decision; c.adminComment=body.getOrDefault("adminComment",""); c.decidedAt=LocalDateTime.now(); Claim saved=repo.save(c);
     if("APPROVED".equals(decision)) { try { rest.put(itemServiceUrl+"/items/"+c.itemId+"/status", Map.of("status","CLAIMED")); } catch(Exception ignored) {} }
     return ResponseEntity.ok(saved);
   }).orElseGet(() -> ResponseEntity.status(404).body(Map.of("message","Claim not found")));
 }
 @GetMapping("/dashboard") public Map<String,Long> dashboard(){ return Map.of("pendingClaims", repo.countByStatus("PENDING")); }
}
