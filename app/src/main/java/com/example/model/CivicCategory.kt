package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.WaterDamage
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

enum class CivicCategoryType(
    val id: String,
    val icon: ImageVector,
    val departmentEn: String,
    val departmentMr: String,
    val departmentHi: String,
    val slaHours: Int,
    val titleEn: String,
    val titleMr: String,
    val titleHi: String,
    val descriptionEn: String,
    val colorHex: Long
) {
    ROADS(
        id = "ROADS",
        icon = Icons.Default.Build,
        departmentEn = "Roads & Traffic Engineering",
        departmentMr = "रस्ते व वाहतूक अभियांत्रिकी",
        departmentHi = "सड़क एवं यातायात विभाग",
        slaHours = 48,
        titleEn = "Roads & Potholes",
        titleMr = "रस्ते आणि खड्डे",
        titleHi = "सड़क व गड्ढे",
        descriptionEn = "Potholes, damaged asphalt, open manholes, broken footpaths",
        colorHex = 0xFFD97706
    ),
    GARBAGE(
        id = "GARBAGE",
        icon = Icons.Default.Delete,
        departmentEn = "Solid Waste Management (SWM)",
        departmentMr = "घनकचरा व्यवस्थापन विभाग",
        departmentHi = "ठोस अपशिष्ट प्रबंधन",
        slaHours = 24,
        titleEn = "Garbage & Sanitation",
        titleMr = "घनकचरा व अस्वच्छता",
        titleHi = "कचरा और सफाई",
        descriptionEn = "Uncollected garbage, open dump yards, littered streets, dead animals",
        colorHex = 0xFF059669
    ),
    STREETLIGHTS(
        id = "STREETLIGHTS",
        icon = Icons.Default.ElectricBolt,
        departmentEn = "Electrical & Lighting Dept",
        departmentMr = "विद्युत व पथदिवे विभाग",
        departmentHi = "विद्युत व प्रकाश विभाग",
        slaHours = 24,
        titleEn = "Street Lights & Electricity",
        titleMr = "रस्त्यावरील दिवे व वीज",
        titleHi = "स्ट्रीट लाइट व बिजली",
        descriptionEn = "Non-functional streetlights, sparking electric poles, dark roads",
        colorHex = 0xFFEAB308
    ),
    WATER_SUPPLY(
        id = "WATER_SUPPLY",
        icon = Icons.Default.WaterDrop,
        departmentEn = "Nagpur Water Works (OCW-NMC)",
        departmentMr = "नागपूर जलप्रदाय विभाग",
        departmentHi = "जल आपूर्ति विभाग",
        slaHours = 12,
        titleEn = "Water Supply & Leakage",
        titleMr = "पाणी पुरवठा व गळती",
        titleHi = "जल आपूर्ति व रिसाव",
        descriptionEn = "Pipeline burst, contaminated drinking water, low pressure, tanker needed",
        colorHex = 0xFF0284C7
    ),
    SEWAGE(
        id = "SEWAGE",
        icon = Icons.Default.WaterDamage,
        departmentEn = "Drainage & Sewerage Dept",
        departmentMr = "सांडपाणी व गटार विभाग",
        departmentHi = "सीवरेज व नाली विभाग",
        slaHours = 24,
        titleEn = "Drainage & Sewer Overflow",
        titleMr = "सांडपाणी आणि गटार",
        titleHi = "नाली व सीवर ओवरफ्लो",
        descriptionEn = "Choked gutters, overflowing chamber, foul smell, rain waterlogging",
        colorHex = 0xFF4B5563
    ),
    STRAY_ANIMALS(
        id = "STRAY_ANIMALS",
        icon = Icons.Default.Pets,
        departmentEn = "Veterinary & Animal Husbandry",
        departmentMr = "पशुसंवर्धन व प्राणी नियंत्रण",
        departmentHi = "पशु नियंत्रण विभाग",
        slaHours = 36,
        titleEn = "Stray Animals & Cattle",
        titleMr = "भटके श्वान व गुरे",
        titleHi = "आवारा कुत्ते व मवेशी",
        descriptionEn = "Aggressive stray dogs, cattle roadblock, snake sighting, injured animals",
        colorHex = 0xFFEA580C
    ),
    ENCROACHMENT(
        id = "ENCROACHMENT",
        icon = Icons.Default.LocationCity,
        departmentEn = "Encroachment Elimination Cell",
        departmentMr = "अतिक्रमण निर्मूलन पथक",
        departmentHi = "अतिक्रमण निरोधक दस्ता",
        slaHours = 48,
        titleEn = "Encroachments & Hoardings",
        titleMr = "अतिक्रमण व फलक",
        titleHi = "अतिक्रमण व अवैध बोर्ड",
        descriptionEn = "Footpath encroachment, unauthorized hoardings, illegal construction",
        colorHex = 0xFFDC2626
    ),
    PUBLIC_HEALTH(
        id = "PUBLIC_HEALTH",
        icon = Icons.Default.LocalHospital,
        departmentEn = "Public Health & Fogging",
        departmentMr = "आरोग्य व कीटकनाशक धुरळणी",
        departmentHi = "स्वास्थ्य व फॉगिंग",
        slaHours = 24,
        titleEn = "Mosquitoes & Public Health",
        titleMr = "धुरळणी व सार्वजनिक आरोग्य",
        titleHi = "फॉगिंग व जनस्वास्थ्य",
        descriptionEn = "Dengue/Malaria mosquito fogging, dirty public toilets, epidemic risk",
        colorHex = 0xFF7C3AED
    ),
    GARDENS_TREES(
        id = "GARDENS_TREES",
        icon = Icons.Default.Forest,
        departmentEn = "Garden & Tree Authority",
        departmentMr = "उद्यान व वृक्ष प्राधिकरण",
        departmentHi = "उद्यान व वृक्ष प्राधिकरण",
        slaHours = 48,
        titleEn = "Trees & Public Parks",
        titleMr = "धोकादायक झाडे व उद्याने",
        titleHi = "पेड़ व सार्वजनिक पार्क",
        descriptionEn = "Fallen tree branches, overgrown grass, park maintenance, swing damage",
        colorHex = 0xFF16A34A
    ),
    PROPERTY_SERVICES(
        id = "PROPERTY_SERVICES",
        icon = Icons.Default.CleaningServices,
        departmentEn = "Citizen E-Governance Cell",
        departmentMr = "नागरी ई-सेवा व मालमत्ता कर",
        departmentHi = "नागरिक ई-सेवा",
        slaHours = 72,
        titleEn = "Property Tax & Services",
        titleMr = "मालमत्ता कर व सेवा",
        titleHi = "संपत्ति कर व सेवाएं",
        descriptionEn = "Property tax assessment dispute, birth/death certificate queries",
        colorHex = 0xFF2563EB
    );

    fun getTitle(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.MARATHI -> titleMr
        AppLanguage.HINDI -> titleHi
    }

    fun getDepartment(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> departmentEn
        AppLanguage.MARATHI -> departmentMr
        AppLanguage.HINDI -> departmentHi
    }
}
