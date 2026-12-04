package es.ugr.dss.dssshop.adapters;

import android.content.Context;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import es.ugr.dss.dssshop.R;

import java.text.Normalizer;
import java.text.NumberFormat;
import java.util.Locale;

final class ProductPresentation {
    private static final Locale ES = new Locale("es", "ES");

    private ProductPresentation() {
    }

    static String money(double price) {
        return NumberFormat.getCurrencyInstance(ES).format(price);
    }

    static int art(String name) {
        String n = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        if (n.contains("portatil") || n.contains("laptop")) return R.drawable.art_laptop;
        if (n.contains("sobremesa") || n.contains("pc racing") || n.contains("imac"))
            return R.drawable.art_desktop;
        if (n.contains("galaxy fit") || n.contains("blackview z40") || n.contains("smartwatch") || n.contains("smart band"))
            return R.drawable.art_watch;
        if (n.contains("iphone") || n.contains("galaxy")) return R.drawable.art_phone;
        if (n.contains("silla")) return R.drawable.art_chair;
        if (n.contains("monitor")) return R.drawable.art_monitor;
        if (n.contains("combo") || n.contains("pack")) return R.drawable.art_generic;
        if (n.contains("auriculares")) return R.drawable.art_headset;
        if (n.contains("teclado")) return R.drawable.art_keyboard;
        if (n.contains("raton") || n.contains("mouse")) return R.drawable.art_mouse;
        return R.drawable.art_generic;
    }

    static String stockLabel(int stock) {
        if (stock <= 0) return "Agotado";
        return stock + " en stock";
    }

    static void stockBadge(TextView view, int stock) {
        Context c = view.getContext();
        view.setText(stockLabel(stock));
        view.setBackgroundResource(stock <= 0 ? R.drawable.stock_empty : stock <= 3 ? R.drawable.stock_low_bg : R.drawable.stock_available);
        view.setTextColor(ContextCompat.getColor(c, stock <= 0 ? R.color.stock_out : stock <= 3 ? R.color.stock_low : R.color.stock_ok));
    }
}
