package com.saveetha.p2p;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Map;

public class HostelActivity extends AppCompatActivity {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private StudentDataDbHelper db;
    private Map<Integer, StudentDataDbHelper.MessDayMenu> menus;
    private int selectedDay;

    private EditText blockEdit;
    private EditText roomEdit;
    private EditText wardenPhoneEdit;
    private EditText breakfastEdit;
    private EditText lunchEdit;
    private EditText snacksEdit;
    private EditText dinnerEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsHelper.enableEdgeToEdgeDarkStatusBar(this);
        setContentView(R.layout.activity_hostel);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Hostel Guide & Mess Menu");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        InsetsHelper.applyTopBarAndContentInsets(toolbar, findViewById(R.id.contentScroll), true);

        db = new StudentDataDbHelper(this);
        menus = db.getAllMessMenus();
        selectedDay = StudentDataDbHelper.todayDayOfWeek();

        blockEdit = findViewById(R.id.hostelBlockEdit);
        roomEdit = findViewById(R.id.hostelRoomEdit);
        wardenPhoneEdit = findViewById(R.id.wardenPhoneEdit);
        breakfastEdit = findViewById(R.id.messBreakfastEdit);
        lunchEdit = findViewById(R.id.messLunchEdit);
        snacksEdit = findViewById(R.id.messSnacksEdit);
        dinnerEdit = findViewById(R.id.messDinnerEdit);

        blockEdit.setText(StudentPrefs.getHostelBlock(this));
        roomEdit.setText(StudentPrefs.getHostelRoom(this));
        wardenPhoneEdit.setText(StudentPrefs.getWardenPhone(this));

        MaterialButton saveHostelBtn = findViewById(R.id.saveHostelInfoButton);
        MaterialButton callWardenBtn = findViewById(R.id.callWardenButton);
        MaterialButton reportIssueBtn = findViewById(R.id.reportIssueButton);
        MaterialButton callCollegeBtn = findViewById(R.id.callCollegeHelpButton);
        MaterialButton saveMessBtn = findViewById(R.id.saveMessMenuButton);

        saveHostelBtn.setOnClickListener(v -> {
            StudentPrefs.setHostelDetails(
                    this,
                    blockEdit.getText().toString(),
                    roomEdit.getText().toString(),
                    wardenPhoneEdit.getText().toString()
            );
            Toast.makeText(this, "Hostel details saved locally", Toast.LENGTH_SHORT).show();
        });

        callWardenBtn.setOnClickListener(v -> {
            String phone = wardenPhoneEdit.getText().toString().trim();
            if (phone.isEmpty()) {
                Toast.makeText(this, "Enter and save your warden phone number first", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone)));
        });

        AppConfig config = AppConfig.load(this);
        AppConfig.CardItem phoneCard = config.findCardById("phone");
        String collegePhone = (phoneCard != null && !phoneCard.phone.isEmpty())
                ? phoneCard.phone
                : "+91 89399 02737";

        callCollegeBtn.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + collegePhone))));

        reportIssueBtn.setOnClickListener(v -> {
            String block = blockEdit.getText().toString().trim();
            String room = roomEdit.getText().toString().trim();
            String subject = "Hostel Maintenance Request"
                    + (!block.isEmpty() || !room.isEmpty() ? " - Block " + block + " Room " + room : "");
            String body = "Hello Warden/Maintenance Team,\n\n"
                    + "Block: " + block + "\n"
                    + "Room No.: " + room + "\n"
                    + "Issue Details: \n\n"
                    + "Thank you.";
            Intent email = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            email.putExtra(Intent.EXTRA_SUBJECT, subject);
            email.putExtra(Intent.EXTRA_TEXT, body);
            startActivity(Intent.createChooser(email, "Draft maintenance email"));
        });

        ChipGroup dayGroup = findViewById(R.id.messDayChipGroup);
        for (int i = 0; i < DAYS.length; i++) {
            final int dayValue = i + 1;
            Chip chip = new Chip(this);
            chip.setText(DAYS[i]);
            chip.setCheckable(true);
            chip.setChecked(dayValue == selectedDay);
            chip.setOnClickListener(v -> {
                selectedDay = dayValue;
                loadMenuForDay();
            });
            dayGroup.addView(chip);
        }

        saveMessBtn.setOnClickListener(v -> {
            StudentDataDbHelper.MessDayMenu menu = new StudentDataDbHelper.MessDayMenu(
                    selectedDay,
                    breakfastEdit.getText().toString().trim(),
                    lunchEdit.getText().toString().trim(),
                    snacksEdit.getText().toString().trim(),
                    dinnerEdit.getText().toString().trim()
            );
            db.saveMessDayMenu(menu);
            menus.put(selectedDay, menu);
            Toast.makeText(this, DAYS[selectedDay - 1] + " menu saved", Toast.LENGTH_SHORT).show();
        });

        loadMenuForDay();
    }

    private void loadMenuForDay() {
        StudentDataDbHelper.MessDayMenu menu = menus.get(selectedDay);
        if (menu != null) {
            breakfastEdit.setText(menu.breakfast);
            lunchEdit.setText(menu.lunch);
            snacksEdit.setText(menu.snacks);
            dinnerEdit.setText(menu.dinner);
        } else {
            breakfastEdit.setText("");
            lunchEdit.setText("");
            snacksEdit.setText("");
            dinnerEdit.setText("");
        }
    }

    @Override
    protected void onDestroy() {
        if (db != null) db.close();
        super.onDestroy();
    }
}
