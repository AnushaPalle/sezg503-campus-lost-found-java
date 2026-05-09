package edu.bits.sezg503.item;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/items")
@CrossOrigin(origins="*")
public class ItemController {
 private final ItemRepository repo;
 public ItemController(ItemRepository repo){this.repo=repo;}
 public record ItemRequest(String title,String category,String description,String location,String type,String status,String reportedByEmail,String reportedByName){}
 @PostMapping
 public ResponseEntity<LostFoundItem> create(@RequestBody ItemRequest req){
   LostFoundItem i=new LostFoundItem();
   i.title=req.title(); i.category=req.category(); i.description=req.description(); i.location=req.location();
   i.type=req.type()==null?"FOUND":req.type().toUpperCase();
   i.status=req.status()==null?"OPEN":req.status().toUpperCase();
   i.reportedByEmail=req.reportedByEmail(); i.reportedByName=req.reportedByName(); i.reportedAt=LocalDateTime.now();
   return ResponseEntity.status(201).body(repo.save(i));
 }
 @GetMapping
 public List<LostFoundItem> list(@RequestParam(required=false) String type,@RequestParam(required=false) String status,@RequestParam(required=false) String category,@RequestParam(required=false) String q){
   return repo.search(emptyToNull(type),emptyToNull(status),emptyToNull(category),emptyToNull(q));
 }
 @GetMapping("/{id}") public ResponseEntity<?> get(@PathVariable Long id){ return repo.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(404).body(Map.of("message","Item not found"))); }
 @PutMapping("/{id}/status") public ResponseEntity<?> updateStatus(@PathVariable Long id,@RequestBody Map<String,String> body){
   return repo.findById(id).<ResponseEntity<?>>map(i -> { i.status=body.getOrDefault("status",i.status).toUpperCase(); return ResponseEntity.ok(repo.save(i)); })
   .orElseGet(() -> ResponseEntity.status(404).body(Map.of("message","Item not found")));
 }
 @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id){ if(!repo.existsById(id)) return ResponseEntity.status(404).body(Map.of("message","Item not found")); repo.deleteById(id); return ResponseEntity.noContent().build(); }
 @GetMapping("/dashboard") public Map<String,Long> dashboard(){ return Map.of("totalItems", repo.count(), "openFoundItems", repo.countByTypeAndStatus("FOUND","OPEN"), "claimedItems", repo.countByStatus("CLAIMED")); }
 private String emptyToNull(String v){ return v==null || v.isBlank()? null : v; }
}
