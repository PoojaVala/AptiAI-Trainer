package com.example.aptiai_project;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class VaultDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "student_vault_v3.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TOPICS = "topics";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_FORMULAS = "formulas";
    public static final String COLUMN_CONCEPTS = "concepts";
    public static final String COLUMN_EXAMPLES = "examples";
    public static final String COLUMN_SHORTCUTS = "shortcuts";

    public VaultDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TOPICS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CATEGORY + " TEXT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_FORMULAS + " TEXT, " +
                COLUMN_CONCEPTS + " TEXT, " +
                COLUMN_EXAMPLES + " TEXT, " +
                COLUMN_SHORTCUTS + " TEXT)";
        db.execSQL(createTable);
        insertInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TOPICS);
        onCreate(db);
    }

    private void insertInitialData(SQLiteDatabase db) {
        // Quantitative Aptitude
        insertTopic(db, "Quantitative Aptitude", "Number System", 
                "• Sum of first n natural numbers = n(n+1)/2\n• Sum of first n odd numbers = n²\n• Dividend = (Divisor × Quotient) + Remainder",
                "Covers classification of numbers, divisibility rules, HCF & LCM, and unit digit concepts.",
                "Q: Find the sum of first 20 natural numbers.\nA: S = 20(21)/2 = 210.",
                "Shortcut: To check if a number is divisible by 9, sum its digits and see if the sum is divisible by 9.");

        insertTopic(db, "Quantitative Aptitude", "Percentage",
                "• Percentage = (Value / Total) * 100\n• A is x% of B => A = (x/100) * B",
                "Percentage is a way of expressing a number as a fraction of 100.",
                "Q: Convert 3/4 to percentage.\nA: (3/4) * 100 = 75%.",
                "Trick: x% of y is same as y% of x.");

        insertTopic(db, "Quantitative Aptitude", "Profit and Loss",
                "• Profit = SP - CP\n• Loss = CP - SP\n• Profit% = (Profit/CP)*100",
                "Basic transactions involving Cost Price, Selling Price, and Marked Price.",
                "Q: CP=100, SP=120. Find profit%.\nA: Profit=20. Profit%=20%.",
                "Trick: If two items are sold at same price, one at x% gain and other at x% loss, there is always a loss of (x/10)%.");

        insertTopic(db, "Quantitative Aptitude", "Simple and Compound Interest",
                "• SI = (P*R*T)/100\n• CI = P[1 + R/100]^T - P",
                "Interest calculated on principal vs interest on interest.",
                "Q: P=1000, R=10%, T=2 years. Find SI.\nA: SI = 200.",
                "Tip: Compound interest grows exponentially.");

        insertTopic(db, "Quantitative Aptitude", "Ratio and Proportion", "A:B = C:D => AD=BC", "Comparison by division.", "2:3 = 4:x => x=6", "Duplicate ratio of a:b is a²:b²");
        insertTopic(db, "Quantitative Aptitude", "Average", "Sum of values / Number of values", "The central value.", "Avg of 10, 20, 30 is 20", "Avg of first n even numbers is n+1");
        insertTopic(db, "Quantitative Aptitude", "Time and Work", "1/A + 1/B = 1/T", "Rate of doing work.", "A in 10d, B in 15d, together in 6d", "Work = Efficiency × Time");
        insertTopic(db, "Quantitative Aptitude", "Speed, Time and Distance", "Distance = Speed × Time", "Relates movement over space.", "60kmph for 2h = 120km", "To convert m/s to kmph, multiply by 18/5");
        insertTopic(db, "Quantitative Aptitude", "Probability", "Fav outcomes / Total outcomes", "Likelihood of events.", "P(coin=H) = 1/2", "Probability of an impossible event is 0");
        insertTopic(db, "Quantitative Aptitude", "Permutation and Combination", "nPr = n!/(n-r)!, nCr = n!/[r!(n-r)!]", "Arrangements and Selections.", "Ways to arrange 3 people = 3! = 6", "nCr = nC(n-r)");
        insertTopic(db, "Quantitative Aptitude", "Mixture and Allegation", "(Quantity of Cheaper / Quantity of Dearer) = (CP of Dearer - Mean Price) / (Mean Price - CP of Cheaper)", "Mixing two ingredients.", "Mix rice at $10 and $15 to get $12 mean.", "Rule of Allegation");

        // Logical Reasoning
        insertTopic(db, "Logical Reasoning", "Number Series", "Look for +,-,*,/, squares, cubes", "Finding patterns in sequences.", "2, 4, 8, 16... (32)", "Check the difference between terms first.");
        insertTopic(db, "Logical Reasoning", "Coding-Decoding", "A=1, B=2... or reverse Z=1", "Scrambling information.", "CAT -> DBU (+1)", "Write down EJOTY (5, 10, 15, 20, 25) for quick reference.");
        insertTopic(db, "Logical Reasoning", "Blood Relations", "Draw a tree (+ for male, - for female)", "Understanding family ties.", "Mother's brother is Uncle.", "Focus on the generation gaps.");
        insertTopic(db, "Logical Reasoning", "Direction Sense", "N, S, E, W and NE, NW, SE, SW", "Navigation and displacement.", "Walk 3m North, 4m East. Distance from start = 5m.", "Use Pythagoras theorem for shortest distance.");
        insertTopic(db, "Logical Reasoning", "Seating Arrangement", "Circular, Linear, Square", "Positioning objects/people.", "A is to the left of B.", "Start with the most definite information.");
        insertTopic(db, "Logical Reasoning", "Syllogism", "All A are B, Some B are C", "Logical deduction.", "All men are mortal...", "Use Venn diagrams.");

        // Verbal Ability
        insertTopic(db, "Verbal Ability", "Grammar Rules", "Subject-Verb Agreement, Parts of Speech", "Rules of language.", "Singular subject = Singular verb.", "Read regularly to develop an 'ear' for grammar.");
        insertTopic(db, "Verbal Ability", "Tenses", "Past, Present, Future (12 forms)", "Time of action.", "I have been working (Pres. Perf. Cont.)", "Identify time indicators like 'since' or 'ago'.");
        insertTopic(db, "Verbal Ability", "Subject-Verb Agreement", "The list of items IS/ARE...", "Matching subject and verb number.", "The team is playing well.", "Ignore phrases between subject and verb.");
        insertTopic(db, "Verbal Ability", "Vocabulary", "Synonyms, Antonyms, One word substitution", "Word knowledge.", "Ameliorate = Improve", "Learn 5 new words every day.");
        insertTopic(db, "Verbal Ability", "Sentence Correction", "Parallelism, Modifiers, Diction", "Fixing errors in sentences.", "He is more taller (Wrong) -> He is taller (Right)", "Check for redundancy and word choice.");
    }

    private void insertTopic(SQLiteDatabase db, String category, String title, String formulas, String concepts, String examples, String shortcuts) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_FORMULAS, formulas);
        values.put(COLUMN_CONCEPTS, concepts);
        values.put(COLUMN_EXAMPLES, examples);
        values.put(COLUMN_SHORTCUTS, shortcuts);
        db.insert(TABLE_TOPICS, null, values);
    }

    public List<VaultTopicData> getTopicsByCategory(String category) {
        List<VaultTopicData> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TOPICS, null, COLUMN_CATEGORY + "=?", new String[]{category}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new VaultTopicData(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public VaultTopicData getTopicById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TOPICS, null, COLUMN_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            VaultTopicData data = new VaultTopicData(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
            );
            cursor.close();
            return data;
        }
        return null;
    }
    
    public List<VaultTopicData> searchTopics(String query) {
        List<VaultTopicData> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Search in title and category
        Cursor cursor = db.query(TABLE_TOPICS, null, COLUMN_TITLE + " LIKE ? OR " + COLUMN_CATEGORY + " LIKE ?", 
                new String[]{"%" + query + "%", "%" + query + "%"}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new VaultTopicData(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public static class VaultTopicData {
        public int id;
        public String category;
        public String title;
        public String formulas;
        public String concepts;
        public String examples;
        public String shortcuts;

        public VaultTopicData(int id, String category, String title, String formulas, String concepts, String examples, String shortcuts) {
            this.id = id;
            this.category = category;
            this.title = title;
            this.formulas = formulas;
            this.concepts = concepts;
            this.examples = examples;
            this.shortcuts = shortcuts;
        }
    }
}
