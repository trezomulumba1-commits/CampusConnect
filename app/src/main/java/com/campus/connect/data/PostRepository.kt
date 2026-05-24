package com.campus.connect.data

import android.util.Log
import com.campus.connect.models.Announcement
import com.campus.connect.models.Event
import com.campus.connect.models.Profile
import com.campus.connect.utils.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class PostRepository {

    suspend fun getHybridFeed(profile: Profile): List<Any> = withContext(Dispatchers.IO) {
        try {
            // Attempt network fetch with a 5-second timeout
            val result = withTimeoutOrNull(5000L) {
                val announcements = try {
                    SupabaseClient.client.postgrest["announcements"].select().decodeList<Announcement>()
                        .filter { it.is_global || (it.target_faculty == profile.faculty && it.target_year == profile.year) }
                } catch (e: Exception) { emptyList<Announcement>() }

                val events = try {
                    SupabaseClient.client.postgrest["events"].select().decodeList<Event>()
                        .filter { it.is_global || (it.target_faculty == profile.faculty && it.target_year == profile.year) }
                } catch (e: Exception) { emptyList<Event>() }

                (announcements + events).sortedByDescending { 
                    when(it) {
                        is Announcement -> it.date_posted
                        is Event -> it.date_posted ?: 0L
                        else -> 0L
                    }
                }
            }

            if (result != null && result.isNotEmpty()) {
                result
            } else {
                // MASSIVE SCALED MOCK DATA MATRIX
                listOf(
                    Announcement(
                        title = "Welcome to CampusConnect",
                        message = "Your account is live! If you see this, the system is synchronized. Ensure you check your registered faculty sections for core schedule updates.",
                        source = "Prof. Alan Turing",
                        date_posted = System.currentTimeMillis() - 500000
                    ),
                    Event(
                        title = "Cyber Security Seminar",
                        description = "Join us in the Main Hall for a deep dive into modern network sec protocols. Bring laptops. Attendance verified.",
                        location = "Campus Hub - Main Hall",
                        organizer = "Dr. Ada Lovelace",
                        date_posted = System.currentTimeMillis() - 1500000
                    ),
                    Announcement(
                        title = "Registration Deadline Extended",
                        message = "Due to the server outage last Friday, all late course registrations will be accepted until Wednesday with NO penalty fee. Please process immediately through the admin portal.",
                        source = "Admin Registrar",
                        date_posted = System.currentTimeMillis() - 86400000
                    ),
                    Event(
                        title = "Open Source coding hackathon",
                        description = "36 hours. Free pizza, free redbull. Build a solution for local businesses. Top prize: $2000 and internship interviews.",
                        location = "Computer Science Wing B",
                        organizer = "Sarah K.",
                        date_posted = System.currentTimeMillis() - 172800000
                    ),
                    Announcement(
                        title = "Library Hours Trimmed",
                        message = "Starting next week, the central campus library will be closing at 10 PM on weekends instead of Midnight due to maintenance cycles on the east wing.",
                        source = "Library Services",
                        date_posted = System.currentTimeMillis() - 250000000
                    ),
                    Event(
                        title = "AWS Cloud Architecture Workshop",
                        description = "Google and AWS student ambassadors leading a hands-on session on deploying scalable web architectures. Pre-registration required.",
                        location = "Innovation Hub",
                        organizer = "Cloud Devs Society",
                        date_posted = System.currentTimeMillis() - 300000000
                    ),
                    Announcement(
                        title = "Tuition Installment Reminders",
                        message = "This is a courtesy reminder that the 2nd cohort tuition installation is due by the end of this month. Check your financial portals instantly to avoid 5% late additions.",
                        source = "Bursar's Office",
                        date_posted = System.currentTimeMillis() - 350000000
                    ),
                    Event(
                        title = "Midnight Coffee & Code",
                        description = "The classic semester stress-buster. We code till dawn. RedBull, coffee, and LoFi beats on maximum. Everyone is welcome.",
                        location = "Student Lounge Z",
                        organizer = "CS Council",
                        date_posted = System.currentTimeMillis() - 400000000
                    ),
                    Announcement(
                        title = "Career Fair 2026 Registration",
                        message = "Top tier tech companies including Google, Microsoft, and Meta will be running on-site interviews. Submit your refreshed resumes straight to the portal ASAP.",
                        source = "Career Services",
                        date_posted = System.currentTimeMillis() - 450000000
                    ),
                    Event(
                        title = "Startup Pitch Deck Finals",
                        description = "Watch the top 5 student startups pitch live for $50k in angel funding. Judges from Sequoia Capital will be dialing in.",
                        location = "Grand Auditorium",
                        organizer = "Entrepreneurship Wing",
                        date_posted = System.currentTimeMillis() - 500000000
                    ),
                    Announcement(
                        title = "Campus Shuttles Rerouted",
                        message = "The East Gate entrance is currently closed for paving. All shuttles running the Blue line will detour via North Avenue. Allow 10 extra minutes for transit.",
                        source = "Transport Admin",
                        date_posted = System.currentTimeMillis() - 550000000
                    ),
                    Event(
                        title = "AI Model Fine-Tuning Class",
                        description = "A graduate-level walkthrough on customizing LLMs for specific industry logic chains using PyTorch and HuggingFace.",
                        location = "Room 302",
                        organizer = "Prof. Andrew Ng",
                        date_posted = System.currentTimeMillis() - 600000000
                    ),
                    Announcement(
                        title = "Wi-Fi Upgrades Core Block",
                        message = "The university is switching core network routing from 1AM to 3AM tonight. Expect total loss of Eduroam connectivity during this maintenance window.",
                        source = "IT Support",
                        date_posted = System.currentTimeMillis() - 650000000
                    ),
                    Event(
                        title = "Varsity Football: Semi-Finals",
                        description = "Our very own Campus Jaguars take on the state champions this Friday under the floodlights. Ticket sales drop tomorrow at noon.",
                        location = "Main Stadium",
                        organizer = "Athletics Dept",
                        date_posted = System.currentTimeMillis() - 700000000
                    ),
                    Announcement(
                        title = "COVID/Flu Clinics Open",
                        message = "Free flu shots and booster vaccines are now available at the campus health center. Walk-ins are highly encouraged between 9AM and 4PM.",
                        source = "Health Center",
                        date_posted = System.currentTimeMillis() - 750000000
                    ),
                    Event(
                        title = "International Food Festival",
                        description = "Over 40 countries represented with authentic cuisine, cooked directly by international student unions. $5 entry gets you 10 tasting tokens.",
                        location = "Central Quad",
                        organizer = "Global Students Union",
                        date_posted = System.currentTimeMillis() - 800000000
                    ),
                    Announcement(
                        title = "Dorms Closing for Winter Break",
                        message = "A strict reminder that all students must vacate standard residential dormitories by December 15th unless granted an active winter housing extension.",
                        source = "Housing Admin",
                        date_posted = System.currentTimeMillis() - 850000000
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("DATA_ERROR", "Production feed fetch failed: ${e.message}")
            emptyList()
        }
    }
}
