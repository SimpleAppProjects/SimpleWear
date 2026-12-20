---
layout: default
title: Installation Instructions
permalink: /install-instructions
---

# Installation Instructions

Starting with Android 14, any Android application built with an older Android version
(targetSdkVersion) is blocked from being installed through the normal process.
The SimpleWear Settings app falls under this restriction. To install the app, please use one of the
methods below.

### **Install using Shizuku (No PC needed)**

1. **Install *Shizuku***

   Install the latest version of [Shizuku](https://github.com/RikkaApps/Shizuku/releases) from
   GitHub or Play Store.

   Follow the instructions in the app to get it running.

2. **Install the *Install with Options* app**

   Install the [Install with Options](https://github.com/zacharee/InstallWithOptions/releases) app.

   This will be used to install *SimpleWear Settings*

3. **Install *SimpleWear Settings***

   Download the latest version of *SimpleWear Settings* from [HERE](./settings-helper)

   Open the *Install with Options* app. Make sure only the *Bypass Low Target SDK Block* option is
   checked.

   Click *Choose Files* below and select the *SimpleWear Settings* apk which you have downloaded.

   Finally, click *Install* to install the apk.

### **Windows**

1. **Download ADB (SDK Platform Tools)**

   Download [SDK Platform-Tools for Windows](https://developer.android.com/studio/releases/platform-tools.html),
   and extract the .zip file to a folder on your computer.

2. **Download the ZIP file**

   Download the ZIP file [here]({{
   site.github.repository_url}}/releases/download/v1.18.0_beta2/SettingsEnabler-v2.zip), and unzip
   it to the same folder as above.

3. **Enable USB Debugging**

   Enable **Developer Options**. Go to the system **Settings** app. In the **About Phone** section,
   find the **Build Number** option. Tap **7 times** on the **Build Number** option to enable
   Developer Options.

   Next, find the new **Developer Options** section. This should be on the previous page or in the
   **System** section (this may be different on your device).

   In **Developer Options**, enable **USB Debugging**. Once it is enabled, connect your device to
   your computer via USB. If a popup appears asking to enable **USB Debugging**, click **Allow**.

4. **Run the tool**

   Once your device is connected, find the folder where you extracted the .zip file.

   Drag and drop the apk file onto the _**run.bat**_ program or
   double click the _**run.bat**_ file to run the tool and select the option to install.

5. **All done!**

   You should now have the required permissions. Restart the SimpleWear app on your phone to verify
   if the permission was enabled.

   You may disable **Developer Options** as it is no longer needed.

### **Linux**

1. **Download ADB (SDK Platform Tools)**

   Download [SDK Platform-Tools for Linux](https://developer.android.com/studio/releases/platform-tools.html),
   and extract the .zip file to a folder on your computer.

2. **Enable USB Debugging**

   Follow the same instructions to enable **USB Debugging** on Windows.

3. **Run the following commands**

   Once your device is connected, find the folder where you extracted the .zip file.

   Open the Terminal in the unzipped folder and run the following commands:

   `./adb install --bypass-low-target-sdk-block wearsettings.apk`

   `./adb shell pm grant com.thewizrd.simplewear android.permission.WRITE_SECURE_SETTINGS`

   `./adb shell pm grant com.thewizrd.wearsettings android.permission.WRITE_SECURE_SETTINGS`

4. **All done!**

   You should now have the required permissions. Restart the SimpleWear app on your phone to verify
   if the permission was enabled.

   You may disable **Developer Options** as it is no longer needed.

### ADB Commands

Already have or know how to use ADB? Just run the following commands:

`./adb install --bypass-low-target-sdk-block wearsettings.apk`

`./adb shell pm grant com.thewizrd.simplewear android.permission.WRITE_SECURE_SETTINGS`

`./adb shell pm grant com.thewizrd.wearsettings android.permission.WRITE_SECURE_SETTINGS`

### Errors

If you see a similar error when running the script:

`Exception occurred while executing 'grant':
java.lang.SecurityException: grantRuntimePermission: Neither user xxxx nor current process has android.permission.GRANT_RUNTIME_PERMISSIONS.`

Please check if you have one of the following settings in Developer options and enable it:

- USB debugging (Security settings)
- Disable Permission Monitoring

Lastly, reboot and try again