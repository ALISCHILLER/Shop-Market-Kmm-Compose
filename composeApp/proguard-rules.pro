# Required when Room generated implementations are minified/obfuscated.
# See Android Room KMP documentation.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
