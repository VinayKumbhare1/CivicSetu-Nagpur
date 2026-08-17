package com.example.ai

import com.example.model.AppLanguage
import com.example.model.CivicCategoryType
import com.example.model.ComplaintUrgency
import com.example.model.NagpurZonesData
import com.example.model.StructuredComplaintDraft

data class TriageResult(
    val spokenResponse: String,
    val draft: StructuredComplaintDraft?,
    val recognizedCategory: CivicCategoryType
)

object CivicTriageService {

    fun triageCitizenVoiceInput(input: String, language: AppLanguage): TriageResult {
        val cleanInput = input.trim()
        val lower = cleanInput.lowercase()

        // 1. Identify Civic Category
        val category = identifyCategory(lower)

        // 2. Identify Nagpur Zone & Landmark
        val zone = NagpurZonesData.getZoneByLandmarkOrKeyword(cleanInput)
        val extractedWard = zone.wards.firstOrNull { lower.contains(it.lowercase()) } ?: zone.wards.first()
        val extractedLandmark = zone.prominentLandmarks.firstOrNull { lower.contains(it.lowercase()) } ?: zone.prominentLandmarks.first()

        // 3. Determine Urgency
        val urgency = if (lower.contains("urgent") || lower.contains("danger") || lower.contains("accident") ||
            lower.contains("धोकादायक") || lower.contains("तातडीने") || lower.contains("तात्काळ") ||
            lower.contains("गंभीर") || lower.contains("तुरंत") || lower.contains("खतरा") ||
            category == CivicCategoryType.WATER_SUPPLY || category == CivicCategoryType.ROADS
        ) {
            ComplaintUrgency.HIGH
        } else {
            ComplaintUrgency.MEDIUM
        }

        val draftTitle = when (language) {
            AppLanguage.ENGLISH -> "${category.titleEn} reported near $extractedLandmark, $extractedWard"
            AppLanguage.MARATHI -> "$extractedWard, $extractedLandmark जवळ ${category.titleMr} ची तक्रार"
            AppLanguage.HINDI -> "$extractedWard, $extractedLandmark के पास ${category.titleHi} की शिकायत"
        }

        val draft = StructuredComplaintDraft(
            categoryId = category.id,
            title = draftTitle,
            description = cleanInput,
            zoneNumber = zone.zoneNumber,
            wardName = extractedWard,
            address = "$extractedLandmark, $extractedWard, ${zone.zoneNameEn}, Nagpur",
            urgency = urgency,
            slaHours = category.slaHours
        )

        val spokenResponse = generateVoiceResponse(category, zone.zoneNameEn, extractedWard, draft.slaHours, language)

        return TriageResult(
            spokenResponse = spokenResponse,
            draft = draft,
            recognizedCategory = category
        )
    }

    private fun identifyCategory(text: String): CivicCategoryType {
        return when {
            // Roads & Potholes
            text.contains("pothole") || text.contains("road") || text.contains("khadda") || text.contains("khadde") ||
            text.contains("खड्डा") || text.contains("रस्ता") || text.contains("डामर") || text.contains("गड्ढा") ||
            text.contains("सड़क") || text.contains("फुटपाथ") || text.contains("footpath") || text.contains("manhole") -> CivicCategoryType.ROADS

            // Water Supply
            text.contains("water") || text.contains("leak") || text.contains("pipe") || text.contains("burst") ||
            text.contains("पाणी") || text.contains("गळती") || text.contains("नल") || text.contains("जल") ||
            text.contains("टँकर") || text.contains("tanker") || text.contains("pressure") || text.contains("गंदा पानी") -> CivicCategoryType.WATER_SUPPLY

            // Garbage & Sanitation
            text.contains("garbage") || text.contains("kachra") || text.contains("trash") || text.contains("waste") ||
            text.contains("कचरा") || text.contains("घाण") || text.contains("स्वच्छता") || text.contains("डस्टबिन") ||
            text.contains("सफाई") || text.contains("दुर्गंधी") || text.contains("smell") -> CivicCategoryType.GARBAGE

            // Streetlights & Electrical
            text.contains("light") || text.contains("streetlight") || text.contains("dark") || text.contains("pole") ||
            text.contains("दीवा") || text.contains("दिवे") || text.contains("अंधार") || text.contains("विद्युत") ||
            text.contains("बिजली") || text.contains("बत्ती") || text.contains("तार") || text.contains("spark") -> CivicCategoryType.STREETLIGHTS

            // Sewage & Drainage
            text.contains("drain") || text.contains("sewer") || text.contains("gutter") || text.contains("overflow") ||
            text.contains("गटार") || text.contains("सांडपाणी") || text.contains("नाली") || text.contains("तुंबणे") ||
            text.contains("चेंबर") || text.contains("नाला") || text.contains("चोक") -> CivicCategoryType.SEWAGE

            // Stray Animals
            text.contains("dog") || text.contains("cattle") || text.contains("cow") || text.contains("animal") ||
            text.contains("कुत्रा") || text.contains("गुरे") || text.contains("गाय") || text.contains("प्राणी") ||
            text.contains("कुत्ता") || text.contains("बैल") || text.contains("साप") || text.contains("snake") -> CivicCategoryType.STRAY_ANIMALS

            // Trees & Parks
            text.contains("tree") || text.contains("branch") || text.contains("garden") || text.contains("park") ||
            text.contains("झाड") || text.contains("फांदी") || text.contains("उद्यान") || text.contains("बगीचा") ||
            text.contains("पेड़") || text.contains("डाल") || text.contains("पार्क") -> CivicCategoryType.GARDENS_TREES

            // Public Health & Fogging
            text.contains("mosquito") || text.contains("fogging") || text.contains("dengue") || text.contains("malaria") ||
            text.contains("डास") || text.contains("धुरळणी") || text.contains("मच्छर") || text.contains("फॉगिंग") ||
            text.contains("टॉयलेट") || text.contains("toilet") -> CivicCategoryType.PUBLIC_HEALTH

            // Encroachment
            text.contains("encroach") || text.contains("illegal") || text.contains("hawker") || text.contains("banner") ||
            text.contains("अतिक्रमण") || text.contains("हॉकर") || text.contains("होर्डिंग") || text.contains("फलक") ||
            text.contains("कब्जा") -> CivicCategoryType.ENCROACHMENT

            // Default Property / Citizen Services
            else -> CivicCategoryType.ROADS
        }
    }

    private fun generateVoiceResponse(
        category: CivicCategoryType,
        zoneName: String,
        wardName: String,
        slaHours: Int,
        language: AppLanguage
    ): String {
        return when (language) {
            AppLanguage.ENGLISH -> {
                "I have understood your problem regarding ${category.titleEn} in $wardName under $zoneName. I have prepared the grievance ticket for NMC ${category.departmentEn} with a resolution target of $slaHours hours. You can review and confirm submission now!"
            }
            AppLanguage.MARATHI -> {
                "मी $zoneName मधील $wardName परिसरातील ${category.titleMr} संदर्भातील आपली समस्या समजून घेतली आहे. मनपाच्या ${category.departmentMr} कडे $slaHours तासांच्या मुदतीत निवारणासाठी तक्रार तयार केली आहे. कृपया तपासून सबमिट करा!"
            }
            AppLanguage.HINDI -> {
                "मैंने $zoneName के $wardName क्षेत्र में ${category.titleHi} से संबंधित आपकी समस्या समझ ली है। एनएमसी ${category.departmentHi} के लिए $slaHours घंटे के निवारण लक्ष्य के साथ शिकायत तैयार है। कृपया पुष्टि करें!"
            }
        }
    }
}
