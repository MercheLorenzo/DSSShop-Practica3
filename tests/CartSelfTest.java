import es.ugr.dss.dssshop.model.*;
import java.math.BigDecimal;
public class CartSelfTest {
 static void check(boolean b,String label){if(!b)throw new AssertionError(label);System.out.println("OK: "+label);}
 public static void main(String[] args){
  Cart c=new Cart();Product p=new Product(1L,"Monitor",9.95,2);
  check(c.count()==0,"carrito vacío");check(c.add(p)&&c.add(p),"agregar dos unidades");check(!c.add(p),"límite de stock");
  check(c.total().equals(new BigDecimal("19.90")),"total exacto");
  OrderRequest r=new OrderRequest("demo",c.lines());check(r.items.size()==1&&r.items.get(0).quantity==2&&r.items.get(0).productId==1L,"payload pedido");
  c.remove(1L);check(c.count()==1,"quitar unidad");c.remove(1L);check(c.count()==0,"quitar última unidad");
  check(!c.add(new Product(2L,"Sin stock",10,0)),"no agregar agotado");
  Product q=new Product(3L,"Teclado",1,100);for(int i=0;i<99;i++)if(!c.add(q))throw new AssertionError("cap");check(!c.add(q),"límite 99 unidades");c.clear();check(c.count()==0&&c.total().signum()==0,"vaciar");
 }
}
