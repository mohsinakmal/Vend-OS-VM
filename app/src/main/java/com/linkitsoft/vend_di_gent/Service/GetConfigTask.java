package com.linkitsoft.vend_di_gent.Service;

import static com.linkitsoft.vend_di_gent.Constants.AppConstants.API_ERROR_MSG;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTHORIZATION;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.AUTH_BEARER;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.BASE_URL;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.GET_CONFIG;
import static com.linkitsoft.vend_di_gent.Constants.WebServiceConstants.ROUTE;

import android.content.Context;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.toolbox.JsonObjectRequest;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.linkitsoft.vend_di_gent.DbModels.AdvertisementModel;
import com.linkitsoft.vend_di_gent.Helper.AppExecutors;
import com.linkitsoft.vend_di_gent.Helper.CommonUtils;
import com.linkitsoft.vend_di_gent.Helper.LocalDataManager;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.SqlLiteDb.VendingDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GetConfigTask {

    private static final String TAG = "GetConfigTask";
    private final Context context;
    private OnConfigListener onConfigListener;
    private int responseStatusCode = -1;

    public GetConfigTask(Context context) {
        this.context = context;
    }

    public void execute(OnConfigListener listener) {
        this.onConfigListener = listener;
        String uri = BASE_URL + ROUTE + GET_CONFIG;
        Log.d(TAG, "Config URL: " + uri);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                uri,
                null,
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
                    Log.e(TAG, "Config failed. Status: " + statusCode + ", Message: " + apiMessage);
                    notifyError(apiMessage);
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
                String token = LocalDataManager.getInstance().getString("token");
                headers.put(AUTHORIZATION, AUTH_BEARER + token);
                return headers;
            }
        };

        request.setRetryPolicy(new DefaultRetryPolicy(10000, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        VMRequest.getInstance().getRequestQueue().add(request);
    }

    private void handleResponse(JSONObject response, int statusCode) {
        AppExecutors.getInstance().diskIO().execute(() -> {
            try {
                if (statusCode != 200 || !response.optBoolean("isSuccess", false)) {
                    String message = response.optString("message", context.getString(R.string.unexpected_response));
                    notifyError(message);
                    return;
                }
                JSONObject dataObject = response.optJSONObject("data");
                if (dataObject == null) {
                    notifyUnexpectedResponse();
                    return;
                }
                saveConfigData(dataObject);
                AppExecutors.getInstance().mainThread().execute(() -> {
                    if (onConfigListener != null) onConfigListener.onConfigSuccess();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error parsing config", e);
                notifyUnexpectedResponse();
            }
        });
    }

    private void saveConfigData(JSONObject data) {
        LocalDataManager localDataManager = LocalDataManager.getInstance();
        localDataManager.putString("machineName", data.optString("name", ""));
        localDataManager.putString("firmwareVersion", data.optString("firmwareVersion", ""));
        localDataManager.putInt("machineType", data.optInt("type", 0));
        localDataManager.putInt("machineTheme", data.optInt("theme", 0));
        localDataManager.putInt("onlineStatus", data.optInt("onlineStatus", 0));
        localDataManager.putInt("syncStatus", data.optInt("syncStatus", 0));
        
        JSONObject location = data.optJSONObject("location");
        if (location != null) {
            localDataManager.putString("locationName", location.optString("name", ""));
            localDataManager.putString("locationAddress", location.optString("address", ""));
        }
        
        JSONObject planogram = data.optJSONObject("planogram");
        if (planogram != null) localDataManager.putString("planogramName", planogram.optString("name", ""));

        Gson gson = new Gson();
        VendingDatabase db = new VendingDatabase(context);
        JSONArray bannersArray = data.optJSONArray("banners");
        if (bannersArray != null) {
            Type bannerType = new TypeToken<List<String>>() {}.getType();
            List<String> bannerUrls = gson.fromJson(bannersArray.toString(), bannerType);
            db.clearBanners();
            if (bannerUrls != null && !bannerUrls.isEmpty()) db.bulkInsertBanners(bannerUrls);
        }

        JSONArray adsArray = data.optJSONArray("advertisements");
        if (adsArray != null) {
            Type adType = new TypeToken<List<AdvertisementModel>>() {}.getType();
            List<AdvertisementModel> ads = gson.fromJson(adsArray.toString(), adType);
            if (ads != null && !ads.isEmpty()) {
                db.deleteAllAdvertisements();
                db.bulkInsertAdvertisement(ads);
            }
        }

        JSONArray paymentMethods = data.optJSONArray("paymentMethods");
        if (paymentMethods != null && paymentMethods.length() > 0) {
            JSONObject firstMethod = paymentMethods.optJSONObject(0);
            if (firstMethod != null) localDataManager.putString("paymentMethodId", firstMethod.optString("id", ""));
        }
    }

    private String getErrorMessage(NetworkResponse networkResponse) {
        try {
            if (networkResponse.data == null) return CommonUtils.getErrorMessageForStatusCode(networkResponse.statusCode);
            String responseBody = new String(networkResponse.data, StandardCharsets.UTF_8);
            JSONObject errorObject = new JSONObject(responseBody);
            return errorObject.optString("message", CommonUtils.getErrorMessageForStatusCode(networkResponse.statusCode));
        } catch (Exception e) {
            return CommonUtils.getErrorMessageForStatusCode(networkResponse.statusCode);
        }
    }

    private void notifyError(String msg) {
        AppExecutors.getInstance().mainThread().execute(() -> {
            if (onConfigListener != null) onConfigListener.onConfigError(msg);
        });
    }

    private void notifyUnexpectedResponse() {
        notifyError(context.getString(R.string.unexpected_response));
    }

    public interface OnConfigListener {
        void onConfigSuccess();
        void onConfigError(String errorMsg);
    }
}
