<p align="center">
  <img src="assets/banner.png" alt="CampusPulse: Your University. Your Community. Your AI." width="100%">
</p>

# CampusPulse

**Your University. Your Community. Your AI.**

CampusPulse is a Reddit-style community app built exclusively for the students of one university. Verified students can post questions, share campus news, review canteens and hostels, discuss academics, and vote on what matters, all in one place instead of scattered across five different apps.

## Features

### Campus Feed
The core of the app. A Reddit-like feed where students can:
- Post questions, updates and discussions
- Comment and reply in threads
- Upvote and downvote posts and comments
- Discover events, canteen reviews, hostel info and academic help

### Spill the Tea
An anonymous campus lounge for opinions, experiences and campus gossip, without revealing your identity. AI moderation helps keep it safe by catching personal information and harmful messages.

### Study Rooms
Virtual rooms where students study together, chat about subjects like programming or maths, and get help from an AI tutor.

## AI-powered extras

| Feature | What it does |
| --- | --- |
| AI Tutor | Explains difficult academic topics |
| AI Study Notes | Turns study-room conversations into notes and flashcards |
| AI Safety Shield | Detects and redacts sensitive personal information |
| AI TL;DR | Summarises long discussion threads |
| Campus Hive Mind | Answers campus questions using past student discussions |

## University-only access

Only verified students can join. Sign-up is restricted to university email addresses, which keeps the community private and relevant.

## Run Locally

**Prerequisites:** [Android Studio](https://developer.android.com/studio)

1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device

> Never commit your `.env` file. Keep it listed in `.gitignore` so your API key stays private.

## Vision

CampusPulse aims to be the unofficial digital home of a university:

- **Learn**: study together
- **Connect**: build community
- **Discover**: get AI-powered answers about campus life

---

Built by [Testra-Inc](https://github.com/Testra-Inc).
