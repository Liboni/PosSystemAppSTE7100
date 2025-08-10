package com.handheld.uhfrdemo;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class NetworkHelper {
    private static final String TAG = "NetworkHelper";
    private static final String PREFS_NAME = "ServerConfig";
    private static final String KEY_SERVER_URL = "server_url";

    private static NetworkHelper instance;
    private OkHttpClient httpClient;
    private Context context;
    private String baseUrl;

    private NetworkHelper(Context context) {
        this.context = context.getApplicationContext();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
        loadServerUrl();
    }

    public static synchronized NetworkHelper getInstance(Context context) {
        if (instance == null) {
            instance = new NetworkHelper(context);
        }
        return instance;
    }

    private void loadServerUrl() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        baseUrl = prefs.getString(KEY_SERVER_URL, "");
    }

    public void updateServerUrl(String url) {
        this.baseUrl = url;
    }

    public boolean hasServerUrl() {
        loadServerUrl(); // Refresh from preferences
        return baseUrl != null && !baseUrl.isEmpty();
    }

    public String getServerUrl() {
        return baseUrl;
    }

    // Generic GET request
    public void get(String endpoint, NetworkCallback callback) {
        if (!hasServerUrl()) {
            callback.onError(new Exception("No server URL configured"));
            return;
        }

        String url = baseUrl + (endpoint.startsWith("/") ? endpoint : "/" + endpoint);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .build();

        Log.d(TAG, "Making GET request to: " + url);

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "GET request failed: " + e.getMessage());
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    Log.d(TAG, "GET response: " + response.code() + " - " + responseBody);

                    if (response.isSuccessful()) {
                        callback.onSuccess(responseBody);
                    } else {
                        callback.onError(new Exception("HTTP " + response.code() + ": " + responseBody));
                    }
                } finally {
                    response.close();
                }
            }
        });
    }

    // Generic POST request
    public void post(String endpoint, String jsonBody, NetworkCallback callback) {
        if (!hasServerUrl()) {
            callback.onError(new Exception("No server URL configured"));
            return;
        }

        String url = baseUrl + (endpoint.startsWith("/") ? endpoint : "/" + endpoint);

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                jsonBody != null ? jsonBody : "{}"
        );

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        Log.d(TAG, "Making POST request to: " + url);
        Log.d(TAG, "POST body: " + jsonBody);

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, "POST request failed: " + e.getMessage());
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    Log.d(TAG, "POST response: " + response.code() + " - " + responseBody);

                    if (response.isSuccessful()) {
                        callback.onSuccess(responseBody);
                    } else {
                        callback.onError(new Exception("HTTP " + response.code() + ": " + responseBody));
                    }
                } finally {
                    response.close();
                }
            }
        });
    }

    // PUT request
    public void put(String endpoint, String jsonBody, NetworkCallback callback) {
        if (!hasServerUrl()) {
            callback.onError(new Exception("No server URL configured"));
            return;
        }

        String url = baseUrl + (endpoint.startsWith("/") ? endpoint : "/" + endpoint);

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                jsonBody != null ? jsonBody : "{}"
        );

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .put(body)
                .build();

        executeRequest(request, callback, "PUT", url);
    }

    // DELETE request
    public void delete(String endpoint, NetworkCallback callback) {
        if (!hasServerUrl()) {
            callback.onError(new Exception("No server URL configured"));
            return;
        }

        String url = baseUrl + (endpoint.startsWith("/") ? endpoint : "/" + endpoint);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .delete()
                .build();

        executeRequest(request, callback, "DELETE", url);
    }

    private void executeRequest(Request request, NetworkCallback callback, String method, String url) {
        Log.d(TAG, "Making " + method + " request to: " + url);

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                Log.e(TAG, method + " request failed: " + e.getMessage());
                callback.onError(e);
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                try {
                    String responseBody = response.body() != null ? response.body().string() : "";
                    Log.d(TAG, method + " response: " + response.code() + " - " + responseBody);

                    if (response.isSuccessful()) {
                        callback.onSuccess(responseBody);
                    } else {
                        callback.onError(new Exception("HTTP " + response.code() + ": " + responseBody));
                    }
                } finally {
                    response.close();
                }
            }
        });
    }

    // Callback interface for network operations
    public interface NetworkCallback {
        void onSuccess(String response);
        void onError(Exception error);
    }
}
