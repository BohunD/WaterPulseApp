package com.hydroguru.app.presentation.homeScreen.views

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import com.hydroguru.app.R
import com.hydroguru.app.data.healthconnect.HealthConnectUtils
import kotlinx.coroutines.launch

@Composable
internal fun SetupHealthConnectContainer(
    modifier: Modifier = Modifier.padding(horizontal = 20.dp),
) {
    val context = LocalContext.current
    var showInstallPopup by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val requestPermissions = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(HealthConnectUtils.PERMISSIONS)) {
            Toast.makeText(context, "Health Connect enabled", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Permissions rejected", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                spotColor = colorResource(R.color.dark),
                ambientColor = colorResource(R.color.dark),
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(color = colorResource(R.color.ThemeRelatedWhiteOnWhite))
            .padding(24.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_health_connect), contentDescription = null,
                tint = Color.Unspecified, modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = stringResource(R.string.home_health_connect_title),
                color = colorResource(R.color.ThemeRelatedContent),
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontSize = 20.sp,
            )
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.home_health_connect_body),
            color = colorResource(R.color.StaticSecondary),
            fontFamily = FontFamily(Font(R.font.nunito_light)),
            fontSize = 14.sp,
        )

        Spacer(Modifier.height(24.dp))

        Text(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(colorResource(R.color.ThemeRelatedContent))
                .clickable {
                    when (HealthConnectUtils.checkForHealthConnectInstalled(context)) {
                        HealthConnectClient.SDK_UNAVAILABLE -> {
                            Toast.makeText(
                                context,
                                "Health Connect is not supported on this device",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> {
                            showInstallPopup = true
                        }

                        HealthConnectClient.SDK_AVAILABLE -> {
                            coroutineScope.launch {
                                if (HealthConnectUtils.checkPermissions()) {
                                    Toast.makeText(
                                        context,
                                        "Already connected ✅",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    requestPermissions.launch(HealthConnectUtils.PERMISSIONS)
                                }
                            }
                        }
                    }
                }
                .padding(vertical = 10.dp, horizontal = 16.dp),
            text = stringResource(R.string.home_health_connect_btn),
            color = colorResource(R.color.ThemeRelatedMain),
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            fontWeight = FontWeight.W600,
            fontSize = 16.sp,
        )
    }

    if (showInstallPopup) {
        AlertDialog(
            onDismissRequest = { showInstallPopup = false },
            confirmButton = {
                Text(
                    text = "Install",
                    modifier = Modifier.clickable {
                        showInstallPopup = false
                        val uriString =
                            "market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding"
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW).apply {
                                setPackage("com.android.vending")
                                data = Uri.parse(uriString)
                                putExtra("overlay", true)
                                putExtra("callerId", this.`package`)
                            }
                        )
                    },
                    color = colorResource(R.color.PrimaryColorPrimary)
                )
            },
            title = { Text("Install Health Connect") },
            text = { Text("Health Connect is required to use dynamic goals.") }
        )
    }
}

@Preview
@Composable
private fun SetupHealthConnectContainerPreview() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedContent)),
        contentAlignment = Alignment.Center
    ) {
        SetupHealthConnectContainer()
    }
}
