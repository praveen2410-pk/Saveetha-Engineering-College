package com.saveetha.p2p;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Local SQLite database for daily student utilities (no login or cloud required).
 * Stores CGPA semesters, attendance subjects, timetable entries, reminders, custom bus routes, and hostel mess menu.
 */
public class StudentDataDbHelper extends SQLiteOpenHelper {

    private static final String TAG = "StudentDataDbHelper";
    private static final String DATABASE_NAME = "student_utility.db";
    private static final int DATABASE_VERSION = 1;

    // CGPA Semesters
    public static final String TABLE_SEMESTERS = "cgpa_semesters";
    // Attendance Subjects
    public static final String TABLE_ATTENDANCE = "attendance_subjects";
    // Timetable Entries
    public static final String TABLE_TIMETABLE = "timetable_slots";
    // Reminders
    public static final String TABLE_REMINDERS = "reminders";
    // Custom / saved bus routes
    public static final String TABLE_BUS_ROUTES = "bus_routes";
    // Hostel day-wise mess menu
    public static final String TABLE_MESS_MENU = "mess_menu";

    public static final class AttendanceSubject {
        public final long id;
        public final String name;
        public final int attended;
        public final int total;
        public final int targetPercent;

        public AttendanceSubject(long id, String name, int attended, int total, int targetPercent) {
            this.id = id;
            this.name = name;
            this.attended = attended;
            this.total = total;
            this.targetPercent = targetPercent;
        }
    }

    public static final class TimetableSlot {
        public final long id;
        public final int dayOfWeek; // 1 = Mon .. 7 = Sun (Calendar normalized)
        public final String subject;
        public final String room;
        public final String faculty;
        public final int startMinutes; // minutes since midnight
        public final int endMinutes;

        public TimetableSlot(
                long id,
                int dayOfWeek,
                String subject,
                String room,
                String faculty,
                int startMinutes,
                int endMinutes
        ) {
            this.id = id;
            this.dayOfWeek = dayOfWeek;
            this.subject = subject != null ? subject : "";
            this.room = room != null ? room : "";
            this.faculty = faculty != null ? faculty : "";
            this.startMinutes = startMinutes;
            this.endMinutes = endMinutes;
        }
    }

    public static final class ReminderItem {
        public final long id;
        public final String title;
        public final String category;
        public final String notes;
        public final String linkUrl;
        public final long triggerAtMillis;
        public final boolean done;

        public ReminderItem(
                long id,
                String title,
                String category,
                String notes,
                String linkUrl,
                long triggerAtMillis,
                boolean done
        ) {
            this.id = id;
            this.title = title != null ? title : "";
            this.category = category != null ? category : "Exam";
            this.notes = notes != null ? notes : "";
            this.linkUrl = linkUrl != null ? linkUrl : "";
            this.triggerAtMillis = triggerAtMillis;
            this.done = done;
        }
    }

    public static final class BusRoute {
        public final long id;
        public final String routeNumber;
        public final String routeName;
        public final String stops;
        public final String pickupTime;

        public BusRoute(long id, String routeNumber, String routeName, String stops, String pickupTime) {
            this.id = id;
            this.routeNumber = routeNumber != null ? routeNumber : "";
            this.routeName = routeName != null ? routeName : "";
            this.stops = stops != null ? stops : "";
            this.pickupTime = pickupTime != null ? pickupTime : "";
        }
    }

    public static final class MessDayMenu {
        public final int dayOfWeek; // 1 = Mon .. 7 = Sun
        public final String breakfast;
        public final String lunch;
        public final String snacks;
        public final String dinner;

        public MessDayMenu(int dayOfWeek, String breakfast, String lunch, String snacks, String dinner) {
            this.dayOfWeek = dayOfWeek;
            this.breakfast = breakfast != null ? breakfast : "";
            this.lunch = lunch != null ? lunch : "";
            this.snacks = snacks != null ? snacks : "";
            this.dinner = dinner != null ? dinner : "";
        }
    }

