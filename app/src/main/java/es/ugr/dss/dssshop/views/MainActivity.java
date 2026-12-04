package es.ugr.dss.dssshop.views;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.BuildConfig;
import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.adapters.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.Result;
import es.ugr.dss.dssshop.data.CartStore;
import es.ugr.dss.dssshop.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private static final int PAGE_SIZE = 12;
    private List<Product> all = new ArrayList<>();
    private RecyclerView list;
    private TextView status, txtPage;
    private EditText search;
    private View pagination;
    private Button previous, next;
    private CartStore store;
    private boolean loading;
    private int page = 0;
    private int pageCount = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        list = findViewById(R.id.recyclerProducts);
        status = findViewById(R.id.status);
        search = findViewById(R.id.search);
        pagination = findViewById(R.id.pagination);
        txtPage = findViewById(R.id.txtPage);
        previous = findViewById(R.id.btnPreviousPage);
        next = findViewById(R.id.btnNextPage);

        GridLayoutManager grid = new GridLayoutManager(this, 2);
        list.setLayoutManager(grid);
        list.addOnLayoutChangeListener((v, left, top, right, bottom,
                                        oldLeft, oldTop, oldRight, oldBottom) -> {
            int width = right - left - list.getPaddingLeft() - list.getPaddingRight();
            float dp = width / getResources().getDisplayMetrics().density;
            int columns = Math.max(1, Math.min(4, (int) (dp / 160)));
            if (grid.getSpanCount() != columns) grid.setSpanCount(columns);
        });

        previous.setOnClickListener(v -> {
            if (!loading && page > 0) {
                page--;
                filter();
            }
        });
        next.setOnClickListener(v -> {
            if (!loading && page + 1 < pageCount) {
                page++;
                filter();
            }
        });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            public void onTextChanged(CharSequence s, int st, int before, int c) {
                page = 0;
                if (!loading) filter();
            }

            public void afterTextChanged(Editable e) {
            }
        });
        findViewById(R.id.btnRefresh).setOnClickListener(v -> load());
        Navigation.bind(this, () -> true, () -> {
            page = 0;
            if (!loading) filter();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        store = new CartStore(this);
        badge();
        load();
    }

    private void badge() {
        ((Button) findViewById(R.id.btnCart)).setText("Carrito (" + store.cart.count() + ")");
    }

    private void load() {
        if (loading) return;
        loading = true;
        previous.setEnabled(false);
        next.setEnabled(false);
        status.setText("Cargando catálogo…");
        Result.run(ApiClient.getProductApi().getProducts(), p -> {
            loading = false;
            if (isFinishing() || isDestroyed()) return;
            all = p == null ? new ArrayList<>() : p;
            filter();
        }, e -> {
            loading = false;
            if (isFinishing() || isDestroyed()) return;
            all = new ArrayList<>();
            filter();
            status.setText(e);
        });
    }

    private void filter() {
        // Primero se filtra TODO el catálogo; después se selecciona la página.
        String q = search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Product> matches = new ArrayList<>();
        for (Product p : all) {
            if (p.name != null && p.name.toLowerCase(Locale.ROOT).contains(q)) matches.add(p);
        }
        int total = matches.size();
        pageCount = (total + PAGE_SIZE - 1) / PAGE_SIZE;
        page = Math.max(0, Math.min(page, pageCount - 1));
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, total);
        List<Product> shown = new ArrayList<>(matches.subList(start, end));
        list.setAdapter(new ProductAdapter(shown, "Añadir", p -> {
            if (store != null && store.cart.add(p)) {
                store.save();
                badge();
                Ui.toast(this, "Añadido al carrito");
            } else {
                Ui.toast(this, "Stock o límite del carrito alcanzado");
            }
        }));
        if (!shown.isEmpty()) list.scrollToPosition(0);
        if (total == 0) {
            status.setText("No se encontraron productos");
            txtPage.setText("");
        } else {
            status.setText("Mostrando " + (start + 1) + "–" + end + " de " + total + " productos");
            txtPage.setText("Página " + (page + 1) + " / " + pageCount);
        }
        pagination.setVisibility(pageCount > 1 ? View.VISIBLE : View.GONE);
        previous.setEnabled(page > 0);
        next.setEnabled(page + 1 < pageCount);
    }
}
