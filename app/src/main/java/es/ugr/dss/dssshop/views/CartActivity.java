package es.ugr.dss.dssshop.views;

import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.*;
import androidx.recyclerview.widget.*;

import es.ugr.dss.dssshop.*;
import es.ugr.dss.dssshop.api.*;
import es.ugr.dss.dssshop.model.*;
import es.ugr.dss.dssshop.data.*;
import es.ugr.dss.dssshop.adapters.*;

public class CartActivity extends AppCompatActivity {
    private CartStore store;
    private RecyclerView list;
    private boolean busy;

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_cart);
        store = new CartStore(this);
        list = findViewById(R.id.recyclerCart);
        list.setLayoutManager(new LinearLayoutManager(this));
        Navigation.bind(this, () -> !busy, null);
        findViewById(R.id.btnClear).setOnClickListener(v -> {
            if (!busy)
                new AlertDialog.Builder(this).setMessage("¿Vaciar el carrito?").setNegativeButton("Cancelar", null).setPositiveButton("Vaciar", (d, w) -> {
                    store.cart.clear();
                    store.save();
                    render();
                }).show();
        });
        findViewById(R.id.btnCheckout).setOnClickListener(v -> checkout());
        render();
    }

    private void render() {
        Navigation.badge(this);
        Navigation.enabled(this, !busy);
        list.setAdapter(new CartAdapter(store.cart.lines(), p -> {
            if (!busy) {
                if (store.cart.add(p)) {
                    store.save();
                    render();
                } else Ui.toast(this, "Stock o límite alcanzado");
            }
        }, p -> {
            if (!busy) {
                store.cart.remove(p.id);
                store.save();
                render();
            }
        }));
        ((TextView) findViewById(R.id.total)).setText("Total estimado: " + java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("es", "ES")).format(store.cart.total()));
        ((TextView) findViewById(R.id.status)).setText(store.cart.count() == 0 ? "Carrito vacío" : store.cart.count() + " unidades");
        findViewById(R.id.btnCheckout).setEnabled(!busy && store.cart.count() > 0);
        findViewById(R.id.btnClear).setEnabled(!busy);
    }

    private void checkout() {
        if (busy || store.cart.count() == 0) return;
        new AlertDialog.Builder(this).setTitle("Checkout").setMessage("Confirmar pedido por un total estimado de " + store.cart.total() + " EUR. El servidor calcula el importe definitivo. Compra académica, sin pago real.").setNegativeButton("Cancelar", null).setPositiveButton("Continuar", (d, w) -> Ui.login(this, "Autenticación de compra", (u, a) -> send(u, a))).show();
    }

    private void send(String user, String auth) {
        busy = true;
        render();
        ((TextView) findViewById(R.id.status)).setText("Enviando pedido…");
        Result.run(ApiClient.getProductApi().order(auth, new OrderRequest(store.requestId(user), store.cart.lines())), r -> {
            busy = false;
            if (r == null || r.id == null) {
                render();
                Ui.toast(this, "Respuesta de pedido inválida");
                return;
            }
            store.cart.clear();
            store.save();
            if (isDestroyed()) return;
            render();
            new AlertDialog.Builder(this).setTitle("Pedido confirmado").setMessage("Pedido #" + r.id + " · Total: " + r.total + " EUR").setPositiveButton("Aceptar", null).show();
        }, e -> {
            busy = false;
            if (!isDestroyed()) {
                render();
                ((TextView) findViewById(R.id.status)).setText(e);
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (!busy) super.onBackPressed();
    }
}
