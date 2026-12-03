package com.example.demo.controller;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.math.*;
import java.util.*;
@RestController @RequestMapping("/api")
public class MobileRestController {
 private final ProductRepo products; private final ShopOrderRepo orders;
 public MobileRestController(ProductRepo products,ShopOrderRepo orders){this.products=products;this.orders=orders;}
 public record Store(long id,String name,double latitude,double longitude,String address){}
 public record Line(Long productId,Integer quantity){}
 public record OrderRequest(String requestId,List<Line> items){}
 public record Receipt(Long id,BigDecimal total,String status){}
 @GetMapping("/stores") public List<Store> stores(){return List.of(new Store(1,"Almacén Centro (demo)",37.1773,-3.5986,"Calle Calderería Nueva, Granada (referencia de prueba)"),new Store(2,"Almacén Norte (demo)",37.1950,-3.6100,"Avenida de Juan Pablo II, Granada (referencia de prueba)"));}
 @GetMapping("/admin/me") public Map<String,String> admin(Principal p){return Map.of("username",p.getName(),"role","ADMIN");}
 @org.springframework.transaction.annotation.Transactional
 @PostMapping("/orders") public synchronized ResponseEntity<Receipt> order(@RequestBody OrderRequest r,Principal p){
  if(r==null||r.requestId()==null||!r.requestId().matches("[0-9a-fA-F-]{36}")||r.items()==null||r.items().isEmpty()||r.items().size()>100) throw bad("Pedido inválido");
  var old=orders.findByUsernameAndRequestId(p.getName(),r.requestId());
  if(old.isPresent()) return ResponseEntity.ok(receipt(old.get()));
  BigDecimal total=BigDecimal.ZERO; StringBuilder details=new StringBuilder(); Set<Long> seen=new HashSet<>();
  for(Line l:r.items()){
   if(l==null||l.productId()==null||l.quantity()==null||l.quantity()<1||l.quantity()>99||!seen.add(l.productId())) throw bad("Línea inválida");
   Product product=products.findLockedById(l.productId()).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Producto no disponible"));
   if(product.getStock()<l.quantity()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Stock insuficiente");
   product.setStock(product.getStock()-l.quantity());
   BigDecimal price=BigDecimal.valueOf(product.getPrice()).setScale(2,RoundingMode.HALF_UP);
   total=total.add(price.multiply(BigDecimal.valueOf(l.quantity())));
   details.append(product.getId()).append(" | ").append(product.getName()).append(" | ").append(l.quantity()).append(" x ").append(price).append("\n");
  }
  if(details.length()>16000) throw bad("Pedido demasiado largo");
  ShopOrder saved=orders.save(new ShopOrder(p.getName(),r.requestId(),total,details.toString()));
  return ResponseEntity.status(HttpStatus.CREATED).body(receipt(saved));
 }
 private Receipt receipt(ShopOrder o){return new Receipt(o.getId(),o.getTotal(),"CONFIRMED");}
 private ResponseStatusException bad(String s){return new ResponseStatusException(HttpStatus.BAD_REQUEST,s);}
}
