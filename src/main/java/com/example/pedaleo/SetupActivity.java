package com.example.pedaleo;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import com.xcadey.sdk.XcadeySystem;

public final class SetupActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Button button = new Button(this);
        button.setText("Activar la extensión y sus permisos");
        button.setOnClickListener(v -> {
            try { startActivity(XcadeySystem.createPermissionSettingsIntent(this)); }
            catch (android.content.ActivityNotFoundException e) { button.setText("Abre Extensiones → Ride extensions"); }
        });
        setContentView(button);
    }
}
