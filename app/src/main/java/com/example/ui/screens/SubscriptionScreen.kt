package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    isPremium: Boolean,
    onBackClick: () -> Unit,
    onSubscribeSuccess: (String) -> Unit
) {
    var selectedPlanIndex by remember { mutableStateOf(1) } // 0 = Monthly, 1 = Yearly (default), 2 = Founding Lifetime
    var showSuccessMessage by remember { mutableStateOf(false) }
    var showWaitlistDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "SelahMorn Plus",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                            color = DeepNavy
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBg)
            )
        },
        containerColor = CreamBg,
        modifier = Modifier.testTag("subscription_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isPremium || showSuccessMessage) {
                // --- SUCCESS CELEBRATION MODE ---
                Spacer(modifier = Modifier.height(32.dp))
                
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(WarmGold.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Premium Activated",
                        tint = WarmGold,
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Welcome to SelahMorn Plus",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 24.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Your digital sanctuary is now fully active with daily devotionals, sleep reflections, and saved libraries. Thank you for walking this path of morning reflection with us.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = DeepNavy.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp, bottom = 32.dp)
                )

                Button(
                    onClick = onBackClick,
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("RETURN TO SANCTUARY")
                }
            } else {
                // --- PREMIUM ACCORD SALES FLOW ---
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(WarmGold.copy(alpha = 0.2f), Color.Transparent)
                             ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WorkspacePremium,
                        contentDescription = "Premium Crown",
                        tint = WarmGold,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Text(
                    text = "Deepen Your Quiet Time",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 24.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Text(
                    text = "Support SelahMorn and unlock more moments of prayer, scripture, and peace.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = DeepNavy.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                // Premium Benefits List
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BenefitRow(text = "Every daily devotional, unlocked")
                    BenefitRow(text = "Full audio devotional library")
                    BenefitRow(text = "Sleep in Christ nightly reflections")
                    BenefitRow(text = "AI-guided reflections included (up to 5/day)")
                    BenefitRow(text = "Streak & journal backup")
                    BenefitRow(text = "Saved devotional library")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stacked Pricing Plans
                PlanItem(
                    title = "Yearly Plan",
                    price = "$39.99/year",
                    description = "Save 35% · Equivalent to $3.33/month",
                    badge = "BEST VALUE",
                    isSelected = selectedPlanIndex == 1,
                    onClick = { selectedPlanIndex = 1 }
                )

                Spacer(modifier = Modifier.height(12.dp))

                PlanItem(
                    title = "Monthly Plan",
                    price = "$4.99/month",
                    description = "Cancel anytime · Billed monthly",
                    badge = "CANCEL ANYTIME",
                    isSelected = selectedPlanIndex == 0,
                    onClick = { selectedPlanIndex = 0 }
                )

                Spacer(modifier = Modifier.height(12.dp))

                PlanItem(
                    title = "Founding Lifetime",
                    price = "$149.00",
                    description = "One-time founding gift · Limited launch offer",
                    badge = "LIMITED LAUNCH OFFER",
                    isSelected = selectedPlanIndex == 2,
                    onClick = { selectedPlanIndex = 2 }
                )

                Spacer(modifier = Modifier.height(28.dp))

                // DYNAMIC CTA BUTTON
                val ctaText = when (selectedPlanIndex) {
                    1 -> "Start SelahMorn Plus"
                    2 -> "Become a Founding Member"
                    else -> "Start Monthly Plus"
                }

                val planIdentifier = when (selectedPlanIndex) {
                    1 -> "Plus_Yearly"
                    2 -> "Founding_Lifetime"
                    else -> "Plus_Monthly"
                }

                Button(
                    onClick = {
                        onSubscribeSuccess(planIdentifier)
                        showSuccessMessage = true
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("activate_premium_button")
                ) {
                    Text(
                        text = ctaText.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Demo billing — no real charges yet.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = WarmGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Secure payment handled safely via Google Play Billing. Restore purchases in settings at any time.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = DeepNavy.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))
                
                // --- CHURCH / GROUP PLANS SECTION ---
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = WarmGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SelahMorn for Groups",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Coming soon: private prayer walls, group devotionals, church dashboards, and leader-created devotional plans.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "SUGGESTED FUTURE PRICING",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = WarmGold,
                                letterSpacing = 1.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                        ) {
                            GroupPricingRow(tier = "Small Group", price = "$19/mo", limit = "Up to 25 members")
                            GroupPricingRow(tier = "Church Basic", price = "$39/mo", limit = "Up to 100 members")
                            GroupPricingRow(tier = "Church Plus", price = "$79/mo", limit = "Up to 300 members")
                            GroupPricingRow(tier = "Ministry Pro", price = "$149/mo", limit = "Larger groups")
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Button(
                            onClick = { showWaitlistDialog = true },
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = DeepNavy
                            ),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Text("JOIN THE WAITLIST", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    if (showWaitlistDialog) {
        AlertDialog(
            onDismissRequest = { showWaitlistDialog = false },
            title = { Text("You're on the list!", color = DeepNavy, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Thank you for joining the SelahMorn for Groups waitlist! We will notify you at your profile email address as soon as private prayer walls, dashboards, and custom ministry plans launch.",
                    color = DeepNavy.copy(alpha = 0.8f)
                )
            },
            confirmButton = {
                TextButton(onClick = { showWaitlistDialog = false }) {
                    Text("Blessed", color = WarmGold, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun GroupPricingRow(tier: String, price: String, limit: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "• $tier ($limit)",
            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
        )
        Text(
            text = price,
            style = MaterialTheme.typography.bodySmall.copy(color = WarmGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        )
    }
}

@Composable
fun BenefitRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(WarmGold.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = WarmGold,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 14.sp,
                color = DeepNavy
            )
        )
    }
}

@Composable
fun PlanItem(
    title: String,
    price: String,
    description: String,
    badge: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DeepNavy else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) WarmGold else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = isSelected,
                        onClick = onClick,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = WarmGold,
                            unselectedColor = DeepNavy.copy(alpha = 0.4f)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else DeepNavy
                        )
                    )
                }
                
                Box(
                    modifier = Modifier
                        .background(
                            color = if (isSelected) WarmGold else DeepNavy.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(50.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) DeepNavy else DeepNavy
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.sp,
                        color = if (isSelected) Color.White.copy(alpha = 0.7f) else DeepNavy.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                
                Text(
                    text = price,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) WarmGold else DeepNavy
                    )
                )
            }
        }
    }
}
