package com.informatika.myexpensetracker;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ExpenseStorage {

    private static final String PREF_NAME = "expenses_prefs";
    private static final String KEY_EXPENSE_LIST = "expenses_json";

    private SharedPreferences prefs;
    private Gson gson;

    public ExpenseStorage(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public ArrayList<Expense> loadExpenses() {
        String json = prefs.getString(KEY_EXPENSE_LIST, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<Expense>>() {}.getType();
        ArrayList<Expense> list = gson.fromJson(json, type);
        if (list == null) {
            list = new ArrayList<>();
        }
        return list;
    }

    public void saveExpenses(List<Expense> list) {
        String json = gson.toJson(list);
        prefs.edit().putString(KEY_EXPENSE_LIST, json).apply();
    }
}
