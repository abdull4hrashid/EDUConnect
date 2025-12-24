# 🎓 EDUConnect

**EDUConnect** is a native Android application designed to facilitate offline, peer-to-peer (P2P) educational collaboration. It empowers students to create ad-hoc study groups, chat, share files, and collaborate on a whiteboard without requiring an internet connection or a central server.

---

## 📱 Project Overview

In environments with limited or unreliable internet connectivity, digital collaboration often becomes impossible. EDUConnect solves this by leveraging **Google Nearby Connections API** to create local, decentralized networks (Star topology).

Whether you are in a remote classroom, a basement library, or a subway, EDUConnect keeps the learning going.

## ✨ Key Features

*   **📡 Completely Offline:** No internet or data plan required. Works via Bluetooth and Wi-Fi Direct.
*   **🔍 Peer Discovery:** Automatically detect and connect to nearby classmates.
*   **💬 Real-Time Chat:** Instant group messaging within the connected cluster.
*   **🎨 Collaborative Whiteboard:** A shared digital canvas where users can draw and brainstorm in real-time.
*   **📊 Live Polls:** Create and vote on polls to facilitate group decision-making.
*   **📁 High-Speed File Sharing:** Transfer documents, images, and notes directly between devices.
*   **👤 Custom Profiles:** Set up a local profile with an avatar, bio, and display name (persisted locally).

## 🛠️ Tech Stack

*   **Language:** [Kotlin](https://kotlinlang.org/)
*   **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material3)
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Networking:** [Google Nearby Connections API](https://developers.google.com/nearby/connections/overview)
*   **Asynchronous Programming:** Kotlin Coroutines & StateFlow
*   **Data Serialization:** GSON
*   **Local Storage:** SharedPreferences / DataStore

## 🎨 UI/UX Design

The application features a modern **Glassmorphism** aesthetic optimized for clarity and visual appeal:
*   **Dark Mode:** Default dark theme with teal accents (`#00F5D4`).
*   **Glass Components:** Translucent cards and surfaces with background blurring.
*   **Fluid Animations:** Smooth transitions between chat, whiteboard, and profile screens.

## 🚀 Getting Started

### Prerequisites
*   Android Studio Hedgehog or newer.
*   Minimum SDK: Android 26 (Oreo).
*   **Two Android devices** are recommended to test the P2P functionality (Emulator support for Nearby Connections is limited).

### Installation

1.  **Clone the repository**
    ```bash
    git clone https://github.com/yourusername/EDUConnect.git
    ```
2.  **Open in Android Studio**
    Open the project folder in Android Studio and let Gradle sync.
3.  **Build and Run**
    Connect your Android device and click the "Run" button.

### Permissions
To function offline, the app requires the following sensitive permissions (handled at runtime):
*   `ACCESS_FINE_LOCATION` (Required for Bluetooth discovery on older Android versions)
*   `BLUETOOTH_SCAN` & `BLUETOOTH_ADVERTISE` (Android 12+)
*   `ACCESS_WIFI_STATE` & `CHANGE_WIFI_STATE`
*   `NEARBY_WIFI_DEVICES` (Android 13+)

## 📸 Screenshots

| Home / Discovery | Chat Interface | Whiteboard | Profile Edit |
|:---:|:---:|:---:|:---:|
| *(Add Screenshot)* | *(Add Screenshot)* | *(Add Screenshot)* | *(Add Screenshot)* |

## 🤝 Contributing

Contributions are welcome! Please follow these steps:
1.  Fork the project.
2.  Create your feature branch (`git checkout -b feature/AmazingFeature`).
3.  Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4.  Push to the branch (`git push origin feature/AmazingFeature`).
5.  Open# 🎓 EDUConnect

**EDUConnect** is a native Android application designed to facilitate offline, peer-to-peer (P2P) educational collaboration. It empowers students to create ad-hoc study groups, chat, share files, and collaborate on a whiteboard without requiring an internet connection or a central server.

---

## 📱 Project Overview

In environments with limited or unreliable internet connectivity, digital collaboration often becomes impossible. EDUConnect solves this by leveraging **Google Nearby Connections API** to create local, decentralized networks (Star topology).

Whether you are in a remote classroom, a basement library, or a subway, EDUConnect keeps the learning going.

## ✨ Key Features

*   **📡 Completely Offline:** No internet or data plan required. Works via Bluetooth and Wi-Fi Direct.
*   **🔍 Peer Discovery:** Automatically detect and connect to nearby classmates.
*   **💬 Real-Time Chat:** Instant group messaging within the connected cluster.
*   **🎨 Collaborative Whiteboard:** A shared digital canvas where users can draw and brainstorm in real-time.
*   **📊 Live Polls:** Create and vote on polls to facilitate group decision-making.
*   **📁 High-Speed File Sharing:** Transfer documents, images, and notes directly between devices.
*   **👤 Custom Profiles:** Set up a local profile with an avatar, bio, and display name (persisted locally).

## 🛠️ Tech Stack

*   **Language:** [Kotlin](https://kotlinlang.org/)
*   **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material3)
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Networking:** [Google Nearby Connections API](https://developers.google.com/nearby/connections/overview)
*   **Asynchronous Programming:** Kotlin Coroutines & StateFlow
*   **Data Serialization:** GSON
*   **Local Storage:** SharedPreferences / DataStore

## 🎨 UI/UX Design

The application features a modern **Glassmorphism** aesthetic optimized for clarity and visual appeal:
*   **Dark Mode:** Default dark theme with teal accents (`#00F5D4`).
*   **Glass Components:** Translucent cards and surfaces with background blurring.
*   **Fluid Animations:** Smooth transitions between chat, whiteboard, and profile screens.

## 🚀 Getting Started

### Prerequisites
*   Android Studio Hedgehog or newer.
*   Minimum SDK: Android 26 (Oreo).
*   **Two Android devices** are recommended to test the P2P functionality (Emulator support for Nearby Connections is limited).

### Installation

1.  **Clone the repository**
    ```bash
    git clone https://github.com/yourusername/EDUConnect.git
    ```
2.  **Open in Android Studio**
    Open the project folder in Android Studio and let Gradle sync.
3.  **Build and Run**
    Connect your Android device and click the "Run" button.

### Permissions
To function offline, the app requires the following sensitive permissions (handled at runtime):
*   `ACCESS_FINE_LOCATION` (Required for Bluetooth discovery on older Android versions)
*   `BLUETOOTH_SCAN` & `BLUETOOTH_ADVERTISE` (Android 12+)
*   `ACCESS_WIFI_STATE` & `CHANGE_WIFI_STATE`
*   `NEARBY_WIFI_DEVICES` (Android 13+)

## Screenshots

| Home / Discovery | Chat Interface | Whiteboard | Profile Edit |
|:---:|:---:|:---:|:---:|
| *(Add Screenshot)* | *(Add Screenshot)* | *(Add Screenshot)* | *(Add Screenshot)* |

## Contributing

Contributions are welcome! Please follow these steps:
1.  Fork the project.
2.  Create your feature branch (`git checkout -b feature/AmazingFeature`).
3.  Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4.  Push to the branch (`git push origin feature/AmazingFeature`).
5.  Open a pull request
