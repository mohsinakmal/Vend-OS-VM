package com.linkitsoft.vend_di_gent.Helper;

import static com.linkitsoft.vend_di_gent.Activities.MainActivity.navController;

import androidx.navigation.NavOptions;

import com.linkitsoft.vend_di_gent.R;

public class OpenFragment {


    public static void moveToProducts(boolean isConfig) {

        NavOptions navOptions = new NavOptions.Builder()
                //.setEnterAnim(R.anim.slide_from_right_to_left)
                .setPopEnterAnim(R.anim.slide_from_left_to_right)
                .build();
        if (isConfig){
            navController.navigate(R.id.configFragment, null, navOptions);
        }else {
            navController.navigate(R.id.productsFragment, null, navOptions);
        }
    }
}