    public StudentDataDbHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SEMESTERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "gpa REAL NOT NULL, " +
                "credits INTEGER NOT NULL, " +
                "created_at INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ATTENDANCE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "attended INTEGER NOT NULL DEFAULT 0, " +
                "total INTEGER NOT NULL DEFAULT 0, " +
                "target_percent INTEGER NOT NULL DEFAULT 75)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_TIMETABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "day_of_week INTEGER NOT NULL, " +
                "subject TEXT NOT NULL, " +
                "room TEXT DEFAULT '', " +
                "faculty TEXT DEFAULT '', " +
                "start_minutes INTEGER NOT NULL, " +
                "end_minutes INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_REMINDERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "category TEXT DEFAULT 'Exam', " +
                "notes TEXT DEFAULT '', " +
                "link_url TEXT DEFAULT '', " +
                "trigger_at INTEGER NOT NULL, " +
                "done INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_BUS_ROUTES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "route_number TEXT NOT NULL, " +
                "route_name TEXT NOT NULL, " +
                "stops TEXT DEFAULT '', " +
                "pickup_time TEXT DEFAULT '')");

        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_MESS_MENU + " (" +
                "day_of_week INTEGER PRIMARY KEY, " +
                "breakfast TEXT DEFAULT '', " +
                "lunch TEXT DEFAULT '', " +
                "snacks TEXT DEFAULT '', " +
                "dinner TEXT DEFAULT '')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onCreate(db);
    }

    // ---- CGPA Semesters ----

    public long insertSemester(String name, double gpa, int credits) {
        ContentValues cv = new ContentValues();
        cv.put("name", name != null && !name.trim().isEmpty() ? name.trim() : "Semester");
        cv.put("gpa", Math.max(0.0, Math.min(10.0, gpa)));
        cv.put("credits", Math.max(1, credits));
        cv.put("created_at", System.currentTimeMillis());
        try {
            return getWritableDatabase().insert(TABLE_SEMESTERS, null, cv);
        } catch (SQLException e) {
            Log.e(TAG, "insertSemester failed", e);
            return -1;
        }
    }

    public boolean updateSemester(long id, String name, double gpa, int credits) {
        ContentValues cv = new ContentValues();
        cv.put("name", name != null && !name.trim().isEmpty() ? name.trim() : "Semester");
        cv.put("gpa", Math.max(0.0, Math.min(10.0, gpa)));
        cv.put("credits", Math.max(1, credits));
        try {
            return getWritableDatabase().update(
                    TABLE_SEMESTERS, cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLException e) {
            Log.e(TAG, "updateSemester failed", e);
            return false;
        }
    }

    public void deleteSemester(long id) {
        try {
            getWritableDatabase().delete(TABLE_SEMESTERS, "id = ?", new String[]{String.valueOf(id)});
        } catch (SQLException e) {
            Log.e(TAG, "deleteSemester failed", e);
        }
    }

    public List<CgpaCalculator.SemesterEntry> getAllSemesters() {
        List<CgpaCalculator.SemesterEntry> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE_SEMESTERS,
                new String[]{"id", "name", "gpa", "credits"},
                null, null, null, null,
                "id ASC"
        )) {
            while (c.moveToNext()) {
                list.add(new CgpaCalculator.SemesterEntry(
                        c.getLong(0), c.getString(1), c.getDouble(2), c.getInt(3)));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAllSemesters failed", e);
        }
        return list;
    }

    // ---- Attendance ----

    public long insertAttendanceSubject(String name, int attended, int total, int targetPercent) {
        int safeTotal = Math.max(0, total);
        int safeAttended = Math.max(0, Math.min(attended, safeTotal));
        int safeTarget = Math.max(50, Math.min(100, targetPercent));
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("attended", safeAttended);
        cv.put("total", safeTotal);
        cv.put("target_percent", safeTarget);
        try {
            return getWritableDatabase().insert(TABLE_ATTENDANCE, null, cv);
        } catch (SQLException e) {
            Log.e(TAG, "insertAttendanceSubject failed", e);
            return -1;
        }
    }

    public boolean updateAttendanceSubject(long id, String name, int attended, int total, int targetPercent) {
        int safeTotal = Math.max(0, total);
        int safeAttended = Math.max(0, Math.min(attended, safeTotal));
        int safeTarget = Math.max(50, Math.min(100, targetPercent));
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("attended", safeAttended);
        cv.put("total", safeTotal);
        cv.put("target_percent", safeTarget);
        try {
            return getWritableDatabase().update(
                    TABLE_ATTENDANCE, cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLException e) {
            Log.e(TAG, "updateAttendanceSubject failed", e);
            return false;
        }
    }

    public boolean updateAttendanceCounts(long id, int attended, int total) {
        int safeTotal = Math.max(0, total);
        int safeAttended = Math.max(0, Math.min(attended, safeTotal));
        ContentValues cv = new ContentValues();
        cv.put("attended", safeAttended);
        cv.put("total", safeTotal);
        try {
            return getWritableDatabase().update(
                    TABLE_ATTENDANCE, cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLException e) {
            Log.e(TAG, "updateAttendanceCounts failed", e);
            return false;
        }
    }

    public void deleteAttendanceSubject(long id) {
        try {
            getWritableDatabase().delete(TABLE_ATTENDANCE, "id = ?", new String[]{String.valueOf(id)});
        } catch (SQLException e) {
            Log.e(TAG, "deleteAttendanceSubject failed", e);
        }
    }

    public List<AttendanceSubject> getAllAttendanceSubjects() {
        List<AttendanceSubject> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE_ATTENDANCE,
                new String[]{"id", "name", "attended", "total", "target_percent"},
                null, null, null, null,
                "name COLLATE NOCASE ASC"
        )) {
            while (c.moveToNext()) {
                list.add(new AttendanceSubject(
                        c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3), c.getInt(4)));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAllAttendanceSubjects failed", e);
        }
        return list;
    }

    public AttendanceSubject getAttendanceByName(String subjectName) {
        if (subjectName == null || subjectName.trim().isEmpty()) return null;
        try (Cursor c = getReadableDatabase().query(
                TABLE_ATTENDANCE,
                new String[]{"id", "name", "attended", "total", "target_percent"},
                "name = ? COLLATE NOCASE",
                new String[]{subjectName.trim()},
                null, null, null
        )) {
            if (c.moveToFirst()) {
                return new AttendanceSubject(
                        c.getLong(0), c.getString(1), c.getInt(2), c.getInt(3), c.getInt(4));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAttendanceByName failed", e);
        }
        return null;
    }

    // ---- Timetable ----

    public static int todayDayOfWeek() {
        int calDay = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        // Calendar.MONDAY = 2 .. SATURDAY = 7, SUNDAY = 1 -> normalize to Mon=1 .. Sun=7
        return calDay == Calendar.SUNDAY ? 7 : calDay - 1;
    }

    public static int currentMinutesOfDay() {
        Calendar cal = Calendar.getInstance();
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
    }

    public long insertTimetableSlot(
            int dayOfWeek, String subject, String room, String faculty, int startMinutes, int endMinutes
    ) {
        ContentValues cv = new ContentValues();
        cv.put("day_of_week", Math.max(1, Math.min(7, dayOfWeek)));
        cv.put("subject", subject.trim());
        cv.put("room", room != null ? room.trim() : "");
        cv.put("faculty", faculty != null ? faculty.trim() : "");
        cv.put("start_minutes", startMinutes);
        cv.put("end_minutes", endMinutes);
        try {
            return getWritableDatabase().insert(TABLE_TIMETABLE, null, cv);
        } catch (SQLException e) {
            Log.e(TAG, "insertTimetableSlot failed", e);
            return -1;
        }
    }

    public boolean updateTimetableSlot(
            long id, int dayOfWeek, String subject, String room, String faculty, int startMinutes, int endMinutes
    ) {
        ContentValues cv = new ContentValues();
        cv.put("day_of_week", Math.max(1, Math.min(7, dayOfWeek)));
        cv.put("subject", subject.trim());
        cv.put("room", room != null ? room.trim() : "");
        cv.put("faculty", faculty != null ? faculty.trim() : "");
        cv.put("start_minutes", startMinutes);
        cv.put("end_minutes", endMinutes);
        try {
            return getWritableDatabase().update(
                    TABLE_TIMETABLE, cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLException e) {
            Log.e(TAG, "updateTimetableSlot failed", e);
            return false;
        }
    }

    public void deleteTimetableSlot(long id) {
        try {
            getWritableDatabase().delete(TABLE_TIMETABLE, "id = ?", new String[]{String.valueOf(id)});
        } catch (SQLException e) {
            Log.e(TAG, "deleteTimetableSlot failed", e);
        }
    }

    public List<TimetableSlot> getTimetableForDay(int dayOfWeek) {
        List<TimetableSlot> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE_TIMETABLE,
                new String[]{"id", "day_of_week", "subject", "room", "faculty", "start_minutes", "end_minutes"},
                "day_of_week = ?",
                new String[]{String.valueOf(dayOfWeek)},
                null, null,
                "start_minutes ASC, end_minutes ASC"
        )) {
            while (c.moveToNext()) {
                list.add(new TimetableSlot(
                        c.getLong(0), c.getInt(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getInt(5), c.getInt(6)));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getTimetableForDay failed", e);
        }
        return list;
    }

    public TimetableSlot findNextClassToday() {
        int today = todayDayOfWeek();
        int nowMins = currentMinutesOfDay();
        List<TimetableSlot> slots = getTimetableForDay(today);
        for (TimetableSlot slot : slots) {
            if (slot.endMinutes > nowMins) {
                return slot;
            }
        }
        return null;
    }

    // ---- Reminders ----

    public long insertReminder(String title, String category, String notes, String linkUrl, long triggerAtMillis) {
        ContentValues cv = new ContentValues();
        cv.put("title", title.trim());
        cv.put("category", category != null ? category.trim() : "Exam");
        cv.put("notes", notes != null ? notes.trim() : "");
        cv.put("link_url", linkUrl != null ? linkUrl.trim() : "");
        cv.put("trigger_at", triggerAtMillis);
        cv.put("done", 0);
        try {
            return getWritableDatabase().insert(TABLE_REMINDERS, null, cv);
        } catch (SQLException e) {
            Log.e(TAG, "insertReminder failed", e);
            return -1;
        }
    }

    public boolean setReminderDone(long id, boolean done) {
        ContentValues cv = new ContentValues();
        cv.put("done", done ? 1 : 0);
        try {
            return getWritableDatabase().update(
                    TABLE_REMINDERS, cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLException e) {
            Log.e(TAG, "setReminderDone failed", e);
            return false;
        }
    }

    public void deleteReminder(long id) {
        try {
            getWritableDatabase().delete(TABLE_REMINDERS, "id = ?", new String[]{String.valueOf(id)});
        } catch (SQLException e) {
            Log.e(TAG, "deleteReminder failed", e);
        }
    }

    public List<ReminderItem> getAllReminders() {
        List<ReminderItem> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE_REMINDERS,
                new String[]{"id", "title", "category", "notes", "link_url", "trigger_at", "done"},
                null, null, null, null,
                "done ASC, trigger_at ASC"
        )) {
            while (c.moveToNext()) {
                list.add(new ReminderItem(
                        c.getLong(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getLong(5), c.getInt(6) == 1));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAllReminders failed", e);
        }
        return list;
    }

    public ReminderItem getNextUpcomingReminder() {
        long now = System.currentTimeMillis() - 60_000L;
        try (Cursor c = getReadableDatabase().query(
                TABLE_REMINDERS,
                new String[]{"id", "title", "category", "notes", "link_url", "trigger_at", "done"},
                "done = 0 AND trigger_at >= ?",
                new String[]{String.valueOf(now)},
                null, null,
                "trigger_at ASC",
                "1"
        )) {
            if (c.moveToFirst()) {
                return new ReminderItem(
                        c.getLong(0), c.getString(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getLong(5), false);
            }
        } catch (SQLException e) {
            Log.e(TAG, "getNextUpcomingReminder failed", e);
        }
        return null;
    }

    // ---- Custom Bus Routes ----

    public long insertBusRoute(String routeNumber, String routeName, String stops, String pickupTime) {
        ContentValues cv = new ContentValues();
        cv.put("route_number", routeNumber.trim());
        cv.put("route_name", routeName.trim());
        cv.put("stops", stops != null ? stops.trim() : "");
        cv.put("pickup_time", pickupTime != null ? pickupTime.trim() : "");
        try {
            return getWritableDatabase().insert(TABLE_BUS_ROUTES, null, cv);
        } catch (SQLException e) {
            Log.e(TAG, "insertBusRoute failed", e);
            return -1;
        }
    }

    public boolean updateBusRoute(long id, String routeNumber, String routeName, String stops, String pickupTime) {
        ContentValues cv = new ContentValues();
        cv.put("route_number", routeNumber.trim());
        cv.put("route_name", routeName.trim());
        cv.put("stops", stops != null ? stops.trim() : "");
        cv.put("pickup_time", pickupTime != null ? pickupTime.trim() : "");
        try {
            return getWritableDatabase().update(
                    TABLE_BUS_ROUTES, cv, "id = ?", new String[]{String.valueOf(id)}) > 0;
        } catch (SQLException e) {
            Log.e(TAG, "updateBusRoute failed", e);
            return false;
        }
    }

    public void deleteBusRoute(long id) {
        try {
            getWritableDatabase().delete(TABLE_BUS_ROUTES, "id = ?", new String[]{String.valueOf(id)});
        } catch (SQLException e) {
            Log.e(TAG, "deleteBusRoute failed", e);
        }
    }

    public List<BusRoute> getAllBusRoutes() {
        List<BusRoute> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE_BUS_ROUTES,
                new String[]{"id", "route_number", "route_name", "stops", "pickup_time"},
                null, null, null, null,
                "route_number COLLATE NOCASE ASC"
        )) {
            while (c.moveToNext()) {
                list.add(new BusRoute(
                        c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4)));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAllBusRoutes failed", e);
        }
        return list;
    }

    // ---- Hostel Mess Menu ----

    public void saveMessDayMenu(MessDayMenu menu) {
        ContentValues cv = new ContentValues();
        cv.put("day_of_week", menu.dayOfWeek);
        cv.put("breakfast", menu.breakfast);
        cv.put("lunch", menu.lunch);
        cv.put("snacks", menu.snacks);
        cv.put("dinner", menu.dinner);
        try {
            getWritableDatabase().insertWithOnConflict(
                    TABLE_MESS_MENU, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        } catch (SQLException e) {
            Log.e(TAG, "saveMessDayMenu failed", e);
        }
    }

    public Map<Integer, MessDayMenu> getAllMessMenus() {
        Map<Integer, MessDayMenu> map = new HashMap<>();
        try (Cursor c = getReadableDatabase().query(
                TABLE_MESS_MENU,
                new String[]{"day_of_week", "breakfast", "lunch", "snacks", "dinner"},
                null, null, null, null, null
        )) {
            while (c.moveToNext()) {
                int day = c.getInt(0);
                map.put(day, new MessDayMenu(day, c.getString(1), c.getString(2), c.getString(3), c.getString(4)));
            }
        } catch (SQLException e) {
            Log.e(TAG, "getAllMessMenus failed", e);
        }
        return map;
    }
}
