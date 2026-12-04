package es.ugr.dss.dssshop.views;

import android.content.Intent;
import android.graphics.Typeface;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import es.ugr.dss.dssshop.BuildConfig;
import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.data.CartStore;

import java.util.function.BooleanSupplier;

final class Navigation {
    private static final int[] IDS = {R.id.btnCatalog, R.id.btnCart, R.id.btnMaps, R.id.btnAdmin};
    private static final Class<?>[] SCREENS = {MainActivity.class, CartActivity.class, MapsActivity.class, AdminActivity.class};

    static void bind(AppCompatActivity activity, BooleanSupplier allowed, Runnable currentAction) {
        for (int i = 0; i < IDS.length; i++) {
            final Class<?> target = SCREENS[i];
            Button button = activity.findViewById(IDS[i]);
            boolean current = target.equals(activity.getClass());
            if (current) {
                button.setBackgroundResource(R.drawable.shop_secondary);
                button.setTypeface(button.getTypeface(), Typeface.BOLD);
            }
            button.setOnClickListener(v -> {
                if (!allowed.getAsBoolean() || activity.isFinishing()) return;
                if (current) {
                    if (currentAction != null) currentAction.run();
                    return;
                }
                if (target == MapsActivity.class && !BuildConfig.MAPS_CONFIGURED) {
                    Ui.toast(activity, "Configura MAPS_API_KEY en local.properties y recompila");
                    return;
                }
                Intent intent = new Intent(activity, target);
                if (target == MainActivity.class)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                activity.startActivity(intent);
                if (!(activity instanceof MainActivity)) activity.finish();
            });
        }
        badge(activity);
    }

    static void badge(AppCompatActivity activity) {
        Button cart = activity.findViewById(R.id.btnCart);
        if (cart != null) cart.setText("Carrito (" + new CartStore(activity).cart.count() + ")");
    }

    static void enabled(AppCompatActivity activity, boolean enabled) {
        for (int id : IDS) activity.findViewById(id).setEnabled(enabled);
    }
}
