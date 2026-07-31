package com.linkitsoft.vend_di_gent.Helper;

import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;

import com.linkitsoft.vend_di_gent.R;

public class NavigateHelper {

    public static void navigateToHomeScreen(@NonNull NavController navController) {
        NavOptions navOptions = new NavOptions.Builder()
                .setPopUpTo(navController.getGraph().getStartDestination(), true)
                .build();

        navController.navigate(R.id.homeFragment, null, navOptions);
    }
}
