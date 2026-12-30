# Keep the JavaScript bridge methods used by the companion UI.
-keepclassmembers class com.marcllorlor.batterandroidauto.NativeBridge {
    @android.webkit.JavascriptInterface <methods>;
}
