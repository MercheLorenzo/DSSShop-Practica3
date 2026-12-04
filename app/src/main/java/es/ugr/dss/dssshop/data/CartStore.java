package es.ugr.dss.dssshop.data;

import android.content.*;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.util.*;

import es.ugr.dss.dssshop.model.*;

public class CartStore {
    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    public final Cart cart;

    public CartStore(Context c) {
        prefs = c.getSharedPreferences("cart", Context.MODE_PRIVATE);
        List<CartLine> saved = null;
        try {
            saved = gson.fromJson(prefs.getString("lines", "[]"), new TypeToken<List<CartLine>>() {
            }.getType());
        } catch (JsonParseException ignored) {
        }
        cart = new Cart(saved);
    }

    public void save() {
        prefs.edit().putString("lines", gson.toJson(cart.lines())).remove("requestId").remove("requestUser").apply();
    }

    public String requestId(String username) {
        String id = prefs.getString("requestId", null);
        if (id == null || !username.equals(prefs.getString("requestUser", ""))) {
            id = UUID.randomUUID().toString();
            prefs.edit().putString("requestId", id).putString("requestUser", username).apply();
        }
        return id;
    }
}
