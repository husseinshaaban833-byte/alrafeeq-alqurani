package com.example.duas

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector

fun duaCategoryIcon(iconKey: String): ImageVector = when (iconKey) {
    "auto_awesome" -> Icons.Filled.AutoAwesome
    "menu_book" -> Icons.AutoMirrored.Filled.MenuBook
    "favorite" -> Icons.Filled.Favorite
    "autorenew" -> Icons.Filled.Autorenew
    "explore" -> Icons.Filled.Explore
    "healing" -> Icons.Filled.Healing
    "shield" -> Icons.Filled.Shield
    "spa" -> Icons.Filled.Spa
    "medical_services" -> Icons.Filled.MedicalServices
    "mosque" -> Icons.Filled.Mosque
    "brightness_3" -> Icons.Filled.Brightness3
    "verified" -> Icons.Filled.Verified
    "stars" -> Icons.Filled.Star
    "verified_user" -> Icons.Filled.VerifiedUser
    "school" -> Icons.Filled.School
    "accessibility" -> Icons.Filled.AccessibilityNew
    "groups" -> Icons.Filled.Groups
    "home" -> Icons.Filled.Home
    "auto_stories" -> Icons.Filled.AutoStories
    "handshake" -> Icons.Filled.VolunteerActivism
    "check_circle" -> Icons.Filled.CheckCircle
    "local_florist" -> Icons.Filled.LocalFlorist
    else -> Icons.Filled.Spa
}
