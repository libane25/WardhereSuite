# WardhereCloner — clean work-profile edition

A clean Android project. It does not contain, patch, embed, or depend on any previous WardhereCloner APK or DEX.

## What this version is

This is a **managed work-profile controller and launcher**, not an embedded virtual Android engine. Android creates and isolates the work profile through its own provisioning flow. Apps must be installed separately inside that profile.

## App policy

- Uber family packages are hidden inside the managed profile when the device/profile owner permits it.
- BankID and Swish are not on the denylist and are not hidden by this app.
- Other apps are left alone.

Uber package denylist:
- com.ubercab
- com.ubercab.eats
- com.ubercab.driver
- com.ubercab.driver.partner
- com.ubercab.fleet
- com.uber.restaurantmanager

## Requirements and limitations

- Android 8.0+ recommended.
- The user must approve Android's managed-profile provisioning.
- Some devices, OEM builds, and existing management states may prevent provisioning.
- This app does not bypass Android security or clone app data.
- BankID and Swish must be installed normally inside the work profile if you want separate work-profile instances.

## Build

Open in Android Studio and build the app debug variant, or push to GitHub to run the Actions workflow. The CI debug APK is for testing only.
