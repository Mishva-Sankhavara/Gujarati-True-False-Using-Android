package com.example.gujaratiturefalse.utils;

import com.example.gujaratiturefalse.R;
import com.example.gujaratiturefalse.model.HomeCategory;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    public List<HomeCategory> getCategories() {
        List<HomeCategory> list = new ArrayList<>();

        list.add(new HomeCategory("આપણી દુનિયા", R.drawable.ic_world2));
        list.add(new HomeCategory("પ્રાણીઓ", R.drawable.ic_animal2));
        list.add(new HomeCategory("ઇતિહાસ", R.drawable.ic_history2));
        list.add(new HomeCategory("ધ્વજ", R.drawable.ic_flag2));
        list.add(new HomeCategory("રમતગમત", R.drawable.ic_sports2));
        list.add(new HomeCategory("રાજધાનીઓ", R.drawable.ic_capital2));
        list.add(new HomeCategory("વિજ્ઞાન", R.drawable.ic_science2));
        list.add(new HomeCategory("કલા", R.drawable.ic_art2));
        list.add(new HomeCategory("દેશો", R.drawable.ic_country2));

        return list;
    }
}
