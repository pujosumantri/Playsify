package id.my.omniapp.musik;

import android.Manifest;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import java.io.File;
import java.nio.charset.StandardCharsets;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

/**
 * Membaca daftar lagu dari MediaStore Android (semua folder musik di HP),
 * tanpa menyalin file. Hasilnya berisi path asli tiap file.
 */
@CapacitorPlugin(
    name = "MusicLibrary",
    permissions = {
        @Permission(alias = "audio", strings = { Manifest.permission.READ_MEDIA_AUDIO }),
        @Permission(alias = "storage", strings = { Manifest.permission.READ_EXTERNAL_STORAGE }),
        @Permission(alias = "notifications", strings = { Manifest.permission.POST_NOTIFICATIONS })
    }
)
public class MusicLibraryPlugin extends Plugin {

    private String audioAlias() {
        return Build.VERSION.SDK_INT >= 33 ? "audio" : "storage";
    }

    @PluginMethod
    public void hasPermission(PluginCall call) {
        JSObject ret = new JSObject();
        ret.put("granted", getPermissionState(audioAlias()) == PermissionState.GRANTED);
        call.resolve(ret);
    }

    /** Mengembalikan catatan crash terakhir (lalu menghapusnya), atau null bila tidak ada. */
    @PluginMethod
    public void getLastCrash(PluginCall call) {
        JSObject ret = new JSObject();
        try {
            File f = new File(getContext().getFilesDir(), MusikApp.CRASH_FILE);
            if (f.exists()) {
                byte[] data = new byte[(int) Math.min(f.length(), 20000)];
                try (java.io.FileInputStream in = new java.io.FileInputStream(f)) {
                    int n = in.read(data);
                    ret.put("crash", new String(data, 0, Math.max(n, 0), StandardCharsets.UTF_8));
                }
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            } else {
                ret.put("crash", JSObject.NULL);
            }
        } catch (Exception e) {
            ret.put("crash", JSObject.NULL);
        }
        call.resolve(ret);
    }

    @PluginMethod
    public void scan(PluginCall call) {
        if (getPermissionState(audioAlias()) != PermissionState.GRANTED) {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissionForAliases(new String[] { "audio", "notifications" }, call, "permissionCallback");
            } else {
                requestPermissionForAlias("storage", call, "permissionCallback");
            }
            return;
        }
        runScan(call);
    }

    @PermissionCallback
    private void permissionCallback(PluginCall call) {
        if (getPermissionState(audioAlias()) == PermissionState.GRANTED) {
            runScan(call);
        } else {
            call.reject("Izin membaca musik ditolak", "DENIED");
        }
    }

    private void runScan(final PluginCall call) {
        new Thread(() -> {
            try {
                call.resolve(queryTracks());
            } catch (Exception e) {
                call.reject("Gagal memindai musik: " + e.getMessage(), "SCAN_FAILED", e);
            }
        }).start();
    }

    @SuppressWarnings("deprecation")
    private JSObject queryTracks() {
        Uri collection = Build.VERSION.SDK_INT >= 29
            ? MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            : MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;

        String[] projection = new String[] {
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.DATE_MODIFIED
        };
        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";

        JSArray list = new JSArray();
        try (Cursor c = getContext().getContentResolver().query(collection, projection, selection, null, null)) {
            if (c != null) {
                int iId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);
                int iTitle = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);
                int iArtist = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST);
                int iAlbum = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM);
                int iDur = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION);
                int iSize = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE);
                int iData = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA);
                int iName = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME);
                int iMod = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_MODIFIED);
                while (c.moveToNext()) {
                    String path = c.getString(iData);
                    if (path == null) continue;
                    String artist = c.getString(iArtist);
                    if (artist == null || "<unknown>".equals(artist)) artist = "";
                    String album = c.getString(iAlbum);
                    if (album == null || "<unknown>".equals(album)) album = "";
                    JSObject t = new JSObject();
                    t.put("mediaId", c.getLong(iId));
                    t.put("title", c.getString(iTitle));
                    t.put("artist", artist);
                    t.put("album", album);
                    t.put("duration", c.getLong(iDur));
                    t.put("size", c.getLong(iSize));
                    t.put("path", path);
                    t.put("name", c.getString(iName));
                    t.put("modified", c.getLong(iMod));
                    list.put(t);
                }
            }
        }
        JSObject ret = new JSObject();
        ret.put("tracks", list);
        return ret;
    }
}
