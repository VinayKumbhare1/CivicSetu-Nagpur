package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.LocalizedStrings

data class EmergencyContact(
    val titleEn: String,
    val titleMr: String,
    val titleHi: String,
    val phone: String,
    val icon: ImageVector,
    val colorHex: Long
)

@Composable
fun EmergencyBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val emergencyContacts = listOf(
        EmergencyContact(
            titleEn = "NMC 24x7 Control",
            titleMr = "मनपा नियंत्रण कक्ष",
            titleHi = "एनएमसी कंट्रोल रूम",
            phone = "0712-2567035",
            icon = Icons.Default.Emergency,
            colorHex = 0xFFDC2626
        ),
        EmergencyContact(
            titleEn = "Water Supply Hotline",
            titleMr = "पाणी गळती हेल्पलाइन",
            titleHi = "जल आपूर्ति हेल्पलाइन",
            phone = "1800-233-3764",
            icon = Icons.Default.WaterDrop,
            colorHex = 0xFF0284C7
        ),
        EmergencyContact(
            titleEn = "Nagpur Fire Control",
            titleMr = "अग्निशामक दल नागपूर",
            titleHi = "अग्निशमन नागपुर",
            phone = "101",
            icon = Icons.Default.LocalFireDepartment,
            colorHex = 0xFFEA580C
        ),
        EmergencyContact(
            titleEn = "Ambulance / GMC",
            titleMr = "रुग्णवाहिका / मेडिकल",
            titleHi = "एम्बुलेंस सेवा",
            phone = "108",
            icon = Icons.Default.LocalHospital,
            colorHex = 0xFF16A34A
        )
    )

    Column(modifier = modifier.testTag("emergency_banner_section")) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Helpline",
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = LocalizedStrings.get("emergency_helplines", language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(emergencyContacts) { contact ->
                val title = when (language) {
                    AppLanguage.ENGLISH -> contact.titleEn
                    AppLanguage.MARATHI -> contact.titleMr
                    AppLanguage.HINDI -> contact.titleHi
                }
                Card(
                    modifier = Modifier
                        .clickable {
                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                data = Uri.parse("tel:${contact.phone}")
                            }
                            context.startActivity(intent)
                        }
                        .testTag("emergency_${contact.phone}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(contact.colorHex).copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(contact.colorHex),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = contact.icon,
                                contentDescription = title,
                                tint = Color.White,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = contact.phone,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(contact.colorHex),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
