package es.ugr.dss.dssshop.views;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.adapters.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.Result;
import es.ugr.dss.dssshop.data.AdminSession;
import es.ugr.dss.dssshop.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminActivity extends AppCompatActivity {
    private static final int PAGE_SIZE = 12;
    private final List<Product> products = new ArrayList<>();
    private RecyclerView list;
    private TextView status, count, pageLabel;
    private EditText search;
    private View pagination;
    private Button previous, next, login, add;
    private int page, pageCount;
    private boolean busy, verified;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_admin);
        list = findViewById(R.id.recyclerProducts);
        list.setLayoutManager(new LinearLayoutManager(this));
        status = findViewById(R.id.status);
        count = findViewById(R.id.adminCount);
        pageLabel = findViewById(R.id.txtPage);
        search = findViewById(R.id.search);
        pagination = findViewById(R.id.pagination);
        previous = findViewById(R.id.btnPreviousPage);
        next = findViewById(R.id.btnNextPage);
        login = findViewById(R.id.btnLogin);
        add = findViewById(R.id.btnAdd);
        Navigation.bind(this, () -> !busy, null);
        previous.setOnClickListener(v -> {
            if (!busy && page > 0) {
                page--;
                render();
            }
        });
        next.setOnClickListener(v -> {
            if (!busy && page + 1 < pageCount) {
                page++;
                render();
            }
        });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
                page = 0;
                if (verified && !busy) render();
            }

            public void afterTextChanged(Editable e) {
            }
        });
        login.setOnClickListener(v -> {
            if (busy) return;
            if (AdminSession.authorization() != null) {
                AdminSession.clear();
                verified = false;
                products.clear();
                page = 0;
                search.setText("");
                status.setText("Sesión cerrada");
                render();
                controls();
            } else Ui.login(this, "Acceso administrativo", this::authenticate);
        });
        add.setOnClickListener(v -> productForm(null));
        render();
        controls();
        if (AdminSession.authorization() != null)
            authenticate(AdminSession.username(), AdminSession.authorization());
    }

    private boolean alive() {
        return !isFinishing() && !isDestroyed();
    }

    private void authenticate(String username, String auth) {
        busy = true;
        verified = false;
        status.setText("Verificando permisos…");
        controls();
        Result.run(ApiClient.getProductApi().admin(auth), response -> {
            if (!alive()) return;
            if (response == null || !"ADMIN".equals(response.get("role"))) {
                AdminSession.clear();
                error("403 - No tienes permiso");
                return;
            }
            AdminSession.open(username, auth);
            verified = true;
            status.setText("Administrador: " + username);
            load();
        }, e -> {
            if (!alive()) return;
            AdminSession.clear();
            verified = false;
            error(e);
        });
    }

    private void controls() {
        boolean enabled = verified && !busy && AdminSession.authorization() != null;
        login.setEnabled(!busy);
        login.setText(AdminSession.authorization() == null ? "Iniciar sesión" : "Cerrar sesión");
        add.setEnabled(enabled);
        search.setEnabled(enabled);
        previous.setEnabled(enabled && page > 0);
        next.setEnabled(enabled && page + 1 < pageCount);
        Navigation.enabled(this, !busy);
    }

    private void load() {
        if (!verified || AdminSession.authorization() == null) return;
        busy = true;
        controls();
        Result.run(ApiClient.getProductApi().getProducts(), p -> {
            if (!alive()) return;
            products.clear();
            if (p != null) products.addAll(p);
            busy = false;
            render();
            controls();
        }, this::error);
    }

    private void render() {
        List<Product> matches = new ArrayList<>();
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        if (verified) for (Product p : products)
            if (p.name != null && p.name.toLowerCase(Locale.ROOT).contains(q)) matches.add(p);
        int total = matches.size();
        pageCount = (total + PAGE_SIZE - 1) / PAGE_SIZE;
        page = Math.max(0, Math.min(page, pageCount - 1));
        int start = page * PAGE_SIZE, end = Math.min(start + PAGE_SIZE, total);
        list.setAdapter(new ProductAdapter(new ArrayList<>(matches.subList(start, end)),
                "Eliminar", this::delete, this::productForm));
        if (end > start) list.scrollToPosition(0);
        count.setText(!verified ? "" : total == 0 ? "No se encontraron productos" :
                "Mostrando " + (start + 1) + "–" + end + " de " + total + " productos");
        pageLabel.setText(total == 0 ? "" : "Página " + (page + 1) + " / " + pageCount);
        pagination.setVisibility(pageCount > 1 ? View.VISIBLE : View.GONE);
        controls();
    }

    private boolean canModify() {
        return verified && !busy && AdminSession.authorization() != null;
    }

    private void productForm(Product original) {
        if (!canModify()) return;
        boolean editing = original != null;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        form.setPadding(padding, 0, padding, 0);
        EditText name = field(form, "Nombre del producto", InputType.TYPE_CLASS_TEXT);
        EditText price = field(form, "Precio (€)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText stock = field(form, "Stock", InputType.TYPE_CLASS_NUMBER);
        if (editing) {
            name.setText(original.name);
            price.setText(java.math.BigDecimal.valueOf(original.price).toPlainString());
            stock.setText(String.valueOf(original.stock));
        } else stock.setText("20");
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(form);
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(editing ? "Editar producto" : "Nuevo producto")
                .setView(scroll).setNegativeButton("Cancelar", null)
                .setPositiveButton(editing ? "Guardar cambios" : "Añadir producto", null).create();
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(w -> {
            if (!canModify()) return;
            String n = name.getText().toString().trim();
            if (n.isEmpty() || n.length() > 255) {
                name.setError("Nombre obligatorio (máximo 255 caracteres)");
                return;
            }
            double p;
            int units;
            try {
                p = Double.parseDouble(price.getText().toString().trim().replace(',', '.'));
            } catch (NumberFormatException ex) {
                price.setError("Introduce un precio válido");
                return;
            }
            if (!Double.isFinite(p) || p <= 0 || p > 1000000) {
                price.setError("Precio positivo, máximo 1.000.000 €");
                return;
            }
            try {
                units = Integer.parseInt(stock.getText().toString().trim());
            } catch (NumberFormatException ex) {
                stock.setError("Introduce un stock entero");
                return;
            }
            if (units < 0 || units > 100000) {
                stock.setError("Stock entre 0 y 100.000");
                return;
            }
            Product value = new Product(editing ? original.id : null, n, p, units);
            dialog.dismiss();
            busy = true;
            controls();
            retrofit2.Call<Product> call = editing
                    ? ApiClient.getProductApi().update(AdminSession.authorization(), original.id, value)
                    : ApiClient.getProductApi().add(AdminSession.authorization(), value);
            Result.run(call, saved -> {
                if (!alive()) return;
                status.setText(editing ? "Producto actualizado" : "Producto creado");
                load();
            }, this::error);
        }));
        dialog.show();
    }

    private EditText field(LinearLayout form, String hint, int type) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setInputType(type);
        input.setSingleLine(true);
        form.addView(input);
        return input;
    }

    private void delete(Product p) {
        if (!canModify()) return;
        new AlertDialog.Builder(this).setTitle("Eliminar producto").setMessage(p.name)
                .setNegativeButton("Cancelar", null).setPositiveButton("Eliminar", (d, w) -> {
                    if (!canModify()) return;
                    busy = true;
                    controls();
                    Result.run(ApiClient.getProductApi().delete(AdminSession.authorization(), p.id), r -> {
                        if (!alive()) return;
                        status.setText("Producto eliminado");
                        load();
                    }, this::error);
                }).show();
    }

    private void error(String e) {
        if (!alive()) return;
        busy = false;
        if (e.startsWith("401") || e.startsWith("403")) {
            AdminSession.clear();
            verified = false;
            products.clear();
            page = 0;
            render();
        }
        status.setText(e);
        controls();
    }

    @Override
    public void onBackPressed() {
        if (!busy) super.onBackPressed();
    }
}
