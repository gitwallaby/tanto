package com.gitwallaby.tanto;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Gemini アプリを開く。入っていなければブラウザで gemini.google.com を開く。 */
@CapacitorPlugin(name = "AcGemini")
public class AcGeminiPlugin extends Plugin {

    @PluginMethod
    public void open(PluginCall call) {
        Context context = getContext();
        Intent intent = context.getPackageManager().getLaunchIntentForPackage("com.google.android.apps.bard");
        if (intent == null) intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://gemini.google.com/app"));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
            call.resolve();
        } catch (Exception e) {
            call.reject("open");
        }
    }
}
