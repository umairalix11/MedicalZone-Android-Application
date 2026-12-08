package com.example.medicalzone;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.SearchView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class LabTestsActivity extends AppCompatActivity {

    private LabTestManager labTestManager;
    private LabTestAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lab_tests);

        labTestManager = new LabTestManager(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewLabTests);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Cursor cursor = labTestManager.getAllTests();
        adapter = new LabTestAdapter(this, cursor);
        recyclerView.setAdapter(adapter);

        SearchView searchView = findViewById(R.id.searchViewLabTests);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterTests(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterTests(newText);
                return true;
            }
        });
    }

    private void filterTests(String query) {
        SQLiteDatabase db = labTestManager.getReadableDatabase();
        Cursor cursor;
        if (query == null || query.trim().isEmpty()) {
            cursor = labTestManager.getAllTests();
        } else {
            cursor = db.query(LabTestManager.TABLE_TESTS, null,
                    LabTestManager.COLUMN_NAME + " LIKE ?",
                    new String[]{"%" + query.trim() + "%"}, null, null, null);
        }
        adapter.swapCursor(cursor);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && labTestManager != null) {
            adapter.swapCursor(labTestManager.getAllTests());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (labTestManager != null) {
            labTestManager.close();
        }
    }
}
