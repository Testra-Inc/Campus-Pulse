package com.example.data

object CampusSeedData {

    val anonymousAliases = listOf(
        "SleepyOwl42",
        "CanteenCritics",
        "MidnightMaggi",
        "WifiGhost99",
        "LibraryPhantom",
        "ChaiOverflow",
        "LabCoatRebel",
        "QuantumNapper",
        "HostelBScout",
        "NeonSamosa"
    )

    fun defaultDemoProfile(): StudentProfile = StudentProfile(
        email = "aarav.sharma@nexus.edu",
        displayName = "Aarav S.",
        anonymousAlias = "SleepyOwl42",
        universityName = "Nexus Tech University",
        isDemo = true
    )

    fun initialStudyRooms(selfName: String = "Aarav S."): List<StudyRoom> {
        val selfInitials = selfName.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { "ME" }

        return listOf(
            StudyRoom(
                id = "room_ds_c",
                name = "Data Structures & C Lab",
                courseCode = "CS201",
                topic = "Linked Lists, Double Pointers & AVL Rotations",
                activeCount = 18,
                peers = listOf(
                    StudyPeer("p1", selfName, selfInitials, "You", 0xFF22D3EE, isSpeaking = false, isSelf = true),
                    StudyPeer("p2", "Maya K.", "MK", "CS '27", 0xFF6366F1, isSpeaking = true),
                    StudyPeer("p3", "Rohan V.", "RV", "Lab TA", 0xFF818CF8, isSpeaking = false),
                    StudyPeer("p4", "Zara L.", "ZL", "CS '27", 0xFF38BDF8, isSpeaking = false),
                    StudyPeer("p5", "Dev P.", "DP", "ECE '26", 0xFFA78BFA, isSpeaking = false)
                ),
                messages = listOf(
                    StudyMessage(
                        id = "m_ds_1",
                        senderName = "Maya K.",
                        senderInitials = "MK",
                        content = "Anyone else getting a segfault in Lab 6 when deleting the head node of a doubly linked list? My `prev` pointer stays dangling.",
                        timestamp = "8:14 PM",
                        accentHex = 0xFF6366F1
                    ),
                    StudyMessage(
                        id = "m_ds_2",
                        senderName = "Rohan V.",
                        senderInitials = "RV",
                        content = "Check if you passed `Node **head` instead of `Node *head`. If you only pass a single pointer, mutating `head = head->next` never updates the caller's root!",
                        timestamp = "8:16 PM",
                        accentHex = 0xFF818CF8
                    ),
                    StudyMessage(
                        id = "m_ds_3",
                        senderName = "Zara L.",
                        senderInitials = "ZL",
                        content = "Also don't forget to set `(*head)->prev = NULL` after advancing head, ONLY if `*head != NULL` (single-node edge case).",
                        timestamp = "8:17 PM",
                        isVoiceTranscript = true,
                        accentHex = 0xFF38BDF8
                    ),
                    StudyMessage(
                        id = "m_ds_4",
                        senderName = "Dev P.",
                        senderInitials = "DP",
                        content = "Wait for AVL trees — when balance factor is +2 and left child is -1, do we do Left-Right rotation by rotating left on the child first, then right on root?",
                        timestamp = "8:19 PM",
                        accentHex = 0xFFA78BFA
                    )
                ),
                simulatedLines = listOf(
                    "Maya K." to "Wait, if I free `temp` before assigning `*head = (*head)->next`, Valgrind screams invalid read — should I save `Node *next = (*head)->next` first?",
                    "Rohan V." to "Tip for Friday's viva: Prof always asks the worst-case height of an AVL tree — remember it's strictly bounded by 1.44 * log2(n).",
                    "Zara L." to "Just ran Valgrind with `--leak-check=full` and zero bytes lost! Double pointers finally clicked."
                )
            ),
            StudyRoom(
                id = "room_discrete_math",
                name = "Discrete Math Exam Prep",
                courseCode = "MA204",
                topic = "Pigeonhole Principle, Graph Coloring & Strong Induction",
                activeCount = 15,
                peers = listOf(
                    StudyPeer("dm1", selfName, selfInitials, "You", 0xFF22D3EE, isSpeaking = false, isSelf = true),
                    StudyPeer("dm2", "Nikhil R.", "NR", "Math '26", 0xFF818CF8, isSpeaking = true),
                    StudyPeer("dm3", "Chloe T.", "CT", "CS '27", 0xFF38BDF8, isSpeaking = false),
                    StudyPeer("dm4", "Ishaan M.", "IM", "AI '27", 0xFF6366F1, isSpeaking = false)
                ),
                messages = listOf(
                    StudyMessage(
                        id = "m_dm_1",
                        senderName = "Nikhil R.",
                        senderInitials = "NR",
                        content = "Stuck on Past Paper Q4: Prove that among any 5 points inside an equilateral triangle of side length 2, two points are at most distance 1 apart.",
                        timestamp = "7:50 PM",
                        accentHex = 0xFF818CF8
                    ),
                    StudyMessage(
                        id = "m_dm_2",
                        senderName = "Chloe T.",
                        senderInitials = "CT",
                        content = "Connect the midpoints of all 3 sides! That splits the triangle into 4 smaller equilateral triangles of side length 1.",
                        timestamp = "7:52 PM",
                        accentHex = 0xFF38BDF8
                    ),
                    StudyMessage(
                        id = "m_dm_3",
                        senderName = "Ishaan M.",
                        senderInitials = "IM",
                        content = "Ohhh! 5 points (pigeons) in 4 sub-triangles (holes) -> at least 2 fall in the same sub-triangle, max distance = 1. What about chromatic number of a bipartite graph?",
                        timestamp = "7:55 PM",
                        isVoiceTranscript = true,
                        accentHex = 0xFF6366F1
                    )
                ),
                simulatedLines = listOf(
                    "Nikhil R." to "Remember Euler's formula for connected planar graphs: V - E + F = 2, and if it's triangle-free then E <= 2V - 4.",
                    "Chloe T." to "For strong induction on postage stamps (3c and 5c), how many base cases do we need? Three consecutive ones: 8, 9, and 10!",
                    "Ishaan M." to "Wait, is every tree 2-colorable as long as it has at least one edge? Yes because trees have no odd cycles!"
                )
            ),
            StudyRoom(
                id = "room_hackathon",
                name = "Hackathon Brainstorm",
                courseCode = "HACK26",
                topic = "36-Hr PulseHack • Demo Pitch & Architecture",
                activeCount = 9,
                peers = listOf(
                    StudyPeer("hk1", selfName, selfInitials, "You", 0xFF22D3EE, isSpeaking = false, isSelf = true),
                    StudyPeer("hk2", "Sanya B.", "SB", "Design", 0xFFEC4899, isSpeaking = false),
                    StudyPeer("hk3", "Liam W.", "LW", "ML Eng", 0xFF38BDF8, isSpeaking = true),
                    StudyPeer("hk4", "Kabir D.", "KD", "Mobile", 0xFF10B981, isSpeaking = false)
                ),
                messages = listOf(
                    StudyMessage(
                        id = "m_hk_1",
                        senderName = "Sanya B.",
                        senderInitials = "SB",
                        content = "Judges only give us 3 minutes for the live demo. We need one killer interaction right on screen 1 so nobody looks at their phone.",
                        timestamp = "9:02 PM",
                        accentHex = 0xFFEC4899
                    ),
                    StudyMessage(
                        id = "m_hk_2",
                        senderName = "Liam W.",
                        senderInitials = "LW",
                        content = "What if we show real-time campus shuttle ETA crowd-sourcing plus a Gemini route optimizer for rainy-day covered walkways?",
                        timestamp = "9:04 PM",
                        accentHex = 0xFF38BDF8
                    ),
                    StudyMessage(
                        id = "m_hk_3",
                        senderName = "Kabir D.",
                        senderInitials = "KD",
                        content = "Love it! Let's make sure we have pre-loaded realistic data and a 1-tap reset button before the finals panel walks over.",
                        timestamp = "9:05 PM",
                        accentHex = 0xFF10B981
                    )
                ),
                simulatedLines = listOf(
                    "Sanya B." to "Should we lead with the user pain point in the first 15 seconds and jump straight into the live mobile prototype?",
                    "Liam W." to "Let's test our structured JSON schema prompt so latency stays under 2 seconds during the pitch!",
                    "Kabir D." to "Added smooth spring transitions and ambient glow — the dark obsidian contrast looks insane under auditorium lights."
                )
            )
        )
    }

