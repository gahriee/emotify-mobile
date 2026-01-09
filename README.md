# Emotify - Mood Tracker App

## Firebase Firestore Integration

Emotify now supports Firebase Firestore integration, allowing you to sync your mood data to the cloud and access it from a web application.

### Setting Up Firebase

To use the Firebase integration, follow these steps:

1. Go to the [Firebase Console](https://console.firebase.google.com/)
2. Create a new project (or use an existing one)
3. Add an Android app to your Firebase project:
   - Package name: `com.example.Moodtracker`
   - Register the app
   - Download the `google-services.json` file
   - Place the `google-services.json` file in the `/app` directory of your project
    
4. Set up Firestore Database:
   - In the Firebase Console, go to Firestore Database
   - Create a database (start in test mode for development)
   - Set up the following security rules for your database:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;  // For development only, update for production
    }
  }
}
```

### Using Cloud Sync Features

After setting up Firebase, you can use the following features:

1. **Sync to Cloud**: 
   - Go to Settings > Cloud Sync section
   - Tap "Sync to Cloud" to upload your local data to Firebase

2. **Import from Cloud**:
   - Go to Settings > Cloud Sync section
   - Tap "Import from Cloud" to download data from Firebase to your device

3. **Quick Sync**: Long-press the "+" button on the main screen to quickly sync data to the cloud

### Creating a Web Application

To access your mood data on the web, you can create a simple web application using Firebase Web SDK:

1. Create a new web app in your Firebase project
2. Use the following example code for a basic web application:

```html
<!DOCTYPE html>
<html>
<head>
  <title>Emotify - Mood Tracker</title>
  <script src="https://www.gstatic.com/firebasejs/9.6.0/firebase-app-compat.js"></script>
  <script src="https://www.gstatic.com/firebasejs/9.6.0/firebase-firestore-compat.js"></script>
  <style>
    body { font-family: Arial, sans-serif; margin: 0; padding: 20px; }
    .note-card { border: 1px solid #ddd; padding: 15px; margin-bottom: 10px; border-radius: 5px; }
    .note-title { font-weight: bold; font-size: 18px; margin-bottom: 5px; }
    .note-date { color: #666; font-size: 14px; margin-bottom: 10px; }
    .mood-happy { background-color: #e8f5e9; }
    .mood-sad { background-color: #e3f2fd; }
    .mood-angry { background-color: #ffebee; }
    .mood-neutral { background-color: #f5f5f5; }
  </style>
</head>
<body>
  <h1>Emotify - Your Mood Journal</h1>
  <div id="notes-container"></div>

  <script>
    // Your Firebase configuration (from Firebase Console)
    const firebaseConfig = {
      apiKey: "YOUR_API_KEY",
      authDomain: "YOUR_PROJECT_ID.firebaseapp.com",
      projectId: "YOUR_PROJECT_ID",
      storageBucket: "YOUR_PROJECT_ID.appspot.com",
      messagingSenderId: "YOUR_MESSAGING_SENDER_ID",
      appId: "YOUR_APP_ID"
    };

    // Initialize Firebase
    firebase.initializeApp(firebaseConfig);
    const db = firebase.firestore();

    // Load notes from Firestore
    function loadNotes() {
      const notesContainer = document.getElementById('notes-container');
      notesContainer.innerHTML = 'Loading...';
      
      db.collection('notes')
        .orderBy('date', 'desc')
        .get()
        .then((querySnapshot) => {
          notesContainer.innerHTML = '';
          
          if (querySnapshot.empty) {
            notesContainer.innerHTML = '<p>No notes found. Sync your data from the app first!</p>';
            return;
          }
          
          querySnapshot.forEach((doc) => {
            const note = doc.data();
            let moodClass = 'mood-neutral';
            
            // Determine mood class based on mood value
            if (note.mood === 1) moodClass = 'mood-happy';
            else if (note.mood === 2) moodClass = 'mood-sad';
            else if (note.mood === 3) moodClass = 'mood-angry';
            
            const noteElement = document.createElement('div');
            noteElement.className = `note-card ${moodClass}`;
            noteElement.innerHTML = `
              <div class="note-title">${note.title || 'Untitled Note'}</div>
              <div class="note-date">${note.date} - ${note.time}</div>
              <div class="note-content">${note.description || 'No content'}</div>
            `;
            
            notesContainer.appendChild(noteElement);
          });
        })
        .catch((error) => {
          console.error("Error getting documents: ", error);
          notesContainer.innerHTML = `<p>Error loading notes: ${error.message}</p>`;
        });
    }

    // Load notes when page loads
    document.addEventListener('DOMContentLoaded', loadNotes);
  </script>
</body>
</html>
```

Replace the Firebase configuration with your own values from the Firebase Console.

### Security Considerations

For production use, update your Firestore security rules to properly secure your data.

Example production security rules:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /notes/{noteId} {
      allow read, write: if request.auth != null;
    }
    match /other_views/{viewId} {
      allow read, write: if request.auth != null;
    }
    match /favourites/{favId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

This would require Firebase Authentication to be set up for your app. 