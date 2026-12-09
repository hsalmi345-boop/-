1) افتح المجلد في Android Studio (Hedgehog أو أحدث) واتركه يزامن Gradle.
2) ضع ملفات الأذان (mp3) في app/src/main/res/raw/ بهذه الأسماء:
   adhan_afasy.mp3  adhan_basit.mp3  adhan_makkah.mp3  adhan_madina.mp3
   (أي مؤذن بلا ملف يستعمل نغمة المنبه الافتراضية)
3) Build > Build APK(s)  => app/build/outputs/apk/debug/app-debug.apk
