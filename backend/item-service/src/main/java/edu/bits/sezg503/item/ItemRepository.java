package edu.bits.sezg503.item;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface ItemRepository extends JpaRepository<LostFoundItem,Long>{
 @Query("select i from LostFoundItem i where " +
        "(:type is null or lower(i.type)=lower(:type)) and " +
        "(:status is null or lower(i.status)=lower(:status)) and " +
        "(:category is null or lower(i.category)=lower(:category)) and " +
        "(:q is null or lower(i.title) like lower(concat('%',:q,'%')) or lower(i.description) like lower(concat('%',:q,'%')) or lower(i.location) like lower(concat('%',:q,'%'))) " +
        "order by i.reportedAt desc")
 List<LostFoundItem> search(@Param("type") String type,@Param("status") String status,@Param("category") String category,@Param("q") String q);
 long countByTypeAndStatus(String type,String status);
 long countByStatus(String status);
}
