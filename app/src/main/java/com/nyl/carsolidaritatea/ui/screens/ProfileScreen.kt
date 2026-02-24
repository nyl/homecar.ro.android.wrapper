package com.nyl.carsolidaritatea.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nyl.carsolidaritatea.ui.theme.CARSolidaritateaTheme

object ProfileConstants {
    const val PROFILE_URL = "https://www.homecar.ro/index.zul#p_profile_user"
    
    val CSS = """
        /* Profile styles */
        .z-page { visibility: visible !important; }
    """.trimIndent()
}

@Composable
fun ProfileUI(
    account: String,
    beneficiary: String,
    email: String,
    onEmailChange: (String) -> Unit,
    isChangingPassword: Boolean,
    onToggleChangePassword: () -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val loadingLabel = "Se încarcă..."
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7F9))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Section
            ProfileHeader(beneficiary)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    ProfileItem(
                        icon = Icons.Default.AccountCircle,
                        label = "Cont Utilizator",
                        value = account.ifEmpty { loadingLabel }
                    )
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFF0F0F0))
                    
                    ProfileItem(
                        icon = Icons.Default.Person,
                        label = "Nume Beneficiar",
                        value = beneficiary.ifEmpty { loadingLabel }
                    )
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFF0F0F0))
                    
                    Text(
                        text = "ADRESA EMAIL",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF0088cc),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    
                    OutlinedTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF0088cc)) },
                        placeholder = { Text(if (email.isEmpty()) loadingLabel else "email@exemplu.com") },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0088cc),
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedContainerColor = Color(0xFFF9FBFF),
                            unfocusedContainerColor = Color(0xFFF9FBFF)
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Security Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Lock, 
                                contentDescription = null, 
                                tint = Color(0xFF0088cc),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "SECURITATE CONT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0088cc),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Parolă: ••••••••",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFF242d36),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        FilledTonalIconButton(
                            onClick = onToggleChangePassword,
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (isChangingPassword) Color(0xFF0088cc) else Color(0xFFEEF7FF),
                                contentColor = if (isChangingPassword) Color.White else Color(0xFF0088cc)
                            )
                        ) {
                            Icon(
                                if (isChangingPassword) Icons.Default.Close else Icons.Default.Edit, 
                                contentDescription = "Schimbă Parola"
                            )
                        }
                    }
                    
                    AnimatedVisibility(
                        visible = isChangingPassword,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.padding(top = 20.dp)) {
                            PasswordInputField(label = "Parolă Nouă")
                            Spacer(modifier = Modifier.height(16.dp))
                            PasswordInputField(label = "Confirmare Parolă Nouă")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Action Buttons
            Button(
                onClick = onSaveClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0088cc)),
                enabled = account.isNotEmpty(),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SALVEAZĂ MODIFICĂRILE", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Cancel Button - Changed to TextButton for a cleaner, secondary look
            TextButton(
                onClick = onCancelClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)
            ) {
                Text(
                    "RENUNȚĂ LA MODIFICĂRI", 
                    fontWeight = FontWeight.Medium, 
                    fontSize = 14.sp,
                    letterSpacing = 0.5.sp
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
        
        // Bottom loading indicator if data is completely missing
        if (account.isEmpty() && beneficiary.isEmpty() && email.isEmpty()) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                color = Color(0xFF0088cc),
                trackColor = Color.Transparent
            )
        }
    }
}

@Composable
fun ProfileHeader(name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFF0088cc).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(60.dp),
                tint = Color(0xFF0088cc)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = if (name.isEmpty() || name == "Se încarcă...") "Utilizator" else name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF242d36)
        )
        
        Text(
            text = "Profilul meu",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun ProfileItem(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon, 
            contentDescription = null, 
            tint = Color(0xFF0088cc),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF0088cc),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = if (value == "Se încarcă...") Color.Gray else Color(0xFF242d36),
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp
            )
        }
    }
}

@Composable
fun PasswordInputField(label: String) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF0088cc),
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        OutlinedTextField(
            value = "",
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            leadingIcon = { Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color(0xFF0088cc)) },
            shape = RoundedCornerShape(12.dp),
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF0088cc),
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedContainerColor = Color(0xFFF9FBFF),
                unfocusedContainerColor = Color(0xFFF9FBFF)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfilePreview() {
    CARSolidaritateaTheme(darkTheme = false) {
        ProfileUI(
            account = "nyl",
            beneficiary = "NITESCU ION-LAURENTIU",
            email = "contact@nyl.ro",
            onEmailChange = {},
            isChangingPassword = false,
            onToggleChangePassword = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Change Password State")
@Composable
fun ProfileChangePasswordPreview() {
    CARSolidaritateaTheme(darkTheme = false) {
        ProfileUI(
            account = "nyl",
            beneficiary = "NITESCU ION-LAURENTIU",
            email = "contact@nyl.ro",
            onEmailChange = {},
            isChangingPassword = true,
            onToggleChangePassword = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}