    fun initialTeaMessages(): List<TeaMessage> = listOf(
        TeaMessage(
            id = "tea_1",
            alias = "CanteenCritics",
            avatarColorHex = 0xFFF59E0B,
            content = "Hot take: Night Canteen's Perry-Perry Cheese Maggi at 1:30 AM has carried more GPAs than the entire central library combined.",
            timestamp = "9:12 PM",
            shieldStatus = ShieldStatus.SAFE,
            reactions = mapOf("🔥" to 19, "😂" to 11, "💡" to 4)
        ),
        TeaMessage(
            id = "tea_2",
            alias = "WifiGhost99",
            avatarColorHex = 0xFFEC4899,
            content = "Heard someone in [REDACTED] accidentally broadcasted their Spotify heartbreak playlist on the Block C lecture hall Bluetooth speaker during quiz review 💀",
            timestamp = "9:15 PM",
            shieldStatus = ShieldStatus.REDACTED,
            redactedReason = "Protected a specific hostel room number to prevent student doxxing.",
            redactedCategories = listOf("Hostel Room"),
            reactions = mapOf("😂" to 34, "🤯" to 14)
        ),
        TeaMessage(
            id = "tea_3",
            alias = "LibraryPhantom",
            avatarColorHex = 0xFFA855F7,
            content = "PSA: The 3rd floor silent glass pods actually have working AC again — AND the espresso vending machine near the stairwell is dispensing double shots by mistake.",
            timestamp = "9:18 PM",
            shieldStatus = ShieldStatus.SAFE,
            reactions = mapOf("🔥" to 27, "💡" to 22)
        ),
        TeaMessage(
            id = "tea_4",
            alias = "ChaiOverflow",
            avatarColorHex = 0xFF38BDF8,
            content = "Rumor says the PulseFest headliner is an indie synth-pop duo and early-bird passes drop tomorrow at noon. My wallet is already crying.",
            timestamp = "9:21 PM",
            shieldStatus = ShieldStatus.SAFE,
            reactions = mapOf("🤯" to 18, "🔥" to 15)
        ),
        TeaMessage(
            id = "tea_5",
            alias = "MidnightMaggi",
            avatarColorHex = 0xFF10B981,
            content = "Whoever left sticky notes saying 'You got this!' on every monitor in CS Lab 3 before the midsem — absolute campus legend.",
            timestamp = "9:24 PM",
            shieldStatus = ShieldStatus.SAFE,
            reactions = mapOf("🔥" to 41, "💡" to 9)
        )
    )

