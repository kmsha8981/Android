package com.fabtex.erp;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import androidx.webkit.WebViewAssetLoader;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private SQLiteDatabase db;
    private WebViewAssetLoader assetLoader;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        db = openOrCreateDatabase("fabtex_private.db", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS mirror (store_name TEXT NOT NULL, item_key TEXT NOT NULL, item_json TEXT NOT NULL, PRIMARY KEY(store_name,item_key))");
        assetLoader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
            .build();
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return assetLoader.shouldInterceptRequest(request.getUrl());
            }
        });
        web.addJavascriptInterface(new FabtexNative(), "FABTEXNative");
        setContentView(web);
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
    }

    private class FabtexNative {
        @JavascriptInterface public synchronized boolean put(String store, String key, String json) {
            try {
                ContentValues v = new ContentValues();
                v.put("store_name", store); v.put("item_key", key); v.put("item_json", json);
                db.insertWithOnConflict("mirror", null, v, SQLiteDatabase.CONFLICT_REPLACE);
                return true;
            } catch (Exception e) { return false; }
        }
        @JavascriptInterface public synchronized String all(String store) {
            JSONArray out = new JSONArray();
            Cursor c = db.rawQuery("SELECT item_json FROM mirror WHERE store_name=? ORDER BY item_key", new String[]{store});
            try { while (c.moveToNext()) out.put(c.getString(0)); } finally { c.close(); }
            JSONArray values = new JSONArray();
            for (int i=0;i<out.length();i++) {
                try { values.put(new JSONArray(out.getString(i))); }
                catch (JSONException e) { try { values.put(new JSONObject(out.getString(i))); } catch (JSONException ignored) { values.put(out.optString(i)); } }
            }
            return values.toString();
        }
        @JavascriptInterface public synchronized boolean delete(String store, String key) {
            return db.delete("mirror", "store_name=? AND item_key=?", new String[]{store,key}) >= 0;
        }
        @JavascriptInterface public String info() {
            return "{\"engine\":\"SQLite\",\"location\":\"app-private persistent storage\"}";
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
    @Override protected void onDestroy() {
        if (web != null) web.destroy();
        if (db != null) db.close();
        super.onDestroy();
    }
}
