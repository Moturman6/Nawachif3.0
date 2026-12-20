# Add project specific ProGuard rules here.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Firestore models & reflection-based POJO mapping
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-keep @com.google.firebase.firestore.IgnoreExtraProperties class com.example.data.model.** { *; }
-keep class com.example.data.model.** { *; }
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

# Android components & reminder job service
-keep class com.example.MainActivity { *; }
-keep class com.example.data.local.NawashefReminderJobService { *; }
-keep class com.example.data.ai.VoiceConversationManager { *; }

# Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Coroutines & Serialization / Parcelable / Enum safety under R8
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class * extends kotlinx.coroutines.CoroutineExceptionHandler { *; }
-keepclassmembers enum com.example.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Firebase Auth, Firestore, App Check & Firebase AI Logic
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keepclassmembers class * implements com.google.firebase.firestore.DocumentSnapshot { *; }

# Health Connect & OkHttp / JSON
-keep class androidx.health.connect.** { *; }
-keep class org.json.** { *; }

-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn java.lang.invoke.StringConcatFactory


