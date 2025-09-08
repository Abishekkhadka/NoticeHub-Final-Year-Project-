// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // You need to add this line to declare the Google Services plugin
    id("com.google.gms.google-services") version "4.4.1" apply false
}