package com.studenthelper.repository;

import com.studenthelper.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByCity(String city);
    List<Item> findByCategory(String category);
    List<Item> findBySellerId(Long sellerId);
    List<Item> findByStatus(Item.ItemStatus status);
}
