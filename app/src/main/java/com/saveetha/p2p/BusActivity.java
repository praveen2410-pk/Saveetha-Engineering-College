package com.saveetha.p2p;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BusActivity extends AppCompatActivity {

    private StudentDataDbHelper db;
    private LinearLayout container;
    private TextView emptyText;
    private EditText searchEdit;
    private List<StudentDataDbHelper.BusRoute> allRoutes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_bus);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bus Routes & Timings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        FloatingActionButton addFab = findViewById(R.id.addBusRouteFab);
        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentContainer), false);
        InsetsHelper.applyMarginInsets(addFab, false);

        db = new StudentDataDbHelper(this);
        container = findViewById(R.id.busRoutesContainer);
        emptyText = findViewById(R.id.emptyBusText);
        searchEdit = findViewById(R.id.searchBusEdit);

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                renderFiltered();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        addFab.setOnClickListener(v -> showAddOrEditDialog(null));
        reload();
    }

    private void reload() {
        allRoutes = db.getAllBusRoutes();
        renderFiltered();
    }

    private void renderFiltered() {
        String query = searchEdit.getText().toString().trim().toLowerCase(Locale.ROOT);
        String pinnedId = StudentPrefs.getPinnedBusRoute(this);

        List<StudentDataDbHelper.BusRoute> pinned = new ArrayList<>();
        List<StudentDataDbHelper.BusRoute> others = new ArrayList<>();

        for (StudentDataDbHelper.BusRoute route : allRoutes) {
            boolean matches = query.isEmpty()
                    || route.routeNumber.toLowerCase(Locale.ROOT).contains(query)
                    || route.routeName.toLowerCase(Locale.ROOT).contains(query)
                    || route.stops.toLowerCase(Locale.ROOT).contains(query);
            if (!matches) continue;
            if (String.valueOf(route.id).equals(pinnedId)) {
                pinned.add(route);
            } else {
                others.add(route);
            }
        }

        List<StudentDataDbHelper.BusRoute> ordered = new ArrayList<>();
        ordered.addAll(pinned);
        ordered.addAll(others);

        container.removeAllViews();
        emptyText.setVisibility(ordered.isEmpty() ? View.VISIBLE : View.GONE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (StudentDataDbHelper.BusRoute route : ordered) {
            boolean isPinned = String.valueOf(route.id).equals(pinnedId);
            View item = inflater.inflate(R.layout.item_bus_route, container, false);
            MaterialCardView card = item.findViewById(R.id.busCard);
            TextView numBadge = item.findViewById(R.id.busNumberBadge);
            TextView pinnedBadge = item.findViewById(R.id.busPinnedBadge);
            TextView timeText = item.findViewById(R.id.busTimeText);
            TextView nameText = item.findViewById(R.id.busNameText);
            TextView stopsText = item.findViewById(R.id.busStopsText);
            MaterialButton pinBtn = item.findViewById(R.id.busPinButton);
            MaterialButton shareBtn = item.findViewById(R.id.busShareButton);
            MaterialButton editBtn = item.findViewById(R.id.busEditButton);

            numBadge.setText(route.routeNumber);
            pinnedBadge.setVisibility(isPinned ? View.VISIBLE : View.GONE);
            timeText.setText(route.pickupTime.isEmpty() ? "Add time" : route.pickupTime);
            nameText.setText(route.routeName);
            stopsText.setText(route.stops.isEmpty() ? "No boarding stops added yet." : "Stops: " + route.stops);

            if (isPinned) {
                card.setStrokeColor(ContextCompat.getColor(this, R.color.status_safe));
                card.setStrokeWidth(3);
                pinBtn.setText("Unpin");
            } else {
                card.setStrokeWidth(0);
                pinBtn.setText("Pin as My Bus");
            }

            pinBtn.setOnClickListener(v -> {
                StudentPrefs.setPinnedBusRoute(this, isPinned ? "" : String.valueOf(route.id));
                renderFiltered();
            });
            shareBtn.setOnClickListener(v -> {
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT,
                        "Bus " + route.routeNumber + " — " + route.routeName
                                + (route.pickupTime.isEmpty() ? "" : "\nPickup: " + route.pickupTime)
                                + (route.stops.isEmpty() ? "" : "\nStops: " + route.stops));
                startActivity(Intent.createChooser(share, "Share bus route"));
            });
            editBtn.setOnClickListener(v -> showAddOrEditDialog(route));

            container.addView(item);
        }
    }

    private void showAddOrEditDialog(StudentDataDbHelper.BusRoute existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_bus_route, null);
        EditText noInput = view.findViewById(R.id.dialogBusNo);
        EditText nameInput = view.findViewById(R.id.dialogBusName);
        EditText timeInput = view.findViewById(R.id.dialogBusTime);
        EditText stopsInput = view.findViewById(R.id.dialogBusStops);

        if (existing != null) {
            noInput.setText(existing.routeNumber);
            nameInput.setText(existing.routeName);
            timeInput.setText(existing.pickupTime);
            stopsInput.setText(existing.stops);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Bus Route" : "Edit Bus Route")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    String num = noInput.getText().toString().trim();
                    String name = nameInput.getText().toString().trim();
                    if (num.isEmpty() || name.isEmpty()) {
                        Toast.makeText(this, "Enter route number and name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        db.insertBusRoute(num, name, stopsInput.getText().toString(), timeInput.getText().toString());
                    } else {
                        db.updateBusRoute(existing.id, num, name, stopsInput.getText().toString(), timeInput.getText().toString());
                    }
                    reload();
                })
                .setNegativeButton("Cancel", null);

        if (existing != null) {
            builder.setNeutralButton("Delete", (d, w) -> {
                if (String.valueOf(existing.id).equals(StudentPrefs.getPinnedBusRoute(this))) {
                    StudentPrefs.setPinnedBusRoute(this, "");
                }
                db.deleteBusRoute(existing.id);
                reload();
            });
        }
        builder.show();
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
