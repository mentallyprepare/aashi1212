package com.mentallyprepare.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseInitializer {

    suspend fun seedDatabaseIfEmpty(context: Context) {
        val database = AppDatabase.getDatabase(context)
        val dao = database.mentallyPrepareDao()

        withContext(Dispatchers.IO) {
            val potentialPartners = dao.getAllPotentialPartners()
            if (potentialPartners.isEmpty()) {
                val partner1 = User(
                    id = 101,
                    email = "malvika@stxaviers.edu",
                    name = "Malvika Sen",
                    college = "St. Xavier's College",
                    year = "3rd Year",
                    gender = "Female",
                    matchPreference = "All",
                    archetype = "Protector",
                    isVerified = true,
                    isOnboarded = true,
                    isMatched = false,
                    matchedUserId = 0,
                    revealChoice = "firstName",
                    partnerRevealChoice = "anonymous"
                )

                val partner2 = User(
                    id = 102,
                    email = "rohan@iitb.ac.in",
                    name = "Rohan Mehta",
                    college = "IIT Bombay",
                    year = "2nd Year",
                    gender = "Male",
                    matchPreference = "All",
                    archetype = "Connector",
                    isVerified = true,
                    isOnboarded = true,
                    isMatched = false,
                    matchedUserId = 0,
                    revealChoice = "nameCollege",
                    partnerRevealChoice = "anonymous"
                )

                val partner3 = User(
                    id = 103,
                    email = "anjali@nift.ac.in",
                    name = "Anjali Rao",
                    college = "NIFT Bangalore",
                    year = "4th Year",
                    gender = "Female",
                    matchPreference = "All",
                    archetype = "Performer",
                    isVerified = true,
                    isOnboarded = true,
                    isMatched = false,
                    matchedUserId = 0,
                    revealChoice = "socialHandles",
                    partnerRevealChoice = "anonymous"
                )

                dao.insertUser(partner1)
                dao.insertUser(partner2)
                dao.insertUser(partner3)

                // Malvika's Entries
                dao.insertEntry(JournalEntry(userId = 101, day = 1, mood = "Silent Calm", content = "I hide my profound exhaustion. Everyone at St. Xavier's thinks I'm this powerhouse organizer, but at night I feel like fragile glass.", prompt = "Describe a part of yourself that you regularly hide from close friends."))
                dao.insertEntry(JournalEntry(userId = 101, day = 2, mood = "Deep Reflection", content = "My 3am thought is that maybe I only love organizing social events because my own head is so cluttered. It's a desperate control thing.", prompt = "What is a 3am thought you've had recently but haven't said out loud?"))
                dao.insertEntry(JournalEntry(userId = 101, day = 3, mood = "Overwhelmed", content = "I'd tell my parents that their high expectations are slowly crushing my interest in psychology. I just want to breathe without grades being attached.", prompt = "If you could tell someone in your family the raw truth about your academic stress, what would it sound like?"))
                dao.insertEntry(JournalEntry(userId = 101, day = 4, mood = "Silent Calm", content = "I finally finished a complex reading assignment without crying or breaking down, but that's not something you brag about, is it?", prompt = "When was the last time you were proud of yourself but felt awkward showing it?"))
                dao.insertEntry(JournalEntry(userId = 101, day = 5, mood = "Seeking Connection", content = "Loneliness on Sunday nights is hearing the distant hostel chatter, knowing there are hundreds of people near, but feeling entirely separated by brick walls.", prompt = "What does loneliness feel like to you on a Sunday evening?"))
                dao.insertEntry(JournalEntry(userId = 101, day = 6, mood = "Deep Reflection", content = "In high school, my best friend drifted away when she joined a new sports club. It still hurts because we never actually fought. We just became strangers.", prompt = "Tell me about a friendship drift that still lingers in your mind."))
                dao.insertEntry(JournalEntry(userId = 101, day = 7, mood = "Silent Calm", content = "My promise to myself: I will stop pretending that I am okay when I feel hollow. I will sleep when I'm tired instead of scrolling.", prompt = "Write down a promise you want to make to yourself for the next two weeks."))
                for (d in 8..21) {
                    dao.insertEntry(JournalEntry(userId = 101, day = d, mood = "Deep Reflection", content = "Reflecting on vulnerability, practicing small honest breaks, and choosing peace over performing. I feel so glad you are here listening.", prompt = "Day $d Reflection Prompts"))
                }
 
                // Rohan's Entries
                dao.insertEntry(JournalEntry(userId = 102, day = 1, mood = "Seeking Connection", content = "I hide my deep social anxiety. Everyone at IIT thinks of me as the funny jester, but my hands literally shake in campus gatherings.", prompt = "Describe a part of yourself that you regularly hide from close friends."))
                dao.insertEntry(JournalEntry(userId = 102, day = 2, mood = "Seeking Connection", content = "Will I ever find friends who like me for my quiet, slow side? Or do I always have to play the energetic jester to stay included?", prompt = "What is a 3am thought you've had recently but haven't said out loud?"))
                dao.insertEntry(JournalEntry(userId = 102, day = 3, mood = "Overwhelmed", content = "I don't want to code in front of a keyboard for the rest of my life. I want to build physical wooden boxes. They would think I lost my sanity.", prompt = "If you could tell someone in your family the raw truth about your academic stress, what would it sound like?"))
                for (d in 4..21) {
                    dao.insertEntry(JournalEntry(userId = 102, day = d, mood = "Seeking Connection", content = "Rohan's Day $d exchange response. I really appreciate how you read my thoughts. It makes Sunday evenings a lot easier.", prompt = "Day $d Response"))
                }
 
                // Anjali's Entries
                dao.insertEntry(JournalEntry(userId = 103, day = 1, mood = "Deep Reflection", content = "I hide the constant feeling that my designs are derivative. Everyone compliments my portfolio, but inside I feel like an imposter copycat.", prompt = "Describe a part of yourself that you regularly hide from close friends."))
                dao.insertEntry(JournalEntry(userId = 103, day = 2, mood = "Deep Reflection", content = "At 3am, I watch the city lights of Bangalore. I look at all the windows and wonder if anyone inside is also awake holding a drawing pen.", prompt = "What is a 3am thought you've had recently but haven't said out loud?"))
                dao.insertEntry(JournalEntry(userId = 103, day = 3, mood = "Overwhelmed", content = "I feel like I'm wasting my parents' money on fashion design when some days I just want to write miniature poems.", prompt = "If you could tell someone in your family the raw truth about your academic stress, what would it sound like?"))
                for (d in 4..21) {
                    dao.insertEntry(JournalEntry(userId = 103, day = d, mood = "Deep Reflection", content = "Anjali's Day $d letter: The sketchbooks are full, but my mind is finally slowing down. Writing to you makes me feel truly witnessed.", prompt = "Day $d Response"))
                }
            }

            // Seed initial public whispers
            dao.insertSilentLine(SilentLine(authorName = "QuietMind", content = "I wish someone would tell me I'm doing fine even when I'm failing calculus."))
            dao.insertSilentLine(SilentLine(authorName = "Stargazer", content = "Hostel tea at 2 AM is the only time I feel completely in control of my quiet life."))
            dao.insertSilentLine(SilentLine(authorName = "Dreamweaver", content = "We live in the same hostel room, yet we speak exclusively through memes because silence is too intimate."))
            dao.insertSilentLine(SilentLine(authorName = "SlowSigh", content = "I told my parents I scored an A, but I actually got a C. The knot in my chest won't untie."))
        }
    }
}
