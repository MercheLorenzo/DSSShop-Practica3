package com.example.demo.repository;
import com.example.demo.model.ShopOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ShopOrderRepo extends JpaRepository<ShopOrder,Long>{Optional<ShopOrder> findByUsernameAndRequestId(String username,String requestId);}
