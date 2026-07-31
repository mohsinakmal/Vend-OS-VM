package com.linkitsoft.vend_di_gent.Activities;

import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.Navigation;

import com.linkitsoft.vend_di_gent.Helper.ConnectivityHelper;
import com.linkitsoft.vend_di_gent.R;
import com.linkitsoft.vend_di_gent.databinding.ActivityMainBinding;

public class MainActivity extends BaseActivity {
    public static NavController navController;
    ActivityMainBinding binding;
    private ConnectivityHelper connectivityHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_home_page);
        navController.addOnDestinationChangedListener(new NavController.OnDestinationChangedListener() {
            @Override
            public void onDestinationChanged(@NonNull NavController navController, @NonNull NavDestination navDestination, @Nullable Bundle bundle) {
                Log.d("MyApp", navDestination.getLabel().toString());
                String label = navDestination.getLabel().toString();
            }
        });

        connectivityHelper = new ConnectivityHelper(this);
        connectivityHelper.registerNetworkCallback();
    }

    @Override
    protected void onDestroy() {
        if (connectivityHelper != null) {
            connectivityHelper.unregisterNetworkCallback();
        }
        super.onDestroy();
    }
}