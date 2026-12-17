package id.my.omniapp.musik;

import android.app.Application;
import android.os.Build;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.Date;

/**
 * Mencatat penyebab crash ke file, supaya saat aplikasi dibuka lagi
 * penyebabnya bisa ditampilkan dan dikirim untuk diperbaiki.
 */
public class MusikApp extends Application {
    public static final String CRASH_FILE = "last_crash.txt";

    @Override
    public void onCreate() {
        super.onCreate();
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        final File file = new File(getFilesDir(), CRASH_FILE);
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
                pw.println(new Date() + " | Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ") | "
                    + Build.MANUFACTURER + " " + Build.MODEL + " | versi " + versionName());
                pw.println("Thread: " + thread.getName());
                error.printStackTrace(pw);
            } catch (Throwable ignored) {
                // jangan sampai pencatat crash ikut crash
            }
            if (previous != null) previous.uncaughtException(thread, error);
        });
    }

    private String versionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }
}
