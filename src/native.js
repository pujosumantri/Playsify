// Jembatan ke fitur native Android (dipakai index.html lewat window.CapNative)
import { Capacitor, registerPlugin } from "@capacitor/core";
import { MediaSession } from "@jofr/capacitor-media-session";
window.CapNative = { Capacitor, MediaSession, MusicLibrary: registerPlugin("MusicLibrary") };
