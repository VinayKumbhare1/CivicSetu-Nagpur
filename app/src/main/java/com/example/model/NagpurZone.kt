package com.example.model

data class NagpurZoneInfo(
    val zoneNumber: Int,
    val zoneNameEn: String,
    val zoneNameMr: String,
    val zoneNameHi: String,
    val officeAddress: String,
    val assistantCommissioner: String,
    val contactPhone: String,
    val wards: List<String>,
    val prominentLandmarks: List<String>,
    val centerLat: Double,
    val centerLng: Double
)

object NagpurZonesData {
    val zones = listOf(
        NagpurZoneInfo(
            zoneNumber = 1,
            zoneNameEn = "Laxmi Nagar Zone",
            zoneNameMr = "लक्ष्मीनगर झोन क्र. १",
            zoneNameHi = "लक्ष्मी नगर जोन क्र. १",
            officeAddress = "Near Water Tank, Laxmi Nagar, Nagpur - 440022",
            assistantCommissioner = "Mr. Milind Meshram",
            contactPhone = "0712-2245710",
            wards = listOf("Bajaj Nagar", "Pratap Nagar", "Trimurti Nagar", "Khamla", "Hingna T-Point", "Surendra Nagar", "Deo Nagar"),
            prominentLandmarks = listOf("VNIT Campus", "Trimurti Nagar Square", "Mate Chowk", "Khamla Sindhi Hindi School", "Orange City Hospital"),
            centerLat = 21.1186,
            centerLng = 79.0560
        ),
        NagpurZoneInfo(
            zoneNumber = 2,
            zoneNameEn = "Dharampeth Zone",
            zoneNameMr = "धरमपेठ झोन क्र. २",
            zoneNameHi = "धरमपेठ जोन क्र. २",
            officeAddress = "Gokulpeth Market Complex, Dharampeth, Nagpur - 440010",
            assistantCommissioner = "Mr. Prakash Varhade",
            contactPhone = "0712-2531602",
            wards = listOf("Gokulpeth", "Ram Nagar", "Civil Lines", "Ravinagar", "Shankar Nagar", "Seminary Hills", "Futala"),
            prominentLandmarks = listOf("Futala Lake", "Civil Lines High Court", "Ram Nagar Ground", "Shankar Nagar Square", "Seminary Hills Botanical Garden"),
            centerLat = 21.1458,
            centerLng = 79.0601
        ),
        NagpurZoneInfo(
            zoneNumber = 3,
            zoneNameEn = "Hanuman Nagar Zone",
            zoneNameMr = "हनुमान नगर झोन क्र. ३",
            zoneNameHi = "हनुमान नगर जोन क्र. ३",
            officeAddress = "Near Reshimbagh Ground, Hanuman Nagar, Nagpur - 440009",
            assistantCommissioner = "Mrs. Sushma Mandape",
            contactPhone = "0712-2744318",
            wards = listOf("Reshimbagh", "Ayodhya Nagar", "Manewada", "Tukdoji Chowk", "Medical College Area", "Rambagh", "Siraspeth"),
            prominentLandmarks = listOf("Government Medical College (GMC)", "Reshimbagh Ground", "Tukdoji Putla Chowk", "Manewada Square", "Krida Chowk"),
            centerLat = 21.1215,
            centerLng = 79.0970
        ),
        NagpurZoneInfo(
            zoneNumber = 4,
            zoneNameEn = "Dhantoli Zone",
            zoneNameMr = "धंतोली झोन क्र. ४",
            zoneNameHi = "धंतोली जोन क्र. ४",
            officeAddress = "Opposite Patwardhan Ground, Dhantoli, Nagpur - 440012",
            assistantCommissioner = "Mr. Ghanshyam Pandhare",
            contactPhone = "0712-2422045",
            wards = listOf("Sitabuldi", "Dhantoli", "Congress Nagar", "Rahate Colony", "Lokmat Square", "Chhatrapati Nagar", "Ujjwal Nagar"),
            prominentLandmarks = listOf("Sitabuldi Interchange Metro Station", "Zero Mile Stone Nagpur", "Lokmat Square", "Patwardhan Ground", "Ajni Railway Station"),
            centerLat = 21.1370,
            centerLng = 79.0815
        ),
        NagpurZoneInfo(
            zoneNumber = 5,
            zoneNameEn = "Nehru Nagar Zone",
            zoneNameMr = "नेहरू नगर झोन क्र. ५",
            zoneNameHi = "नेहरू नगर जोन क्र. ५",
            officeAddress = "Nandanvan Main Road, Nehru Nagar, Nagpur - 440009",
            assistantCommissioner = "Mr. Harish Raut",
            contactPhone = "0712-2710156",
            wards = listOf("Nandanvan", "Sakkardara", "Dighori", "Tajbagh", "Kharbi", "Gurudev Nagar", "Bhande Plot"),
            prominentLandmarks = listOf("Sakkardara Lake & Garden", "Tajbagh Dargah", "KDK College of Engineering", "Dighori Naka", "Bada Tajbagh"),
            centerLat = 21.1250,
            centerLng = 79.1240
        ),
        NagpurZoneInfo(
            zoneNumber = 6,
            zoneNameEn = "Gandhibagh Zone",
            zoneNameMr = "गांधीबाग झोन क्र. ६",
            zoneNameHi = "गांधीबाग जोन क्र. ६",
            officeAddress = "Near Gandhi Sagar Lake, Mahal, Nagpur - 440018",
            assistantCommissioner = "Mr. Ashok Patil",
            contactPhone = "0712-2722143",
            wards = listOf("Mahal", "Badkas Chowk", "Itwari", "Tilak Statue", "Bhaldarpura", "Gandhibagh", "Kalyaneshwar"),
            prominentLandmarks = listOf("Gandhi Sagar Lake (Shukrawari Talao)", "Mahal Kotwali", "Badkas Chowk", "Kalyaneshwar Mandir", "Itwari Wholesale Cloth Market"),
            centerLat = 21.1465,
            centerLng = 79.1022
        ),
        NagpurZoneInfo(
            zoneNumber = 7,
            zoneNameEn = "Satranjipura Zone",
            zoneNameMr = "सतरंजीपुरा झोन क्र. ७",
            zoneNameHi = "सतरंजीपुरा जोन क्र. ७",
            officeAddress = "Near Itwari Railway Station Road, Satranjipura, Nagpur - 440002",
            assistantCommissioner = "Mr. Vijay Humne",
            contactPhone = "0712-2766320",
            wards = listOf("Satranjipura", "Shanti Nagar", "Mehbubpura", "Lalganj", "Maskasath", "Dahi Bazaar"),
            prominentLandmarks = listOf("Itwari Railway Station", "Shanti Nagar Colony", "Maskasath Market", "Lalganj Police Chowki"),
            centerLat = 21.1610,
            centerLng = 79.1120
        ),
        NagpurZoneInfo(
            zoneNumber = 8,
            zoneNameEn = "Lakadganj Zone",
            zoneNameMr = "लकडगंज झोन क्र. ८",
            zoneNameHi = "लकड़गंज जोन क्र. ८",
            officeAddress = "Garoba Maidan, Lakadganj, Nagpur - 440008",
            assistantCommissioner = "Mrs. Sadhana Patil",
            contactPhone = "0712-2761805",
            wards = listOf("Wardhaman Nagar", "Garoba Maidan", "Pardi", "Kalamna Market", "Lakadganj", "Chhapru Nagar"),
            prominentLandmarks = listOf("Kalamna APMC Market", "Garoba Maidan", "Wardhaman Nagar CA Road", "Pardi Flyover", "Surya Mandir Pardi"),
            centerLat = 21.1512,
            centerLng = 79.1380
        ),
        NagpurZoneInfo(
            zoneNumber = 9,
            zoneNameEn = "Ashi Nagar Zone",
            zoneNameMr = "आशी नगर झोन क्र. ९",
            zoneNameHi = "आशी नगर जोन क्र. ९",
            officeAddress = "Near Kamal Chowk, Ashi Nagar, Nagpur - 440017",
            assistantCommissioner = "Mr. Rajesh Karade",
            contactPhone = "0712-2640234",
            wards = listOf("Vaishali Nagar", "Panchpaoli", "Teka Naka", "Kapil Nagar", "Kamal Chowk", "Yashodhara Nagar"),
            prominentLandmarks = listOf("Dragon Palace Road", "Kamal Chowk", "Panchpaoli Flyover", "Teka Naka", "Dr. Ambedkar Hospital"),
            centerLat = 21.1730,
            centerLng = 79.1050
        ),
        NagpurZoneInfo(
            zoneNumber = 10,
            zoneNameEn = "Mangalwari Zone",
            zoneNameMr = "मंगळवारी झोन क्र. १०",
            zoneNameHi = "मंगळवारी जोन क्र. १०",
            officeAddress = "Koradi Road, Sadar, Mangalwari, Nagpur - 440001",
            assistantCommissioner = "Mr. Sanjay Kamble",
            contactPhone = "0712-2591244",
            wards = listOf("Sadar", "Chaoni", "Koradi Road", "Mankapur", "Gittikhadan", "Friends Colony", "Jaripatka"),
            prominentLandmarks = listOf("Mankapur Indoor Sports Stadium", "Sadar Mount Road", "Koradi Highway Toll", "Jaripatka Main Market", "Gittikhadan Lake"),
            centerLat = 21.1810,
            centerLng = 79.0760
        )
    )

    fun getZoneByLandmarkOrKeyword(text: String): NagpurZoneInfo {
        val lower = text.lowercase()
        for (z in zones) {
            for (lm in z.prominentLandmarks) {
                if (lower.contains(lm.lowercase())) return z
            }
            for (w in z.wards) {
                if (lower.contains(w.lowercase())) return z
            }
            if (lower.contains(z.zoneNameEn.lowercase()) || lower.contains(z.zoneNameMr) || lower.contains(z.zoneNameHi)) {
                return z
            }
        }
        return zones[0] // Default Laxmi Nagar
    }

    val nagpurCoordinates = 21.1458 to 79.0882 // Zero Mile Nagpur center
}
