import java.util.Properties
plugins { id("com.android.application") }
val local = Properties().apply { rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) } }
android {
 namespace = "es.ugr.dss.dssshop"
 compileSdk = 35
 defaultConfig {
  applicationId = "es.ugr.dss.dssshop"
  minSdk = 26
  targetSdk = 34
  versionCode = 1
  versionName = "1.0"
  manifestPlaceholders["MAPS_API_KEY"] = local.getProperty("MAPS_API_KEY", "")
  buildConfigField("boolean", "MAPS_CONFIGURED", local.getProperty("MAPS_API_KEY", "").isNotBlank().toString())
  buildConfigField("String", "BASE_URL", "\"" + local.getProperty("API_BASE_URL", "http://10.0.2.2:8080/") + "\"")
 }
 buildFeatures { buildConfig = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies {
 implementation("androidx.appcompat:appcompat:1.7.0")
 implementation("androidx.recyclerview:recyclerview:1.4.0")
 implementation("com.squareup.retrofit2:retrofit:2.11.0")
 implementation("com.squareup.retrofit2:converter-gson:2.11.0")
 implementation("com.google.android.gms:play-services-maps:19.2.0")
 implementation("com.google.android.gms:play-services-location:21.3.0")
 testImplementation("junit:junit:4.13.2")
}
