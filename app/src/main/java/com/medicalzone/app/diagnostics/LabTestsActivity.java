package com.medicalzone.app.diagnostics;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.medicalzone.app.BaseActivity;
import com.medicalzone.app.R;
import com.medicalzone.app.adapters.LabTestAdapter;
import com.medicalzone.app.database.LabManager;
import com.medicalzone.app.models.LabTest;
import com.medicalzone.app.utils.Constants;
import com.medicalzone.app.utils.UiUtils;

import java.util.List;

/** Searchable list of diagnostic tests. */
public class LabTestsActivity extends BaseActivity {
    private LabManager labs;
    private LabTestAdapter adapter;
    private RecyclerView recycler;
    private TextView caption;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_list);
        setupToolbar("Lab tests");
        labs = new LabManager(this);

        caption = findViewById(R.id.tvListCaption);
        recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new LabTestAdapter(t -> {
            Intent i = new Intent(this, LabTestDetailsActivity.class);
            i.putExtra(Constants.EXTRA_ID, t.id);
            startActivity(i);
        });
        recycler.setAdapter(adapter);
        UiUtils.setupEmpty(findViewById(R.id.emptyState), R.drawable.ic_flask, "No tests found",
                "Try searching by test name, like CBC or Lipid.");

        EditText search = findViewById(R.id.tilSearchInput);
        search.setHint("Search tests, e.g. CBC");
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { refresh(s.toString()); }
        });
        refresh("");
    }

    private void refresh(String query) {
        List<LabTest> list = labs.getTests(query);
        adapter.submit(list);
        caption.setText(list.size() + " tests · sample collected at home");
        UiUtils.toggleEmpty(findViewById(R.id.emptyState), recycler, list.isEmpty());
    }
}