    fun initialCampusPosts(): List<CampusPost> = listOf(
        CampusPost(
            id = "post_1",
            title = "Best chill open electives for Spring Semester? (High learning, low burnout)",
            body = "Taking OS + Computer Networks next sem so I need an open elective that's genuinely interesting without 3 surprise lab exams. Hearing great things about Design Thinking (HU310) and Intro to Astronomy (PH208). Thoughts?",
            author = "Ananya_CS27",
            authorYear = "Junior • CSE",
            flair = PostFlair.ELECTIVES,
            timestamp = "2h ago",
            upvotes = 84,
            comments = listOf(
                CampusComment(
                    id = "c_1_1",
                    author = "Vikram_EE26",
                    authorTag = "Senior",
                    content = "Take Intro to Astronomy (PH208) hands down! Prof. Mehta hosts rooftop telescope nights twice a month and grading is 50% project-based.",
                    timestamp = "1h ago",
                    upvotes = 42,
                    replies = listOf(
                        CampusComment(
                            id = "c_1_1_r1",
                            author = "Meera_DS27",
                            authorTag = "Junior",
                            content = "Seconding PH208! Seats fill up in 90 seconds during portal registration though, so pre-load the course code.",
                            timestamp = "48m ago",
                            upvotes = 19
                        )
                    )
                ),
                CampusComment(
                    id = "c_1_2",
                    author = "Tanvi_Des26",
                    authorTag = "Senior",
                    content = "Design Thinking (HU310) is super chill too — zero rote memorization, just weekly studio prototypes and a fun final showcase.",
                    timestamp = "52m ago",
                    upvotes = 27
                )
            )
        ),
        CampusPost(
            id = "post_2",
            title = "Block B Hostel Wi-Fi fix — jumped from 4 Mbps to 180 Mbps!",
            body = "If your laptop keeps dropping Eduroam in Block B wings 2 and 3, switch your DNS to 1.1.1.1 and forget the legacy 'Campus_2.4G' SSID so it locks onto the new 5GHz Wi-Fi 6 access points installed last weekend.",
            author = "PacketNinja",
            authorYear = "Sophomore • IT",
            flair = PostFlair.HOSTEL_MESS,
            timestamp = "4h ago",
            upvotes = 136,
            comments = listOf(
                CampusComment(
                    id = "c_2_1",
                    author = "Rishi_ME27",
                    authorTag = "Sophomore",
                    content = "Bro you literally saved my Git push 3 minutes before the deadline. Also the LAN port in Block B study room works at 900 Mbps if you bring a USB-C ethernet adapter.",
                    timestamp = "3h ago",
                    upvotes = 31
                )
            )
        ),
        CampusPost(
            id = "post_3",
            title = "PulseFest '26 Official Dates + Early Bird Pass Drop Info",
            body = "Cultural council just confirmed PulseFest runs March 14–16 at the Main Amphitheater! Day 1 is Battle of Bands + Drone Light Show, Day 2 is 36-hour PulseHack + Indie Synth Headliner, Day 3 is EDM Night. Verified .edu student passes open tomorrow 12:00 PM at ₹299.",
            author = "PulseCrew_Official",
            authorYear = "Fest Core Team",
            flair = PostFlair.EVENTS,
            timestamp = "5h ago",
            upvotes = 212,
            comments = listOf(
                CampusComment(
                    id = "c_3_1",
                    author = "Karan_Audio",
                    authorTag = "Music Club",
                    content = "Drone show rehearsal is tonight at 10 PM near the football ground if anyone wants a sneak peek!",
                    timestamp = "4h ago",
                    upvotes = 58
                ),
                CampusComment(
                    id = "c_3_2",
                    author = "Diya_AI28",
                    authorTag = "Freshman",
                    content = "Do PulseHack participants get complimentary fest passes? Yes, confirmed on the student portal!",
                    timestamp = "2h ago",
                    upvotes = 24
                )
            )
        ),
        CampusPost(
            id = "post_4",
            title = "Unbiased Tier List of Every Late-Night Food Spot on Campus",
            body = "Tested everything open past 11 PM during midsem week:\n• S-Tier: Night Canteen Cheese Maggi + Hazelnut Cold Coffee (open till 2:30 AM)\n• A-Tier: Gate 2 Roll Express Paneer Tikka Wrap (best value under ₹90)\n• B-Tier: Mess Late Dinner Paratha counter (great when fresh, mid after midnight)\n• Skip: Vending machine stale croissants.",
            author = "MidnightFoodie",
            authorYear = "Senior • BioTech",
            flair = PostFlair.HOSTEL_MESS,
            timestamp = "7h ago",
            upvotes = 164,
            comments = listOf(
                CampusComment(
                    id = "c_4_1",
                    author = "Sam_CS26",
                    authorTag = "Senior",
                    content = "Add the Library Basement Espresso machine to S-Tier, ₹25 iced americano keeps the entire 3rd floor alive.",
                    timestamp = "6h ago",
                    upvotes = 49
                )
            )
        ),
        CampusPost(
            id = "post_5",
            title = "CS201 Data Structures Lab Viva: Exact Topics Prof. Rao Asked Our Batch",
            body = "Just finished our lab viva! Sharing so Batch B doesn't panic: (1) Why pass `Node **` for head insertion/deletion, (2) Time complexity of building a binary heap is O(n) not O(n log n), (3) Difference between Left-Right vs Right-Left AVL rotations, and (4) Running Valgrind to catch memory leaks.",
            author = "PointerWhisperer",
            authorYear = "Sophomore • CSE",
            flair = PostFlair.ACADEMICS,
            timestamp = "9h ago",
            upvotes = 193,
            comments = listOf(
                CampusComment(
                    id = "c_5_1",
                    author = "Neha_CS27",
                    authorTag = "Sophomore",
                    content = "Absolute lifesaver! We're actually practicing double pointers & AVL rotations in the CS201 Study Room right now if anyone wants to join.",
                    timestamp = "7h ago",
                    upvotes = 37
                )
            )
        ),
        CampusPost(
            id = "post_6",
            title = "Confession: I accidentally walked into a PhD Quantum Seminar for free pizza and stayed 2 hours",
            body = "Saw 'Free Wood-Fired Pizza + Quantum Error Correction' on the Academic Block 4 screen. Thought it was an undergrad club mixer. Ended up nodding seriously while sitting next to the Dean for 120 minutes. Honestly learned what a qubit stabilizer is though.",
            author = "AnonConfessor",
            authorYear = "Verified Student",
            flair = PostFlair.CONFESSIONS,
            timestamp = "12h ago",
            upvotes = 247,
            comments = listOf(
                CampusComment(
                    id = "c_6_1",
                    author = "QuantumGrads",
                    authorTag = "PhD Scholar",
                    content = "Haha we noticed! You asked a surprisingly solid question about surface codes at the end — come back next Thursday, we're ordering garlic knots too.",
                    timestamp = "10h ago",
                    upvotes = 91
                )
            )
        ),
        CampusPost(
            id = "post_7",
            title = "Best quiet study spots during exam week when the 2nd floor library is packed?",
            body = "Central Library 2nd floor hits 100% capacity by 9 AM. Where are the hidden quiet gems with power outlets and fast Wi-Fi?",
            author = "ExamGrinder26",
            authorYear = "Junior • ECE",
            flair = PostFlair.ACADEMICS,
            timestamp = "1d ago",
            upvotes = 118,
            comments = listOf(
                CampusComment(
                    id = "c_7_1",
                    author = "Aarohi_Arch26",
                    authorTag = "Senior",
                    content = "Library 3rd floor silent glass pods (bookable in 2-hour slots, AC just got fixed!) and the Architecture Courtyard terrace after 5 PM — power strips under every bench.",
                    timestamp = "20h ago",
                    upvotes = 63
                )
            )
        )
    )
}
