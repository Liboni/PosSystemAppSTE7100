package com.handheld.uhfrdemo;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.handheld.uhfr.R;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URL;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ServerUrlDialog {
    private Dialog dialog;
    private Context context;
    private OnServerUrlSetListener listener;

    // UI Components
    private EditText etServerUrl;
    private Button btnTest, btnCancel, btnSave;
    private LinearLayout llConnectionStatus;
    private ImageView ivStatusIcon;
    private TextView tvConnectionStatus;

    // Network client
    private OkHttpClient httpClient;
    private String currentServerUrl;

    // Preferences
    private static final String PREFS_NAME = "ServerConfig";
    private static final String KEY_SERVER_URL = "server_url";
    private Handler mainHandler = new Handler(Looper.getMainLooper());
    public interface OnServerUrlSetListener {
        void onServerUrlSet(String serverUrl);
    }

    public ServerUrlDialog(Context context, OnServerUrlSetListener listener) {
        this.context = context;
        this.listener = listener;

        // Initialize HTTP client with timeouts
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();

        initializeDialog();
    }

    private void initializeDialog() {
        dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_server_url);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setCancelable(true);

        // Initialize views
        etServerUrl = dialog.findViewById(R.id.etServerUrl);
        btnTest = dialog.findViewById(R.id.btnTest);
        btnCancel = dialog.findViewById(R.id.btnCancel);
        btnSave = dialog.findViewById(R.id.btnSave);
        llConnectionStatus = dialog.findViewById(R.id.llConnectionStatus);
        ivStatusIcon = dialog.findViewById(R.id.ivStatusIcon);
        tvConnectionStatus = dialog.findViewById(R.id.tvConnectionStatus);

        // Load saved URL
        loadSavedUrl();

        // Set up button listeners
        setupButtonListeners();
    }

    private void loadSavedUrl() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedUrl = prefs.getString(KEY_SERVER_URL, "");
        if (!savedUrl.isEmpty()) {
            etServerUrl.setText(savedUrl);
        }
    }

    private void setupButtonListeners() {
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnTest.setOnClickListener(v -> testConnection());

        btnSave.setOnClickListener(v -> {
            String url = etServerUrl.getText().toString().trim();
            if (validateUrl(url)) {
                saveServerUrl(url);
                if (listener != null) {
                    listener.onServerUrlSet(url);
                }
                dialog.dismiss();
                Toast.makeText(context, "Server URL saved successfully", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean validateUrl(String url) {
        if (url.isEmpty()) {
            etServerUrl.setError("Please enter a server URL");
            return false;
        }

        // Basic URL validation
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://" + url;
            etServerUrl.setText(url);
        }

        try {
            new URL(url);
            return true;
        } catch (Exception e) {
            etServerUrl.setError("Please enter a valid URL");
            return false;
        }
    }

    private void testConnection() {
        String url = etServerUrl.getText().toString().trim();
        if (!validateUrl(url)) {
            return;
        }

        // Add http:// if not present
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://" + url;
        }

        showConnectionStatus("Testing connection...", R.drawable.ic_loading, Color.BLUE);

        // Test connection with a simple GET request
        Request request = new Request.Builder()
                .url(url)
                .build();

        httpClient.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                mainHandler.post(() -> {
                    showConnectionStatus("Connection failed: " + e.getMessage(),
                            R.drawable.ic_error, Color.RED);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                mainHandler.post(() -> {
                    if (response.isSuccessful()) {
                        showConnectionStatus("Connection successful!",
                                R.drawable.ic_success, Color.GREEN);
                    } else {
                        showConnectionStatus("Server responded with error: " + response.code(),
                                R.drawable.ic_warning, Color.YELLOW);
                    }
                });
                response.close();
            }
        });
    }

    private void showConnectionStatus(String message, int iconRes, int color) {
        llConnectionStatus.setVisibility(View.VISIBLE);
        tvConnectionStatus.setText(message);
        tvConnectionStatus.setTextColor(color);
        ivStatusIcon.setImageResource(iconRes);
    }

    private void saveServerUrl(String url) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_SERVER_URL, url).apply();
        currentServerUrl = url;
    }

    public String getSavedServerUrl() {
        if (currentServerUrl != null) {
            return currentServerUrl;
        }
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_SERVER_URL, "");
    }

    public void show() {
        if (dialog != null) {
            dialog.show();
        }
    }

    public void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }

    // Helper methods for making HTTP requests after URL is set
    public void makeGetRequest(String endpoint, Callback callback) {
        String baseUrl = getSavedServerUrl();
        if (baseUrl.isEmpty()) {
            callback.onFailure(null, new IOException("No server URL configured"));
            return;
        }

        Request request = new Request.Builder()
                .url(baseUrl + endpoint)
                .build();

        httpClient.newCall(request).enqueue(callback);
    }

    public void makePostRequest(String endpoint, String jsonBody, Callback callback) {
        String baseUrl = getSavedServerUrl();
        if (baseUrl.isEmpty()) {
            callback.onFailure(null, new IOException("No server URL configured"));
            return;
        }

        RequestBody body = RequestBody.create(
                MediaType.parse("application/json; charset=utf-8"),
                jsonBody
        );

        Request request = new Request.Builder()
                .url(baseUrl + endpoint)
                .post(body)
                .build();

        httpClient.newCall(request).enqueue(callback);
    }
}
