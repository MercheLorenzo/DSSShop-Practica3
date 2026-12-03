package com.example.demo.config;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.core.io.ClassPathResource;
import java.nio.charset.StandardCharsets;
@Configuration
public class DataInitializer {
 @Bean CommandLineRunner seed(UserRepo users, ProductRepo products, PasswordEncoder encoder, JdbcTemplate jdbc) {
  return args -> {
   create(users,encoder,"admin","ADMIN",System.getenv("DSS_ADMIN_PASSWORD"));
   create(users,encoder,"user","USER",System.getenv("DSS_USER_PASSWORD"));
   if (products.count()==0 && jdbc.queryForObject("SELECT COUNT(*) FROM SHOP_ORDER",Long.class)==0) {
    // Only seed once, even if the administrator deletes the full catalog later.
    jdbc.execute("CREATE TABLE IF NOT EXISTS DSS_SEED (ID INT PRIMARY KEY)");
    if(jdbc.queryForObject("SELECT COUNT(*) FROM DSS_SEED",Long.class)==0){
     for(String line: new ClassPathResource("catalog-seed.sql").getContentAsString(StandardCharsets.UTF_8).split("\n")) if(!line.isBlank()) jdbc.execute(line);
     jdbc.update("INSERT INTO DSS_SEED VALUES (1)");
    }
   }
  };
 }
 private void create(UserRepo users, PasswordEncoder encoder,String name,String role,String password){
  if(!users.existsByUsername(name) && password!=null && !password.isBlank()) users.save(new User(name,encoder.encode(password),role));
 }
}
