# Keep Shizuku UserService, AIDL stubs, and privileged IPC classes
-keep class com.wiperz.app.shizuku.** { *; }
-keep class rikka.shizuku.** { *; }

# Keep UniFFI Kotlin bindings & JNA native bridge
-keep class uniffi.** { *; }
-keep class com.sun.jna.** { *; }
-keep class * implements com.sun.jna.Structure { *; }
-keep class * implements com.sun.jna.Callback { *; }
-dontwarn java.awt.**
-dontwarn com.sun.jna.**

# Keep built-in Wireless Debugging ADB + SPAKE2 + Conscrypt JNI
-keep class io.github.muntashirakon.adb.** { *; }
-keep class io.github.muntashirakon.crypto.** { *; }
-keep class org.conscrypt.** { *; }
-dontwarn org.conscrypt.**

# Keep BouncyCastle ASN.1/X.509/RSA classes used for local ADB cert generation;
# allow R8 to strip unused PQC/CMS/OER/TSP algorithms.
-keep class org.bouncycastle.asn1.x500.** { *; }
-keep class org.bouncycastle.asn1.x509.** { *; }
-keep class org.bouncycastle.cert.** { *; }
-keep class org.bouncycastle.operator.** { *; }
-dontwarn org.bouncycastle.**
