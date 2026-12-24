package com.gitwallaby.tanto;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 文章のファイル(バックアップの JSON)を端末の「ダウンロード」に保存する部品。
 * アプリの中の画面では、ブラウザのような「ダウンロード」が働かないので使う。
 * save({name, text, mime}) → { where }(保存した場所の呼び名)
 */
@CapacitorPlugin(name = "AcFile")
public class AcFilePlugin extends Plugin {

    @PluginMethod
    public void save(PluginCall call) {
        String name = call.getString("name");
        String text = call.getString("text");
        String mime = call.getString("mime", "application/json");
        if (name == null || text == null) {
            call.reject("保存する中身がありません");
            return;
        }
        String safe = name.replaceAll("[\\\\/:*?\"<>|]", "_");
        try {
            byte[] data = text.getBytes(StandardCharsets.UTF_8);
            String where;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver cr = getContext().getContentResolver();
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, safe);
                v.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (uri == null) throw new Exception("保存先を作れません");
                try (OutputStream os = cr.openOutputStream(uri)) {
                    os.write(data);
                }
                where = "ダウンロード";
            } else {
                File dir = getContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                try (OutputStream os = new FileOutputStream(new File(dir, safe))) {
                    os.write(data);
                }
                where = "アプリの中のダウンロード";
            }
            JSObject o = new JSObject();
            o.put("where", where);
            call.resolve(o);
        } catch (Exception e) {
            call.reject("保存できませんでした: " + e.getMessage());
        }
    }
}
