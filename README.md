Team Members: 
Tianchang Li (34503919)
Xi He (31159214)
Yuxuan Cao (33706506)
Zehao Du (34400486)

There is a problem with push name
In the push records, "何熙" and JamesHe2001 are the same person, both are Xi he
cookietian72 is Tianchang li
ycao0070 is Yuxuan Cao
Zehao Du is Zehao Du

## Overview

This Android fitness application is designed to help users maintain healthy workout habits by offering features such as workout tracking, fitness data management, and gym location search. The app provides an intuitive and visually appealing interface using Jetpack Compose and follows Material 3 design guidelines.

## Features

- **Authentication**  
  - Firebase email & password login
  - Google Sign-In via Firebase Authentication
    - Statement: Since only development devices registered in the Firebase project possess a Google Client ID, Google login may not function properly on other devices.
  - Password reset support

- **Home Page**  
  - Displays Steps taken, Calories burned, Workout time
  - Shows real-time weather from OpenWeatherMap
  - Lists recent workout history

- **Workout Tracker**  
  - Start, pause, end workout
  - Tracks distance, time, estimated calories

- **Google Maps Integration**  
  - Search function
  - Location cards with "Navigate" options

- **User Profile ("Me" page)**  
  - View and edit personal details, body data, fitness plans  
  - Supports horizontal ruler pickers for height/weight input

- **Modular Editing Screens**  
  - Edit personal info (phone, email, password)  
  - Edit body stats and goals  
  - Edit workout preferences and plan recommendations

## Technologies

- **Frontend Framework:** Jetpack Compose
- **Design Language:** Material 3
- **Backend Services:**  
  - Firebase Authentication  
  - Firebase Cloud Firestore  
- **Background Task Handling:** Android WorkManager
- **Location/Map:** Google Maps API

## App Navigation

- Bottom Navigation Bar includes:
  - `Home`
  - `Map`
  - `Me`
- Screens are connected via structured routes and edit buttons on the profile page.
- 

## Advanced Features

- Real-time weather integration
- Google Sign-In (Firebase)
- Periodic health tips via WorkManager

## Limitations

- Emulator-based current location simulation (manual setting)
- Not optimized for all screen sizes or dark mode
- Some sensor features not fully functional in emulator
# FIT5046_Assignment4_Androdio_development
