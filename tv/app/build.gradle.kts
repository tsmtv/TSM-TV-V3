plugins { id("com.android.application") }
android { namespace = "com.tsmtv.downloader"; compileSdk = 35
 defaultConfig { applicationId = "com.tsmtv.downloader"; minSdk = 23; targetSdk = 28; versionCode = 2; versionName = "1.1" } }

dependencies { implementation("androidx.core:core:1.13.1") }
