package es.ugr.dss.dssshop.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;

import java.util.List;
import java.util.function.Consumer;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.Holder> {
    private final List<Product> products;
    private final String action;
    private final Consumer<Product> click;
    private final Consumer<Product> edit;

    public ProductAdapter(List<Product> products, String action, Consumer<Product> click) {
        this(products, action, click, null);
    }

    public ProductAdapter(List<Product> products, String action, Consumer<Product> click, Consumer<Product> edit) {
        this.products = products;
        this.action = action;
        this.click = click;
        this.edit = edit;
    }

    public static class Holder extends RecyclerView.ViewHolder {
        final TextView name, price, stock;
        final ImageView image;
        final Button button, details, edit;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.txtProductName);
            price = v.findViewById(R.id.txtProductPrice);
            stock = v.findViewById(R.id.txtStock);
            image = v.findViewById(R.id.image);
            button = v.findViewById(R.id.btnAddToCart);
            details = v.findViewById(R.id.btnDetails);
            edit = v.findViewById(R.id.btnEdit);
        }
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int type) {
        int layout = "Añadir".equals(action) ? R.layout.item_product : R.layout.item_admin_product;
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(Holder h, int i) {
        Product p = products.get(i);
        boolean buying = "Añadir".equals(action);
        h.name.setText(p.name);
        h.price.setText(ProductPresentation.money(p.price));
        ProductPresentation.stockBadge(h.stock, p.stock);
        h.image.setImageResource(ProductPresentation.art(p.name));
        h.button.setText(buying ? (p.stock > 0 ? "+ Añadir" : "Agotado") : action);
        h.button.setEnabled(!buying || p.stock > 0);
        h.button.setOnClickListener(v -> click.accept(p));
        if (h.edit != null) {
            h.edit.setVisibility(edit == null ? View.GONE : View.VISIBLE);
            h.edit.setOnClickListener(v -> {
                if (edit != null) edit.accept(p);
            });
        }
        View.OnClickListener show = v -> new AlertDialog.Builder(v.getContext())
                .setTitle("Detalles del producto")
                .setMessage(p.name + "\n\n" + ProductPresentation.money(p.price) + "\n" + ProductPresentation.stockLabel(p.stock))
                .setPositiveButton("Cerrar", null).show();
        h.details.setOnClickListener(show);
        h.image.setOnClickListener(show);
        h.name.setOnClickListener(show);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }
}
