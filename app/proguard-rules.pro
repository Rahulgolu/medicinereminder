# Keep DTOs for Gson serialization/deserialization
-keep class com.rkg.medicinereminder.**.data.dto.** { *; }
-keepclassmembers class com.rkg.medicinereminder.**.data.dto.** { *; }

# Keep Retrofit API interfaces
-keep interface com.rkg.medicinereminder.core.network.** { *; }

# Keep Room entities and DAOs
-keep class com.rkg.medicinereminder.**.data.local.** { *; }

# Keep Domain models and Enums used in DB / Network / DataStore mapping
-keep class com.rkg.medicinereminder.**.domain.model.** { *; }
-keepclassmembers class com.rkg.medicinereminder.**.domain.model.** { *; }
-keepclassmembers enum com.rkg.medicinereminder.** { *; }
