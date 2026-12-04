package es.ugr.dss.dssshop.views;

import android.content.Context;
import android.app.Activity;
import android.text.InputType;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;

import okhttp3.Credentials;

import java.util.function.BiConsumer;

final class Ui {
    static void toast(Context c, String m) {
        Toast.makeText(c, m, Toast.LENGTH_LONG).show();
    }

    static void login(Activity a, String title, BiConsumer<String, String> callback) {
        LinearLayout form = new LinearLayout(a);
        form.setOrientation(1);
        int pad = (int) (20 * a.getResources().getDisplayMetrics().density);
        form.setPadding(pad, 0, pad, 0);
        EditText user = new EditText(a), pass = new EditText(a);
        user.setHint("Usuario");
        user.setSingleLine(true);
        pass.setHint("Contraseña");
        pass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        form.addView(user);
        form.addView(pass);
        AlertDialog dialog = new AlertDialog.Builder(a).setTitle(title).setView(form).setNegativeButton("Cancelar", null).setPositiveButton("Continuar", null).create();
        dialog.setOnShowListener(v -> dialog.getButton(-1).setOnClickListener(w -> {
            String u = user.getText().toString().trim();
            String p = pass.getText().toString();
            if (u.isEmpty() || p.isEmpty() || u.contains(":")) {
                user.setError("Usuario y contraseña válidos requeridos");
                return;
            }
            dialog.dismiss();
            callback.accept(u, Credentials.basic(u, p));
        }));
        dialog.show();
    }
}
