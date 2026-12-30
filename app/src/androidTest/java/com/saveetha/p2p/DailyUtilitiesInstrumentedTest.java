package com.saveetha.p2p;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DailyUtilitiesInstrumentedTest {

    private Context context;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase("student_utility.db");
    }

    @After
    public void tearDown() {
        context.deleteDatabase("student_utility.db");
    }

    @Test
    public void appConfigAndDrawablesAreValidOnDevice() {
        AppConfig config = AppConfig.loadBundled(context);
        assertFalse(config.cards.isEmpty());
        for (AppConfig.CardItem card : config.cards) {
            assertFalse("Card name missing for " + card.id, card.name.isEmpty());
            assertTrue("Fallback drawable should be nonzero",
                    CardGridAdapter.resolveDrawable(context, card.icon) != 0);
        }
    }

    @Test
    public void studentDataDbCrudWorksEndToEnd() {
        try (StudentDataDbHelper db = new StudentDataDbHelper(context)) {
            // CGPA Semesters
            long s1 = db.insertSemester("Sem 1", 8.5, 20);
            long s2 = db.insertSemester("Sem 2", 9.0, 20);
            assertTrue(s1 > 0 && s2 > 0);
            assertEquals(8.75, CgpaCalculator.calculateCgpa(db.getAllSemesters()).score, 0.001);
            assertTrue(db.updateSemester(s1, "Sem 1", 9.0, 20));
            assertEquals(9.0, CgpaCalculator.calculateCgpa(db.getAllSemesters()).score, 0.001);
            db.deleteSemester(s2);
            assertEquals(1, db.getAllSemesters().size());

            // Attendance
            long a1 = db.insertAttendanceSubject("OS", 18, 20, 75);
            assertTrue(a1 > 0);
            assertNotNull(db.getAttendanceByName("os"));
            assertTrue(db.updateAttendanceCounts(a1, 19, 21));
            assertEquals(19, db.getAllAttendanceSubjects().get(0).attended);
            db.deleteAttendanceSubject(a1);
            assertTrue(db.getAllAttendanceSubjects().isEmpty());

            // Timetable
            long t1 = db.insertTimetableSlot(1, "DBMS", "A102", "Dr. K", 9 * 60, 10 * 60);
            assertTrue(t1 > 0);
            assertEquals(1, db.getTimetableForDay(1).size());
            assertTrue(db.updateTimetableSlot(t1, 1, "DBMS Lab", "Lab 2", "Dr. K", 10 * 60, 12 * 60));
            assertEquals("DBMS Lab", db.getTimetableForDay(1).get(0).subject);
            db.deleteTimetableSlot(t1);
            assertTrue(db.getTimetableForDay(1).isEmpty());

            // Reminders
            long future = System.currentTimeMillis() + 3_600_000L;
            long r1 = db.insertReminder("SEB Slot", "Slot Booking", "Be ready", "https://saveetha.ac.in/", future);
            assertTrue(r1 > 0);
            assertNotNull(db.getNextUpcomingReminder());
            assertTrue(db.setReminderDone(r1, true));
            assertNull(db.getNextUpcomingReminder());
            db.deleteReminder(r1);
            assertTrue(db.getAllReminders().isEmpty());

            // Bus Routes
            long b1 = db.insertBusRoute("R-10", "Tambaram - SEC", "Tambaram, Guindy", "6:45 AM");
            assertTrue(b1 > 0);
            assertEquals(1, db.getAllBusRoutes().size());
            db.deleteBusRoute(b1);
            assertTrue(db.getAllBusRoutes().isEmpty());

            // Hostel Mess Menu
            db.saveMessDayMenu(new StudentDataDbHelper.MessDayMenu(1, "Idli", "Rice", "Tea", "Chapathi"));
            Map<Integer, StudentDataDbHelper.MessDayMenu> menus = db.getAllMessMenus();
            assertEquals("Idli", menus.get(1).breakfast);
            assertEquals("Chapathi", menus.get(1).dinner);
        }
    }

    @Test
    public void notesDbUpgradeFromV2PreservesExistingRows() {
        String dbName = "notes.db";
        context.deleteDatabase(dbName);

        // Simulate legacy v2 notes table
        SQLiteDatabase legacy = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null);
        legacy.execSQL("CREATE TABLE notes (_id INTEGER PRIMARY KEY AUTOINCREMENT, heading TEXT, details TEXT, created_date INTEGER);");
        ContentValues cv = new ContentValues();
        cv.put("heading", "Legacy Note");
        cv.put("details", "Must survive v12 upgrade");
        cv.put("created_date", 1700000000000L);
        legacy.insert("notes", null, cv);
        legacy.setVersion(2);
        legacy.close();

        try (DatabaseHelper upgraded = new DatabaseHelper(context)) {
            List<Note> notes = upgraded.getAllNotes();
            assertEquals(1, notes.size());
            assertEquals("Legacy Note", notes.get(0).getHeading());
            assertEquals("Must survive v12 upgrade", notes.get(0).getDetails());
            assertEquals("General", notes.get(0).getSubject());
            assertFalse(notes.get(0).isPinned());

            // Verify new columns work
            assertTrue(upgraded.setNotePinned(notes.get(0).getId(), true));
            assertTrue(upgraded.getNoteById(notes.get(0).getId()).isPinned());
        } finally {
            context.deleteDatabase(dbName);
        }
    }

    @Test
    public void codingDbUpgradeFromV2PreservesExistingProfiles() {
        String dbName = "CodingProfiles.db";
        context.deleteDatabase(dbName);

        SQLiteDatabase legacy = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null);
        legacy.execSQL("CREATE TABLE profiles (id INTEGER PRIMARY KEY AUTOINCREMENT, platform TEXT, username TEXT, profile_data TEXT);");
        ContentValues cv = new ContentValues();
        cv.put("platform", "GitHub");
        cv.put("username", "octocat");
        cv.put("profile_data", "{\"public_repos\":8}");
        legacy.insert("profiles", null, cv);
        legacy.setVersion(2);
        legacy.close();

        try (DatabaseHandler upgraded = new DatabaseHandler(context)) {
            List<DatabaseHandler.SavedProfile> profiles = upgraded.getAllProfiles();
            assertEquals(1, profiles.size());
            assertEquals("octocat", profiles.get(0).username);
        } finally {
            context.deleteDatabase(dbName);
        }
    }

    @Test
    public void allNewAndUpdatedActivitiesLaunchWithoutCrashing() {
        StudentPrefs.setOnboardingDone(context, true);
        launchAndCheck(dash.class);
        launchAndCheck(AttendanceActivity.class);
        launchAndCheck(TimetableActivity.class);
        launchAndCheck(RemindersActivity.class);
        launchAndCheck(manualcalculation.class);
        launchAndCheck(webviewnotes.class);
        launchAndCheck(NoteDetailActivity.class);
        launchAndCheck(Coding.class);
        launchAndCheck(BusActivity.class);
        launchAndCheck(HostelActivity.class);
    }

    private <T extends android.app.Activity> void launchAndCheck(Class<T> cls) {
        try (ActivityScenario<T> scenario = ActivityScenario.launch(cls)) {
            assertNotNull(scenario);
        }
    }
}
