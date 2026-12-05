package com.example.cyberescapemadthproject.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.cyberescapemadthproject.models.Badge;
import com.example.cyberescapemadthproject.models.Challenge;
import com.example.cyberescapemadthproject.models.ChallengeResult;
import com.example.cyberescapemadthproject.models.DailyChallenge;
import com.example.cyberescapemadthproject.models.Lesson;
import com.example.cyberescapemadthproject.models.Mission;
import com.example.cyberescapemadthproject.models.MissionQuestion;
import com.example.cyberescapemadthproject.models.User;
import com.example.cyberescapemadthproject.utils.DateUtils;
import com.example.cyberescapemadthproject.utils.PasswordUtils;
import com.example.cyberescapemadthproject.utils.XPManager;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper manages the SQLite database schema creation, versioning,
 * table constraints, data seeders, and all CRUD DAO operations for CyberEscape.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CyberEscape.db";
    private static final int DATABASE_VERSION = 1;

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Users table
        db.execSQL("CREATE TABLE Users (" +
                "user_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "full_name TEXT NOT NULL, " +
                "email TEXT UNIQUE NOT NULL, " +
                "username TEXT UNIQUE NOT NULL, " +
                "password_hash TEXT NOT NULL, " +
                "password_salt TEXT NOT NULL, " +
                "total_xp INTEGER DEFAULT 0, " +
                "current_level INTEGER DEFAULT 1, " +
                "streak_count INTEGER DEFAULT 1, " +
                "last_active_date TEXT, " +
                "created_at TEXT);");

        // 2. Lessons table
        db.execSQL("CREATE TABLE Lessons (" +
                "lesson_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "description TEXT, " +
                "content TEXT NOT NULL, " +
                "xp_reward INTEGER DEFAULT 50);");

        // 3. UserLessons table (UNIQUE constraint prevents duplicate rewards)
        db.execSQL("CREATE TABLE UserLessons (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "lesson_id INTEGER NOT NULL, " +
                "is_completed INTEGER DEFAULT 0, " +
                "completed_at TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, " +
                "FOREIGN KEY(lesson_id) REFERENCES Lessons(lesson_id) ON DELETE CASCADE, " +
                "UNIQUE(user_id, lesson_id));");

        // 4. Missions table
        db.execSQL("CREATE TABLE Missions (" +
                "mission_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "description TEXT, " +
                "difficulty TEXT, " +
                "xp_reward INTEGER DEFAULT 100, " +
                "required_previous_mission INTEGER DEFAULT 0);");

        // 5. MissionQuestions table
        db.execSQL("CREATE TABLE MissionQuestions (" +
                "question_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "mission_id INTEGER NOT NULL, " +
                "question_text TEXT NOT NULL, " +
                "option_a TEXT NOT NULL, " +
                "option_b TEXT NOT NULL, " +
                "option_c TEXT NOT NULL, " +
                "option_d TEXT NOT NULL, " +
                "correct_answer TEXT NOT NULL, " +
                "explanation TEXT NOT NULL, " +
                "hint_text TEXT, " +
                "FOREIGN KEY(mission_id) REFERENCES Missions(mission_id) ON DELETE CASCADE);");

        // 6. UserMissionProgress table (UNIQUE constraint prevents duplicate rewards)
        db.execSQL("CREATE TABLE UserMissionProgress (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "mission_id INTEGER NOT NULL, " +
                "score INTEGER DEFAULT 0, " +
                "is_completed INTEGER DEFAULT 0, " +
                "completed_at TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, " +
                "FOREIGN KEY(mission_id) REFERENCES Missions(mission_id) ON DELETE CASCADE, " +
                "UNIQUE(user_id, mission_id));");

        // 7. Challenges table
        db.execSQL("CREATE TABLE Challenges (" +
                "challenge_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "category TEXT NOT NULL, " +
                "difficulty TEXT NOT NULL, " +
                "question_text TEXT NOT NULL, " +
                "option_a TEXT NOT NULL, " +
                "option_b TEXT NOT NULL, " +
                "option_c TEXT NOT NULL, " +
                "option_d TEXT NOT NULL, " +
                "correct_answer TEXT NOT NULL, " +
                "explanation TEXT NOT NULL);");

        // 8. ChallengeResults table
        db.execSQL("CREATE TABLE ChallengeResults (" +
                "result_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "score INTEGER NOT NULL, " +
                "total_questions INTEGER NOT NULL, " +
                "xp_earned INTEGER NOT NULL, " +
                "completed_at TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE);");

        // 9. Badges table
        db.execSQL("CREATE TABLE Badges (" +
                "badge_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "badge_name TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "icon_name TEXT NOT NULL, " +
                "xp_requirement INTEGER DEFAULT 0);");

        // 10. UserBadges table (UNIQUE constraint prevents duplicate badges)
        db.execSQL("CREATE TABLE UserBadges (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "badge_id INTEGER NOT NULL, " +
                "earned_at TEXT NOT NULL, " +
                "FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, " +
                "FOREIGN KEY(badge_id) REFERENCES Badges(badge_id) ON DELETE CASCADE, " +
                "UNIQUE(user_id, badge_id));");

        // 11. DailyChallenges table
        db.execSQL("CREATE TABLE DailyChallenges (" +
                "daily_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "challenge_date TEXT UNIQUE NOT NULL, " +
                "title TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "xp_reward INTEGER DEFAULT 75, " +
                "question_text TEXT NOT NULL, " +
                "option_a TEXT NOT NULL, " +
                "option_b TEXT NOT NULL, " +
                "option_c TEXT NOT NULL, " +
                "option_d TEXT NOT NULL, " +
                "correct_answer TEXT NOT NULL, " +
                "explanation TEXT NOT NULL);");

        // 12. UserDailyProgress table (UNIQUE constraint prevents duplicate daily rewards)
        db.execSQL("CREATE TABLE UserDailyProgress (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "daily_id INTEGER NOT NULL, " +
                "is_completed INTEGER DEFAULT 0, " +
                "completed_at TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, " +
                "FOREIGN KEY(daily_id) REFERENCES DailyChallenges(daily_id) ON DELETE CASCADE, " +
                "UNIQUE(user_id, daily_id));");

        // Seed initial static educational content
        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Safe database migration strategy: Preserve existing user data, lessons, missions, and progress.
        // Instead of dropping tables, ensure any new/existing tables exist using CREATE TABLE IF NOT EXISTS.
        db.execSQL("CREATE TABLE IF NOT EXISTS Users (user_id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, email TEXT UNIQUE NOT NULL, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, password_salt TEXT NOT NULL, total_xp INTEGER DEFAULT 0, current_level INTEGER DEFAULT 1, streak_count INTEGER DEFAULT 1, last_active_date TEXT, created_at TEXT);");
        db.execSQL("CREATE TABLE IF NOT EXISTS Lessons (lesson_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT NOT NULL, description TEXT, content TEXT NOT NULL, xp_reward INTEGER DEFAULT 50);");
        db.execSQL("CREATE TABLE IF NOT EXISTS UserLessons (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, lesson_id INTEGER NOT NULL, is_completed INTEGER DEFAULT 0, completed_at TEXT, FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, FOREIGN KEY(lesson_id) REFERENCES Lessons(lesson_id) ON DELETE CASCADE, UNIQUE(user_id, lesson_id));");
        db.execSQL("CREATE TABLE IF NOT EXISTS Missions (mission_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, description TEXT, difficulty TEXT, xp_reward INTEGER DEFAULT 100, required_previous_mission INTEGER DEFAULT 0);");
        db.execSQL("CREATE TABLE IF NOT EXISTS MissionQuestions (question_id INTEGER PRIMARY KEY AUTOINCREMENT, mission_id INTEGER NOT NULL, question_text TEXT NOT NULL, option_a TEXT NOT NULL, option_b TEXT NOT NULL, option_c TEXT NOT NULL, option_d TEXT NOT NULL, correct_answer TEXT NOT NULL, explanation TEXT NOT NULL, hint_text TEXT, FOREIGN KEY(mission_id) REFERENCES Missions(mission_id) ON DELETE CASCADE);");
        db.execSQL("CREATE TABLE IF NOT EXISTS UserMissionProgress (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, mission_id INTEGER NOT NULL, score INTEGER DEFAULT 0, is_completed INTEGER DEFAULT 0, completed_at TEXT, FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, FOREIGN KEY(mission_id) REFERENCES Missions(mission_id) ON DELETE CASCADE, UNIQUE(user_id, mission_id));");
        db.execSQL("CREATE TABLE IF NOT EXISTS Challenges (challenge_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, category TEXT NOT NULL, difficulty TEXT NOT NULL, question_text TEXT NOT NULL, option_a TEXT NOT NULL, option_b TEXT NOT NULL, option_c TEXT NOT NULL, option_d TEXT NOT NULL, correct_answer TEXT NOT NULL, explanation TEXT NOT NULL);");
        db.execSQL("CREATE TABLE IF NOT EXISTS ChallengeResults (result_id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, score INTEGER NOT NULL, total_questions INTEGER NOT NULL, xp_earned INTEGER NOT NULL, completed_at TEXT, FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE);");
        db.execSQL("CREATE TABLE IF NOT EXISTS Badges (badge_id INTEGER PRIMARY KEY AUTOINCREMENT, badge_name TEXT NOT NULL, description TEXT NOT NULL, icon_name TEXT NOT NULL, xp_requirement INTEGER DEFAULT 0);");
        db.execSQL("CREATE TABLE IF NOT EXISTS UserBadges (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, badge_id INTEGER NOT NULL, earned_at TEXT NOT NULL, FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, FOREIGN KEY(badge_id) REFERENCES Badges(badge_id) ON DELETE CASCADE, UNIQUE(user_id, badge_id));");
        db.execSQL("CREATE TABLE IF NOT EXISTS DailyChallenges (daily_id INTEGER PRIMARY KEY AUTOINCREMENT, challenge_date TEXT UNIQUE NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, xp_reward INTEGER DEFAULT 75, question_text TEXT NOT NULL, option_a TEXT NOT NULL, option_b TEXT NOT NULL, option_c TEXT NOT NULL, option_d TEXT NOT NULL, correct_answer TEXT NOT NULL, explanation TEXT NOT NULL);");
        db.execSQL("CREATE TABLE IF NOT EXISTS UserDailyProgress (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, daily_id INTEGER NOT NULL, is_completed INTEGER DEFAULT 0, completed_at TEXT, FOREIGN KEY(user_id) REFERENCES Users(user_id) ON DELETE CASCADE, FOREIGN KEY(daily_id) REFERENCES DailyChallenges(daily_id) ON DELETE CASCADE, UNIQUE(user_id, daily_id));");
    }

    /**
     * Seeds initial lessons, missions, badges, challenges, and daily questions into SQLite.
     */
    private void seedInitialData(SQLiteDatabase db) {
        // --- SEED LESSONS ---
        insertLesson(db, 1, "Introduction to Cybersecurity", "Basics",
                "Understand fundamental security concepts, threats, and safe online habits.",
                "Welcome to CyberEscape! Cybersecurity is the practice of protecting systems, networks, and data from digital attacks.\n\n" +
                        "Key Concepts:\n" +
                        "1. CIA Triad: Confidentiality, Integrity, and Availability.\n" +
                        "2. Threat Actors: Cybercriminals, hackers, and insider threats.\n" +
                        "3. Defense in Depth: Layering security measures to protect data.\n\n" +
                        "Security Tip: Always keep your software updated and use strong unique credentials.", 50);

        insertLesson(db, 2, "Password Security & Hygiene", "Authentication",
                "Learn how to create uncrackable passwords and manage authentication securely.",
                "Passwords are your first line of defense online.\n\n" +
                        "Best Practices:\n" +
                        "1. Length matters: Passwords should be at least 12-16 characters long.\n" +
                        "2. Complexity: Mix uppercase, lowercase, numbers, and symbols.\n" +
                        "3. Avoid reuse: Never use the same password across multiple accounts.\n" +
                        "4. Multi-Factor Authentication (MFA): Always enable MFA when available.\n\n" +
                        "Security Tip: Use a reputable password manager rather than writing passwords down.", 50);

        insertLesson(db, 3, "Phishing Attack Identification", "Threats",
                "Recognize deceptive emails, spoofed messages, and suspicious attachments.",
                "Phishing is a deceptive attempt to steal sensitive information such as usernames or credit card details.\n\n" +
                        "Red Flags:\n" +
                        "1. Urgent or threatening tone ('Account suspended in 24 hours!').\n" +
                        "2. Mismatched sender address (e.g., support@paypa1-security.com).\n" +
                        "3. Generic greetings like 'Dear Customer'.\n" +
                        "4. Unexpected attachments or shorten links.\n\n" +
                        "Security Tip: Hover over links before clicking to inspect the real URL destination.", 50);

        insertLesson(db, 4, "Social Engineering Awareness", "Threats",
                "Defend against psychological manipulation, impersonation, and pretexting.",
                "Social engineering tricks human beings into surrendering confidential access or information.\n\n" +
                        "Common Tactics:\n" +
                        "1. Pretexting: Fabricating a scenario (e.g., fake IT support representative).\n" +
                        "2. Baiting: Offering free USB drives infected with malware.\n" +
                        "3. Tailgating: Following authorized personnel into secure areas.\n\n" +
                        "Security Tip: Always verify the requester's identity through an official secondary channel.", 50);

        insertLesson(db, 5, "Safe Internet Browsing", "Web Security",
                "Navigate the web safely and detect malicious domains and unsecured connections.",
                "Safe browsing prevents browser-based exploits and unauthorized data tracking.\n\n" +
                        "Key Points:\n" +
                        "1. HTTPS vs HTTP: HTTPS encrypts browser communication. Note that HTTPS does not mean a site is automatically trustworthy!\n" +
                        "2. Domain Spoofing: Watch out for typosquatting (e.g., g00gle.com).\n" +
                        "3. Pop-ups and Adware: Avoid clicking intrusive pop-up download prompts.\n\n" +
                        "Security Tip: Keep web browsers updated and use trusted ad-blocking extensions.", 50);

        insertLesson(db, 6, "Online Privacy & Data Protection", "Privacy",
                "Protect personal information, manage app permissions, and prevent tracking.",
                "Data privacy concerns how your personal information is gathered, stored, and shared.\n\n" +
                        "Privacy Checklist:\n" +
                        "1. App Permissions: Audit camera, location, and contact access.\n" +
                        "2. Public Wi-Fi: Avoid accessing banking apps on unsecured public Wi-Fi networks.\n" +
                        "3. Data Footprint: Limit sharing sensitive personal information on social media.\n\n" +
                        "Security Tip: Use a trusted Virtual Private Network (VPN) on untrusted public Wi-Fi networks.", 50);

        // --- SEED MISSIONS ---
        insertMission(db, 1, "The Phishing Trap", "Identify spoofed phishing emails and malicious links in corporate inbox.", "Easy", 100, 0);
        insertMission(db, 2, "Password Vault", "Audit account credential vault and neutralize weak passwords.", "Easy", 120, 1);
        insertMission(db, 3, "Suspicious Website", "Investigate a deceptive web portal and identify domain impersonations.", "Medium", 150, 2);
        insertMission(db, 4, "Social Engineering", "Survive fake IT support calls and pretexting attempts.", "Medium", 180, 3);
        insertMission(db, 5, "Secure the System", "Harden a compromised server configuration and restore security controls.", "Hard", 200, 4);

        // --- SEED MISSION QUESTIONS ---
        // Mission 1 Questions
        insertMissionQuestion(db, 1, "You receive an email from 'security@arnazon-update.com' claiming your order is blocked. What should you do?",
                "Click the link immediately to fix the order",
                "Reply to the email with your password",
                "Inspect the sender address and report the email as phishing",
                "Download the attached invoice file", "C",
                "The domain 'arnazon-update.com' is a spoofed domain attempting to impersonate Amazon.",
                "Check the exact domain spelling of the sender address.");

        insertMissionQuestion(db, 1, "Which of the following is a classic indicator of a phishing email?",
                "Professional language with no typos",
                "Urgent threat of account termination if action isn't taken immediately",
                "Email sent from an official verified corporate domain",
                "No links or attachments included", "B",
                "Phishing attacks rely on artificial urgency to bypass critical thinking.",
                "Look for emotional pressure or urgency.");

        // Mission 2 Questions
        insertMissionQuestion(db, 2, "Which password is the strongest against brute-force attacks?",
                "Password123!",
                "CyberSecurity2024",
                "k9#mP$7vQ!2xL@9n",
                "admin12345", "C",
                "k9#mP$7vQ!2xL@9n has 16 characters, high randomness, and no dictionary words.",
                "Select the longest password with random characters and symbols.");

        // Mission 3 Questions
        insertMissionQuestion(db, 3, "A website URL displays 'http://login.yourbank.com.fake-login.xyz'. Is this authentic?",
                "Yes, because it contains yourbank.com",
                "No, the actual domain is fake-login.xyz",
                "Yes, HTTP is completely secure",
                "Yes, as long as it loads without error", "B",
                "The domain name is determined by the suffix before the top-level domain (.xyz).",
                "Read the URL domain from right to left before the first path slash.");

        // Mission 4 Questions
        insertMissionQuestion(db, 4, "A person calling themselves 'Help Desk Mike' asks for your password to fix your laptop remotely. You should:",
                "Give them your password since they work in IT",
                "Refuse and report the call to official IT management",
                "Give a wrong password to test them",
                "Post their phone number on social media", "B",
                "Legitimate IT staff will NEVER ask for your plaintext password.",
                "Never disclose passwords over phone or chat.");

        // Mission 5 Questions
        insertMissionQuestion(db, 5, "What is the most effective first step to secure a server after detecting a breach?",
                "Delete all system files",
                "Isolate the compromised system from the network",
                "Turn off the monitor",
                "Send an email to everyone in the company", "B",
                "Network isolation prevents malware from spreading or exfiltrating data.",
                "Contain the threat by disconnecting network connectivity.");

        // --- SEED BADGES ---
        insertBadge(db, 1, "First Step", "Completed your first cybersecurity lesson", "ic_badge_lesson", 50);
        insertBadge(db, 2, "First Mission", "Completed your first virtual escape-room mission", "ic_badge_mission", 100);
        insertBadge(db, 3, "Phishing Expert", "Successfully completed The Phishing Trap mission", "ic_badge_phishing", 150);
        insertBadge(db, 4, "Password Master", "Successfully completed the Password Vault mission", "ic_badge_password", 200);
        insertBadge(db, 5, "Cyber Explorer", "Completed 3 cybersecurity learning lessons", "ic_badge_explorer", 250);
        insertBadge(db, 6, "Cyber Defender", "Completed all 5 escape-room missions", "ic_badge_defender", 500);
        insertBadge(db, 7, "Challenge Champion", "Achieved 100% score in a Cyber Challenge quiz", "ic_badge_quiz", 300);
        insertBadge(db, 8, "Knowledge Master", "Completed all 6 cybersecurity learning lessons", "ic_badge_master", 400);

        // --- SEED CHALLENGES ---
        insertChallenge(db, "What does HTTPS stand for?", "Web Security", "Easy",
                "Hypertext Transfer Protocol Secure",
                "High Transfer Text Protocol System",
                "Hypertext Testing Protocol Security",
                "Host Transfer Path Security", "A",
                "HTTPS stands for Hypertext Transfer Protocol Secure and encrypts browser data.");

        insertChallenge(db, "What type of attack floods a server with excessive traffic to make it unavailable?",
                "Threats", "Easy",
                "SQL Injection",
                "Denial of Service (DoS / DDoS)",
                "Man-in-the-Middle",
                "Cross-Site Scripting", "B",
                "DoS/DDoS attacks overwhelm network bandwidth or server resources to disrupt service.");

        insertChallenge(db, "True or False: Public Wi-Fi networks in coffee shops are always encrypted and safe for banking.",
                "Privacy", "Easy",
                "True",
                "False",
                "Only on weekends",
                "Only if password protected", "B",
                "False: Public Wi-Fi networks are vulnerable to eavesdropping and Man-in-the-Middle attacks.");

        insertChallenge(db, "Which authentication method relies on something you know, something you have, or something you are?",
                "Authentication", "Medium",
                "Single Sign-On (SSO)",
                "Multi-Factor Authentication (MFA)",
                "Biometric Bypass",
                "Symmetric Encryption", "B",
                "MFA combines two or more distinct factors (Password, Token, Fingerprint) for stronger access control.");

        // --- SEED SAMPLE DAILY CHALLENGE ---
        String todayStr = DateUtils.getTodayDateString();
        insertDailyChallenge(db, todayStr, "Daily Security Checkup",
                "Test your security knowledge for today!", 75,
                "Which of the following is the safest action when receiving an unexpected file attachment from an unknown sender?",
                "Open it immediately in full screen",
                "Do not open it; scan with antivirus or delete it",
                "Forward it to all your colleagues",
                "Rename the file extension to .txt", "B",
                "Unknown attachments often carry malicious payloads such as Trojans or Ransomware.");
    }

    // --- SEEDING HELPER METHODS ---
    private void insertLesson(SQLiteDatabase db, long id, String title, String category, String desc, String content, int xp) {
        ContentValues cv = new ContentValues();
        cv.put("lesson_id", id);
        cv.put("title", title);
        cv.put("category", category);
        cv.put("description", desc);
        cv.put("content", content);
        cv.put("xp_reward", xp);
        db.insert("Lessons", null, cv);
    }

    private void insertMission(SQLiteDatabase db, long id, String title, String desc, String diff, int xp, long reqPrev) {
        ContentValues cv = new ContentValues();
        cv.put("mission_id", id);
        cv.put("title", title);
        cv.put("description", desc);
        cv.put("difficulty", diff);
        cv.put("xp_reward", xp);
        cv.put("required_previous_mission", reqPrev);
        db.insert("Missions", null, cv);
    }

    private void insertMissionQuestion(SQLiteDatabase db, long missionId, String text, String a, String b, String c, String d, String correct, String exp, String hint) {
        ContentValues cv = new ContentValues();
        cv.put("mission_id", missionId);
        cv.put("question_text", text);
        cv.put("option_a", a);
        cv.put("option_b", b);
        cv.put("option_c", c);
        cv.put("option_d", d);
        cv.put("correct_answer", correct);
        cv.put("explanation", exp);
        cv.put("hint_text", hint);
        db.insert("MissionQuestions", null, cv);
    }

    private void insertBadge(SQLiteDatabase db, long id, String name, String desc, String icon, int xpReq) {
        ContentValues cv = new ContentValues();
        cv.put("badge_id", id);
        cv.put("badge_name", name);
        cv.put("description", desc);
        cv.put("icon_name", icon);
        cv.put("xp_requirement", xpReq);
        db.insert("Badges", null, cv);
    }

    private void insertChallenge(SQLiteDatabase db, String text, String cat, String diff, String a, String b, String c, String d, String correct, String exp) {
        ContentValues cv = new ContentValues();
        cv.put("title", "Security Challenge");
        cv.put("category", cat);
        cv.put("difficulty", diff);
        cv.put("question_text", text);
        cv.put("option_a", a);
        cv.put("option_b", b);
        cv.put("option_c", c);
        cv.put("option_d", d);
        cv.put("correct_answer", correct);
        cv.put("explanation", exp);
        db.insert("Challenges", null, cv);
    }

    private void insertDailyChallenge(SQLiteDatabase db, String dateStr, String title, String desc, int xp, String qText, String a, String b, String c, String d, String correct, String exp) {
        ContentValues cv = new ContentValues();
        cv.put("challenge_date", dateStr);
        cv.put("title", title);
        cv.put("description", desc);
        cv.put("xp_reward", xp);
        cv.put("question_text", qText);
        cv.put("option_a", a);
        cv.put("option_b", b);
        cv.put("option_c", c);
        cv.put("option_d", d);
        cv.put("correct_answer", correct);
        cv.put("explanation", exp);
        db.insertWithOnConflict("DailyChallenges", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
    }

    // ==========================================
    // USER DAO OPERATIONS
    // ==========================================

    public long registerUser(String fullName, String email, String username, String plainPassword) {
        SQLiteDatabase db = this.getWritableDatabase();

        String salt = PasswordUtils.generateSalt();
        String hash = PasswordUtils.hashPassword(plainPassword, salt);
        String today = DateUtils.getTodayDateString();
        String timestamp = DateUtils.getCurrentTimestamp();

        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName.trim());
        cv.put("email", email.trim().toLowerCase());
        cv.put("username", username.trim().toLowerCase());
        cv.put("password_hash", hash);
        cv.put("password_salt", salt);
        cv.put("total_xp", 0);
        cv.put("current_level", 1);
        cv.put("streak_count", 1);
        cv.put("last_active_date", today);
        cv.put("created_at", timestamp);

        return db.insert("Users", null, cv);
    }

    public User loginUser(String identifier, String plainPassword) {
        SQLiteDatabase db = this.getReadableDatabase();
        String cleanIdentifier = identifier.trim().toLowerCase();

        Cursor cursor = db.rawQuery("SELECT * FROM Users WHERE email = ? OR username = ?",
                new String[]{cleanIdentifier, cleanIdentifier});

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            String storedHash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash"));
            String storedSalt = cursor.getString(cursor.getColumnIndexOrThrow("password_salt"));

            if (PasswordUtils.verifyPassword(plainPassword, storedHash, storedSalt)) {
                user = extractUserFromCursor(cursor);
            }
            cursor.close();
        }

        if (user != null) {
            updateUserStreak(user.getUserId());
        }

        return user;
    }

    public User getUserById(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Users WHERE user_id = ?", new String[]{String.valueOf(userId)});
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = extractUserFromCursor(cursor);
            cursor.close();
        }
        return user;
    }

    public void addXpToUser(long userId, int xpAmount) {
        User user = getUserById(userId);
        if (user != null) {
            int newTotalXp = user.getTotalXp() + xpAmount;
            int newLevel = XPManager.calculateLevel(newTotalXp);

            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("total_xp", newTotalXp);
            cv.put("current_level", newLevel);
            db.update("Users", cv, "user_id = ?", new String[]{String.valueOf(userId)});
        }
    }

    public void updateUserStreak(long userId) {
        User user = getUserById(userId);
        if (user != null) {
            String today = DateUtils.getTodayDateString();
            int newStreak = DateUtils.calculateNewStreak(user.getLastActiveDate(), user.getStreakCount());

            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put("streak_count", newStreak);
            cv.put("last_active_date", today);
            db.update("Users", cv, "user_id = ?", new String[]{String.valueOf(userId)});
        }
    }

    private User extractUserFromCursor(Cursor cursor) {
        return new User(
                cursor.getLong(cursor.getColumnIndexOrThrow("user_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("full_name")),
                cursor.getString(cursor.getColumnIndexOrThrow("email")),
                cursor.getString(cursor.getColumnIndexOrThrow("username")),
                cursor.getString(cursor.getColumnIndexOrThrow("password_hash")),
                cursor.getString(cursor.getColumnIndexOrThrow("password_salt")),
                cursor.getInt(cursor.getColumnIndexOrThrow("total_xp")),
                cursor.getInt(cursor.getColumnIndexOrThrow("current_level")),
                cursor.getInt(cursor.getColumnIndexOrThrow("streak_count")),
                cursor.getString(cursor.getColumnIndexOrThrow("last_active_date")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at"))
        );
    }

    // ==========================================
    // LESSON DAO OPERATIONS
    // ==========================================

    public List<Lesson> getAllLessons(long userId) {
        List<Lesson> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT l.*, IFNULL(ul.is_completed, 0) AS is_completed " +
                "FROM Lessons l " +
                "LEFT JOIN UserLessons ul ON l.lesson_id = ul.lesson_id AND ul.user_id = ? " +
                "ORDER BY l.lesson_id ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                Lesson lesson = new Lesson(
                        cursor.getLong(cursor.getColumnIndexOrThrow("lesson_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("category")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("content")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("xp_reward"))
                );
                lesson.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1);
                list.add(lesson);
            }
            cursor.close();
        }
        return list;
    }

    public boolean markLessonCompleted(Context context, long userId, long lessonId, int xpReward) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // Check if already completed
            Cursor cursor = db.rawQuery("SELECT id FROM UserLessons WHERE user_id = ? AND lesson_id = ?",
                    new String[]{String.valueOf(userId), String.valueOf(lessonId)});
            boolean exists = (cursor != null && cursor.getCount() > 0);
            if (cursor != null) cursor.close();

            if (exists) {
                return false; // Prevent duplicate XP reward
            }

            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("lesson_id", lessonId);
            cv.put("is_completed", 1);
            cv.put("completed_at", DateUtils.getCurrentTimestamp());

            long result = db.insertWithOnConflict("UserLessons", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
            if (result != -1) {
                // Atomically update user XP and level in Users table
                Cursor userCursor = db.rawQuery("SELECT total_xp FROM Users WHERE user_id = ?", new String[]{String.valueOf(userId)});
                if (userCursor != null && userCursor.moveToFirst()) {
                    int currentXp = userCursor.getInt(0);
                    userCursor.close();
                    int newXp = currentXp + xpReward;
                    int newLevel = XPManager.calculateLevel(newXp);

                    ContentValues userCv = new ContentValues();
                    userCv.put("total_xp", newXp);
                    userCv.put("current_level", newLevel);
                    db.update("Users", userCv, "user_id = ?", new String[]{String.valueOf(userId)});
                } else if (userCursor != null) {
                    userCursor.close();
                }

                db.setTransactionSuccessful();
                XPManager.checkAndAwardBadges(context, userId);
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public int getCompletedLessonsCount(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM UserLessons WHERE user_id = ? AND is_completed = 1",
                new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    // ==========================================
    // MISSION DAO OPERATIONS
    // ==========================================

    public List<Mission> getAllMissions(long userId) {
        List<Mission> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT m.*, IFNULL(ump.is_completed, 0) AS is_completed " +
                "FROM Missions m " +
                "LEFT JOIN UserMissionProgress ump ON m.mission_id = ump.mission_id AND ump.user_id = ? " +
                "ORDER BY m.mission_id ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                long missionId = cursor.getLong(cursor.getColumnIndexOrThrow("mission_id"));
                long reqPrev = cursor.getLong(cursor.getColumnIndexOrThrow("required_previous_mission"));
                boolean isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1;

                boolean isUnlocked = (reqPrev == 0) || isMissionCompletedByUser(userId, reqPrev);

                Mission mission = new Mission(
                        missionId,
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("difficulty")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("xp_reward")),
                        reqPrev
                );
                mission.setCompleted(isCompleted);
                mission.setUnlocked(isUnlocked);
                list.add(mission);
            }
            cursor.close();
        }
        return list;
    }

    public List<MissionQuestion> getMissionQuestions(long missionId) {
        List<MissionQuestion> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM MissionQuestions WHERE mission_id = ? ORDER BY question_id ASC",
                new String[]{String.valueOf(missionId)});

        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(new MissionQuestion(
                        cursor.getLong(cursor.getColumnIndexOrThrow("question_id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("mission_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("question_text")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_a")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_b")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_c")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_d")),
                        cursor.getString(cursor.getColumnIndexOrThrow("correct_answer")),
                        cursor.getString(cursor.getColumnIndexOrThrow("explanation")),
                        cursor.getString(cursor.getColumnIndexOrThrow("hint_text"))
                ));
            }
            cursor.close();
        }
        return list;
    }

    public boolean markMissionCompleted(Context context, long userId, long missionId, int score, int xpReward) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor cursor = db.rawQuery("SELECT id FROM UserMissionProgress WHERE user_id = ? AND mission_id = ?",
                    new String[]{String.valueOf(userId), String.valueOf(missionId)});
            boolean exists = (cursor != null && cursor.getCount() > 0);
            if (cursor != null) cursor.close();

            if (exists) {
                return false; // Prevent duplicate XP reward
            }

            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("mission_id", missionId);
            cv.put("score", score);
            cv.put("is_completed", 1);
            cv.put("completed_at", DateUtils.getCurrentTimestamp());

            long result = db.insertWithOnConflict("UserMissionProgress", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
            if (result != -1) {
                // Atomically update user XP and level in Users table
                Cursor userCursor = db.rawQuery("SELECT total_xp FROM Users WHERE user_id = ?", new String[]{String.valueOf(userId)});
                if (userCursor != null && userCursor.moveToFirst()) {
                    int currentXp = userCursor.getInt(0);
                    userCursor.close();
                    int newXp = currentXp + xpReward;
                    int newLevel = XPManager.calculateLevel(newXp);

                    ContentValues userCv = new ContentValues();
                    userCv.put("total_xp", newXp);
                    userCv.put("current_level", newLevel);
                    db.update("Users", userCv, "user_id = ?", new String[]{String.valueOf(userId)});
                } else if (userCursor != null) {
                    userCursor.close();
                }

                db.setTransactionSuccessful();
                XPManager.checkAndAwardBadges(context, userId);
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean isMissionCompletedByUser(long userId, long missionId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT is_completed FROM UserMissionProgress WHERE user_id = ? AND mission_id = ? AND is_completed = 1",
                new String[]{String.valueOf(userId), String.valueOf(missionId)});
        boolean completed = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return completed;
    }

    public int getCompletedMissionsCount(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM UserMissionProgress WHERE user_id = ? AND is_completed = 1",
                new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    // ==========================================
    // CHALLENGE DAO OPERATIONS
    // ==========================================

    public List<Challenge> getAllChallenges() {
        List<Challenge> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Challenges ORDER BY RANDOM()", null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(new Challenge(
                        cursor.getLong(cursor.getColumnIndexOrThrow("challenge_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        cursor.getString(cursor.getColumnIndexOrThrow("category")),
                        cursor.getString(cursor.getColumnIndexOrThrow("difficulty")),
                        cursor.getString(cursor.getColumnIndexOrThrow("question_text")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_a")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_b")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_c")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option_d")),
                        cursor.getString(cursor.getColumnIndexOrThrow("correct_answer")),
                        cursor.getString(cursor.getColumnIndexOrThrow("explanation"))
                ));
            }
            cursor.close();
        }
        return list;
    }

    public void saveChallengeResult(long userId, int score, int totalQuestions, int xpEarned) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("score", score);
        cv.put("total_questions", totalQuestions);
        cv.put("xp_earned", xpEarned);
        cv.put("completed_at", DateUtils.getCurrentTimestamp());
        db.insert("ChallengeResults", null, cv);
    }

    // ==========================================
    // BADGE DAO OPERATIONS
    // ==========================================

    public List<Badge> getAllBadgesWithUserStatus(long userId) {
        List<Badge> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT b.*, ub.earned_at " +
                "FROM Badges b " +
                "LEFT JOIN UserBadges ub ON b.badge_id = ub.badge_id AND ub.user_id = ? " +
                "ORDER BY b.badge_id ASC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                String earnedAt = cursor.getString(cursor.getColumnIndexOrThrow("earned_at"));
                Badge badge = new Badge(
                        cursor.getLong(cursor.getColumnIndexOrThrow("badge_id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("badge_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow("description")),
                        cursor.getString(cursor.getColumnIndexOrThrow("icon_name")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("xp_requirement"))
                );
                badge.setEarned(earnedAt != null);
                badge.setEarnedAt(earnedAt != null ? earnedAt : "");
                list.add(badge);
            }
            cursor.close();
        }
        return list;
    }

    public boolean awardBadgeToUser(long userId, long badgeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_id", userId);
        cv.put("badge_id", badgeId);
        cv.put("earned_at", DateUtils.getCurrentTimestamp());

        long result = db.insertWithOnConflict("UserBadges", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        return result != -1;
    }

    // ==========================================
    // DAILY CHALLENGE DAO OPERATIONS
    // ==========================================

    public DailyChallenge getTodayDailyChallenge(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String today = DateUtils.getTodayDateString();

        Cursor cursor = db.rawQuery("SELECT dc.*, IFNULL(udp.is_completed, 0) AS is_completed " +
                        "FROM DailyChallenges dc " +
                        "LEFT JOIN UserDailyProgress udp ON dc.daily_id = udp.daily_id AND udp.user_id = ? " +
                        "WHERE dc.challenge_date = ?",
                new String[]{String.valueOf(userId), today});

        DailyChallenge daily = null;
        if (cursor != null && cursor.moveToFirst()) {
            daily = new DailyChallenge(
                    cursor.getLong(cursor.getColumnIndexOrThrow("daily_id")),
                    cursor.getString(cursor.getColumnIndexOrThrow("challenge_date")),
                    cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    cursor.getString(cursor.getColumnIndexOrThrow("description")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("xp_reward")),
                    cursor.getString(cursor.getColumnIndexOrThrow("question_text")),
                    cursor.getString(cursor.getColumnIndexOrThrow("option_a")),
                    cursor.getString(cursor.getColumnIndexOrThrow("option_b")),
                    cursor.getString(cursor.getColumnIndexOrThrow("option_c")),
                    cursor.getString(cursor.getColumnIndexOrThrow("option_d")),
                    cursor.getString(cursor.getColumnIndexOrThrow("correct_answer")),
                    cursor.getString(cursor.getColumnIndexOrThrow("explanation"))
            );
            daily.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow("is_completed")) == 1);
            cursor.close();
        }
        return daily;
    }

    public boolean markDailyChallengeCompleted(Context context, long userId, long dailyId, int xpReward) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            Cursor cursor = db.rawQuery("SELECT id FROM UserDailyProgress WHERE user_id = ? AND daily_id = ?",
                    new String[]{String.valueOf(userId), String.valueOf(dailyId)});
            boolean exists = (cursor != null && cursor.getCount() > 0);
            if (cursor != null) cursor.close();

            if (exists) {
                return false;
            }

            ContentValues cv = new ContentValues();
            cv.put("user_id", userId);
            cv.put("daily_id", dailyId);
            cv.put("is_completed", 1);
            cv.put("completed_at", DateUtils.getCurrentTimestamp());

            long result = db.insertWithOnConflict("UserDailyProgress", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
            if (result != -1) {
                // Atomically update user XP and level in Users table
                Cursor userCursor = db.rawQuery("SELECT total_xp FROM Users WHERE user_id = ?", new String[]{String.valueOf(userId)});
                if (userCursor != null && userCursor.moveToFirst()) {
                    int currentXp = userCursor.getInt(0);
                    userCursor.close();
                    int newXp = currentXp + xpReward;
                    int newLevel = XPManager.calculateLevel(newXp);

                    ContentValues userCv = new ContentValues();
                    userCv.put("total_xp", newXp);
                    userCv.put("current_level", newLevel);
                    db.update("Users", userCv, "user_id = ?", new String[]{String.valueOf(userId)});
                } else if (userCursor != null) {
                    userCursor.close();
                }

                db.setTransactionSuccessful();
                XPManager.checkAndAwardBadges(context, userId);
                return true;
            }
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean hasUserAchievedPerfectQuiz(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM ChallengeResults WHERE user_id = ? AND score = total_questions AND total_questions > 0 LIMIT 1",
                new String[]{String.valueOf(userId)});
        boolean perfect = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return perfect;
    }

    // ==========================================
    // LOCAL LEADERBOARD DAO OPERATIONS
    // ==========================================

    public List<User> getLeaderboardUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM Users ORDER BY total_xp DESC, user_id ASC", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(extractUserFromCursor(cursor));
            }
            cursor.close();
        }
        return list;
    }
}
