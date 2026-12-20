package com.example.adhkar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.ui.graphics.vector.ImageVector

fun adhkarGroupIcon(iconKey: String): ImageVector = when (iconKey) {
    "wb_sunny" -> Icons.Filled.WbSunny
    "nights_stay" -> Icons.Filled.NightsStay
    "bedtime" -> Icons.Filled.Bedtime
    "wb_twilight" -> Icons.Filled.WbTwilight
    "mosque" -> Icons.Filled.Mosque
    "verified" -> Icons.Filled.Verified
    "water_drop" -> Icons.Filled.WaterDrop
    "campaign" -> Icons.Filled.Campaign
    "account_balance" -> Icons.Filled.AccountBalance
    "home" -> Icons.Filled.Home
    "door_front" -> Icons.Filled.DoorFront
    "checkroom" -> Icons.Filled.Checkroom
    "restaurant" -> Icons.Filled.Restaurant
    "brightness_3" -> Icons.Filled.Brightness3
    "flight" -> Icons.Filled.Flight
    "healing" -> Icons.Filled.Healing
    "medical_services" -> Icons.Filled.MedicalServices
    "shield" -> Icons.Filled.Shield
    "verified_user" -> Icons.Filled.VerifiedUser
    "security" -> Icons.Filled.Security
    "local_florist" -> Icons.Filled.LocalFlorist
    "cloud" -> Icons.Filled.Cloud
    "explore" -> Icons.Filled.Explore
    "groups" -> Icons.Filled.Groups
    "autorenew" -> Icons.Filled.Autorenew
    "fingerprint" -> Icons.Filled.Fingerprint
    "auto_awesome" -> Icons.Filled.AutoAwesome
    "menu_book" -> Icons.AutoMirrored.Filled.MenuBook
    else -> Icons.Filled.Spa
}
