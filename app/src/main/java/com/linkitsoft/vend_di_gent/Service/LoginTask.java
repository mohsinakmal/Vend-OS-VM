package com.linkitsoft.vend_di_gent.Service;

import static com.linkitsoft.vend_di_gent.Constants.AppConstants.API_ERROR_MSG;
import static com.linkitsoft.vend_di_gent.Constants.AppConstants.TAG_LOGIN;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTHORIZATION;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTH_BEARER;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.LOGIN;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.ROUTE;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonObjectRequest;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class LoginTask {

    private final Context context;
    private final String machineId;
    private final String email;
    private final String password;
    private OnLoginListener onLoginListener;
    private int responseStatusCode = -1;

    public LoginTask(Context context, String machineId, String email, String password) {
        this.context = context;
        this.machineId = machineId;
        this.email = email;
        this.password = password;
    }

    public void execute(OnLoginListener listener) {
        this.onLoginListener = listener;
        String uri = BASE_URL + ROUTE + LOGIN;
        JSONObject requestBody = createRequestBody();
        if (requestBody == null) return;

        Log.d(TAG_LOGIN, "Login URL: " + uri);
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                uri,
                requestBody,
                response -> handleResponse(response, responseStatusCode),
                error -> {
                    int statusCode = -1;
                    String apiMessage = API_ERROR_MSG;
                    if (error.networkResponse != null) {
                        statusCode = error.networkResponse.statusCode;
                        apiMessage = getErrorMessage(error.networkResponse);
                    } else if (error.getMessage() != null) {
                        apiMessage = error.getMessage();
                    }
                    Log.e(TAG_LOGIN, "Login failed. Status: " + statusCode + ", Message: " + apiMessage);
                    notifyException(apiMessage);
                }
        ) {
            @Override
            protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
                responseStatusCode = response.statusCode;
                return super.parseNetworkResponse(response);
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put(AUTHORIZATION, AUTH_BEARER);
                return headers;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(10000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        VMRequest.getInstance().getRequestQueue().add(request);
    }

    private JSONObject createRequestBody() {
        try {
            JSONObject body = new JSONObject();
            body.put("machineId", machineId);
            body.put("email", email);
            body.put("password", password);
            return body;
        } catch (JSONException e) {
            Log.e(TAG_LOGIN, "Request body error", e);
            notifyException(context.getString(R.string.unexpected_response));
            return null;
        }
    }

    private void handleResponse(JSONObject response, int statusCode) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                if (statusCode != 200 || !response.optBoolean("isSuccess", false)) {
                    notifyInvalid(response.optString("message", context.getString(R.string.unexpected_response)));
                    return;
                }
                JSONObject data = response.optJSONObject("data");
                JSONObject machine = (data != null) ? data.optJSONObject("machine") : null;
                if (machine == null) {
                    notifyUnexpectedResponse();
                    return;
                }
                saveLoginData(data.optString("accessToken", ""), data.optString("expiresAt", ""), machine);
                AppExecutors.getInstance().mainThread().execute(() -> {
                    if (onLoginListener != null) onLoginListener.onLoginSuccess();
                });
            } catch (Exception e) {
                Log.e(TAG_LOGIN, "Parsing error", e);
                notifyUnexpectedResponse();
            }
        });
    }

    private void saveLoginData(String token, String expiresAt, JSONObject machine) {
        LocalDataManager manager = LocalDataManager.getInstance();
        manager.clear();
        manager.putString("token", token);
        manager.putString("expiresAt", expiresAt);
        manager.putString("vendingId", machine.optString("id", ""));
        manager.putString("machineId", machine.optString("machineId", ""));
        manager.putString("machineEmail", machine.optString("email", ""));
        manager.putString("email", machine.optString("email", ""));
        manager.putString("companyId", machine.optString("companyId", ""));
        manager.putString("locationId", machine.optString("locationId", ""));
        manager.putString("planogramId", machine.optString("planogramId", ""));
        manager.putBoolean("isLocked", machine.optBoolean("isLocked", false));
        manager.putBoolean("isUnderMaintenance", machine.optBoolean("isUnderMaintenance", false));
        manager.putString("password", password);
    }

    private String getErrorMessage(NetworkResponse response) {
        try {
            if (response.data == null) return CommonUtils.getErrorMessageForStatusCode(response.statusCode);
            JSONObject error = new JSONObject(new String(response.data, StandardCharsets.UTF_8));
            return error.optString("message", CommonUtils.getErrorMessageForStatusCode(response.statusCode));
        } catch (Exception e) {
            return CommonUtils.getErrorMessageForStatusCode(response.statusCode);
        }
    }

    private void notifyException(String msg) {
        AppExecutors.getInstance().mainThread().execute(() -> {
            if (onLoginListener != null) onLoginListener.onLoginException(msg);
        });
    }

    private void notifyInvalid(String msg) {
        AppExecutors.getInstance().mainThread().execute(() -> {
            if (onLoginListener != null) onLoginListener.onLoginInvalid(msg);
        });
    }

    private void notifyUnexpectedResponse() {
        notifyException(context.getString(R.string.unexpected_response));
    }

    public interface OnLoginListener {
        void onLoginSuccess();
        void onLoginException(String errorMsg);
        void onLoginInvalid(String errorMsg);
    }
}
