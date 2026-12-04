package es.ugr.dss.dssshop.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.CartLine;
import es.ugr.dss.dssshop.model.Product;

import java.util.List;
import java.util.function.Consumer;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.Holder> {
    private final List<CartLine> lines;
    private final Consumer<Product> plus, minus;

    public CartAdapter(List<CartLine> lines, Consumer<Product> plus, Consumer<Product> minus) {
        this.lines = lines;
        this.plus = plus;
        this.minus = minus;
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name, price, stock, quantity, subtotal;
        final ImageView image;
        final Button plus, minus;

        Holder(View v) {
            super(v);
            name = v.findViewById(R.id.name);
            price = v.findViewById(R.id.price);
            stock = v.findViewById(R.id.cartStock);
            quantity = v.findViewById(R.id.quantity);
            subtotal = v.findViewById(R.id.subtotal);
            image = v.findViewById(R.id.cartImage);
            plus = v.findViewById(R.id.plus);
            minus = v.findViewById(R.id.minus);
        }
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int type) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart, parent, false));
    }

    @Override
    public void onBindViewHolder(Holder h, int i) {
        CartLine l = lines.get(i);
        h.name.setText(l.product.name);
        h.image.setImageResource(ProductPresentation.art(l.product.name));
        h.price.setText(ProductPresentation.money(l.product.price) + " / unidad");
        h.stock.setText("Stock al añadir: " + l.product.stock);
        h.quantity.setText(String.valueOf(l.quantity));
        h.subtotal.setText(ProductPresentation.money(l.quantity * l.product.price));
        h.plus.setEnabled(l.quantity < Math.min(l.product.stock, 99));
        h.plus.setOnClickListener(v -> plus.accept(l.product));
        h.minus.setOnClickListener(v -> minus.accept(l.product));
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }
}
