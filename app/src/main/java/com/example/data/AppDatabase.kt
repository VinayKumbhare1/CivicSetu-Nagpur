package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.CivicComplaint
import com.example.model.ComplaintStatus
import com.example.model.ComplaintUrgency
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [CivicComplaint::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun complaintDao(): ComplaintDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "civicsetu_nagpur.db"
                ).addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.complaintDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: ComplaintDao) {
            val now = System.currentTimeMillis()
            val initialList = listOf(
                CivicComplaint(
                    id = "NMC-2026-WZ-1042",
                    title = "Deep dangerous pothole near Sitabuldi Flyover Ramp",
                    description = "A deep 2-feet crater has formed right before the Sitabuldi flyover descent near Munje Square. Multiple two-wheelers slipping during peak traffic hours.",
                    categoryId = "ROADS",
                    department = "Roads & Traffic Engineering",
                    zoneNumber = 4,
                    zoneName = "Dhantoli Zone (Zone 4)",
                    wardName = "Sitabuldi",
                    address = "Near Munje Chowk, Sitabuldi Main Road",
                    latitude = 21.1440,
                    longitude = 79.0830,
                    urgency = ComplaintUrgency.HIGH,
                    status = ComplaintStatus.IN_PROGRESS,
                    assignedOfficer = "Er. Milind Vaidya (Road Inspector, Dhantoli)",
                    officerPhone = "0712-2422045",
                    slaHoursTotal = 48,
                    createdAt = now - (14 * 3600 * 1000L),
                    estimatedResolutionTime = now + (34 * 3600 * 1000L),
                    upvotes = 38,
                    isUpvotedByMe = true,
                    statusUpdates = "Work order dispatched to hot-mix asphalt crew. Repair in progress."
                ),
                CivicComplaint(
                    id = "NMC-2026-WZ-1043",
                    title = "High pressure water pipe rupture at Trimurti Nagar Ring Road",
                    description = "Major 300mm drinking water supply line burst near Orange City Hospital junction. Thousands of liters clean water wasting onto the highway.",
                    categoryId = "WATER_SUPPLY",
                    department = "Nagpur Water Works (OCW-NMC)",
                    zoneNumber = 1,
                    zoneName = "Laxmi Nagar Zone (Zone 1)",
                    wardName = "Trimurti Nagar",
                    address = "Ring Road Junction, Near Trimurti Nagar Chowk",
                    latitude = 21.1165,
                    longitude = 79.0520,
                    urgency = ComplaintUrgency.HIGH,
                    status = ComplaintStatus.OFFICER_ASSIGNED,
                    assignedOfficer = "Er. Aniket Joshi (OCW Executive Engineer)",
                    officerPhone = "1800-233-3764",
                    slaHoursTotal = 12,
                    createdAt = now - (3 * 3600 * 1000L),
                    estimatedResolutionTime = now + (9 * 3600 * 1000L),
                    upvotes = 52,
                    isUpvotedByMe = false,
                    statusUpdates = "Isolation valve shut down. Excavation team on site."
                ),
                CivicComplaint(
                    id = "NMC-2026-WZ-1044",
                    title = "Garbage dump accumulating near Sakkardara Lake Promenade",
                    description = "Solid waste overflowing from municipal containers onto walking promenade. Foul odor and stray cattle obstructing morning walkers.",
                    categoryId = "GARBAGE",
                    department = "Solid Waste Management (SWM)",
                    zoneNumber = 5,
                    zoneName = "Nehru Nagar Zone (Zone 5)",
                    wardName = "Sakkardara",
                    address = "Sakkardara Lake West Bank, Nehru Nagar",
                    latitude = 21.1230,
                    longitude = 79.1190,
                    urgency = ComplaintUrgency.MEDIUM,
                    status = ComplaintStatus.SUBMITTED,
                    assignedOfficer = "Shri. Rajesh Patil (Zonal Sanitation Inspector)",
                    officerPhone = "0712-2710156",
                    slaHoursTotal = 24,
                    createdAt = now - (6 * 3600 * 1000L),
                    estimatedResolutionTime = now + (18 * 3600 * 1000L),
                    upvotes = 19,
                    isUpvotedByMe = false,
                    statusUpdates = "Assigned to Morning Sanitation Compactor Route #7"
                ),
                CivicComplaint(
                    id = "NMC-2026-WZ-1045",
                    title = "All 8 LED street lights non-functional along Gokulpeth Market Road",
                    description = "Entire stretch from Shankar Nagar Square to Gokulpeth Bazaar is pitch dark at night. Safety hazard for women commuters and market shoppers.",
                    categoryId = "STREETLIGHTS",
                    department = "Electrical & Lighting Dept",
                    zoneNumber = 2,
                    zoneName = "Dharampeth Zone (Zone 2)",
                    wardName = "Gokulpeth",
                    address = "Gokulpeth Market Road, Dharampeth",
                    latitude = 21.1410,
                    longitude = 79.0620,
                    urgency = ComplaintUrgency.MEDIUM,
                    status = ComplaintStatus.RESOLVED,
                    assignedOfficer = "Er. Suresh Gaikwad (Electrical Engineer)",
                    officerPhone = "0712-2531602",
                    slaHoursTotal = 24,
                    createdAt = now - (36 * 3600 * 1000L),
                    estimatedResolutionTime = now - (10 * 3600 * 1000L),
                    upvotes = 27,
                    isUpvotedByMe = false,
                    resolutionRemarks = "Feeder box MCB trip repaired and 4 burned LED fixtures replaced.",
                    statusUpdates = "Completed & Verified by Ward Inspector with night illumination proof."
                ),
                CivicComplaint(
                    id = "NMC-2026-WZ-1046",
                    title = "Open storm drainage chamber overflowing at Reshimbagh",
                    description = "Gutter choked with plastic waste near Reshimbagh Ground gate #3. Dark sewage spilling on street during morning sports practice.",
                    categoryId = "SEWAGE",
                    department = "Drainage & Sewerage Dept",
                    zoneNumber = 3,
                    zoneName = "Hanuman Nagar Zone (Zone 3)",
                    wardName = "Reshimbagh",
                    address = "Reshimbagh Ground Gate 3, Hanuman Nagar",
                    latitude = 21.1245,
                    longitude = 79.0995,
                    urgency = ComplaintUrgency.HIGH,
                    status = ComplaintStatus.IN_PROGRESS,
                    assignedOfficer = "Er. Hemant Kulkarni (Drainage Cell)",
                    officerPhone = "0712-2744318",
                    slaHoursTotal = 24,
                    createdAt = now - (10 * 3600 * 1000L),
                    estimatedResolutionTime = now + (14 * 3600 * 1000L),
                    upvotes = 44,
                    isUpvotedByMe = false,
                    statusUpdates = "Suction jetting vehicle deployed to clear blockage."
                ),
                CivicComplaint(
                    id = "NMC-2026-WZ-1047",
                    title = "Large Gulmohar branch hanging precariously over Sadar Mount Road",
                    description = "Heavy dry tree limb cracked after heavy thunderstorm, hanging over high-voltage electrical wires near Sadar Post Office.",
                    categoryId = "GARDENS_TREES",
                    department = "Garden & Tree Authority",
                    zoneNumber = 10,
                    zoneName = "Mangalwari Zone (Zone 10)",
                    wardName = "Sadar",
                    address = "Opposite Head Post Office, Sadar Mount Road",
                    latitude = 21.1620,
                    longitude = 79.0805,
                    urgency = ComplaintUrgency.HIGH,
                    status = ComplaintStatus.OFFICER_ASSIGNED,
                    assignedOfficer = "Shri. Sachin Sonwane (Garden Superintendent)",
                    officerPhone = "0712-2591244",
                    slaHoursTotal = 48,
                    createdAt = now - (8 * 3600 * 1000L),
                    estimatedResolutionTime = now + (40 * 3600 * 1000L),
                    upvotes = 15,
                    isUpvotedByMe = false,
                    statusUpdates = "Hydraulic cherry-picker team scheduled for trimming."
                )
            )
            dao.insertAll(initialList)
        }
    }
}
