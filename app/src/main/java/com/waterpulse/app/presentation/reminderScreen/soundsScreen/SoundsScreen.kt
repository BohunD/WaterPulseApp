package com.waterpulse.app.presentation.reminderScreen.soundsScreen

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.Sound
import com.waterpulse.app.presentation.reminderScreen.soundsScreen.viewmodel.SoundsScreenContract
import com.waterpulse.app.presentation.reminderScreen.soundsScreen.viewmodel.SoundsScreenViewModel
import com.waterpulse.app.ui.mvi.use

val defaultSounds = listOf(
    Sound("Default"),
    Sound("Name 1", R.raw.sound1),
    Sound("Name 2", R.raw.sound2),
    Sound("Name 3", R.raw.sound3),
    Sound("Name 4", R.raw.sound4),
    Sound("Name 5", R.raw.sound5),
)

@Composable
fun SoundsScreen(onBackPressed: () -> Unit) {
    val viewModel = hiltViewModel<SoundsScreenViewModel>()
    val (state, event, effect) = use(viewModel)
    LaunchedEffect(Unit) {
        event(SoundsScreenContract.Event.GetData)
    }
    val mediaPlayer = remember { MediaPlayer() }
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data?.data
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )

            val fileSize = context.contentResolver.query(uri, null, null, null, null)
                ?.use { cursor ->
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIndex != -1 && cursor.moveToFirst()) {
                        cursor.getLong(sizeIndex)
                    } else {
                        null
                    }
                } ?: -1L

            if (fileSize in 1 until 5 * 1024 * 1024) {
                val name = context.contentResolver.query(uri, null, null, null, null)
                    ?.use { cursor ->
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        cursor.moveToFirst()
                        cursor.getString(nameIndex)
                    } ?: "Custom Sound"

                event(SoundsScreenContract.Event.UploadCustomSound(name, uri))
            } else {
                Toast.makeText(context, "The file must be less than 5 MB", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val statusBarHeight = with (LocalDensity.current){WindowInsetsCompat.toWindowInsetsCompat(
        androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
    ).systemWindowInsetTop.toDp()}
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedBG))
            .padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 22.dp.plus(statusBarHeight))
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.MainBG))
                .border(
                    width = 1.5.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable {
                    onBackPressed()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_settings),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier.padding(1.dp)
                    .width(24.dp)
                    .height(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.sounds),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    colorResource(R.color.ThemeRelatedMain)
                )
        ) {

            defaultSounds.forEachIndexed { index, sound ->
                SoundRow(
                    name = sound.name,
                    isSelected = state.selectedSound.name == sound.name,
                    isPlaying = state.playingSoundName == sound.name && state.playingSoundIndex == index,
                    onPlay = {
                        onPlayDefaultSound(sound, context, event, mediaPlayer, index)
                    },
                    onSelect = { event(SoundsScreenContract.Event.SelectSound(sound)) }
                )

                if (index != defaultSounds.size - 1) {
                    HorizontalDivider(
                        color = colorResource(R.color.ThemeRelatedLines),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        thickness = 1.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.custom_added),
            style = TextStyle(
                fontSize = 20.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    colorResource(R.color.ThemeRelatedMain)
                )
        ) {
            if (state.customSoundsList.isNotEmpty()) {
                state.customSoundsList.forEachIndexed { index, sound ->
                    SoundRow(
                        name = sound.name,
                        isSelected = state.selectedSound.name == sound.name,
                        isPlaying = state.playingSoundIndex == index,
                        onPlay = {
                            onPlayCustomSound(sound, context, event, mediaPlayer, index)
                        },
                        onSelect = { event(SoundsScreenContract.Event.SelectSound(sound)) }
                    )

                    HorizontalDivider(
                        color = colorResource(R.color.ThemeRelatedLines),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        thickness = 1.dp
                    )

                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        uploadSound(launcher)
                    }
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_upload), contentDescription = "Upload",
                    Modifier
                        .padding(1.dp)
                        .width(24.dp)
                        .height(24.dp), tint = Color.Unspecified
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.upload_new),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.PrimaryColorPrimary),
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(50.dp))
    }
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer.release()
        }
    }

}

private fun onPlayCustomSound(
    sound: Sound,
    context: Context,
    event: (SoundsScreenContract.Event) -> Unit,
    mediaPlayer: MediaPlayer,
    index: Int,
) {
    if (sound.name == context.getString(R.string._default)) {
        playSystemSound(context) {
            event(SoundsScreenContract.Event.SetPlayingSoundIndex(-1, ""))
        }
        return
    }
    try {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.pause()
            event(SoundsScreenContract.Event.SetPlayingSoundIndex(-1,""))
        }else {
            mediaPlayer.reset()

            if (sound.uri != null) {
                mediaPlayer.reset()
                Log.d("MediaPlayerDebug", "Playing URI: ${sound.uri}")

                try {
                    context.contentResolver.openInputStream(Uri.parse(sound.uri))?.use {
                        Log.d("MediaPlayerDebug", "URI is accessible")
                    } ?: Log.e("MediaPlayerDebug", "URI is not accessible")
                    mediaPlayer.apply {
                        setDataSource(context, Uri.parse(sound.uri))
                        prepare()
                    }
                    mediaPlayer.start()
                    event(SoundsScreenContract.Event.SetPlayingSoundIndex(index, sound.name))

                    mediaPlayer.setOnCompletionListener {
                        event(SoundsScreenContract.Event.SetPlayingSoundIndex(-1, sound.name))
                    }
                } catch (e: Exception) {
                    Log.e("MediaPlayerError", "Error: ${e.message}")
                }
            }
        }
    } catch (e: Exception) {
        Log.e("MediaPlayerError", "Error: ${e.message}")
    }
}

private fun onPlayDefaultSound(
    sound: Sound,
    context: Context,
    event: (SoundsScreenContract.Event) -> Unit,
    mediaPlayer: MediaPlayer,
    index: Int,
) {
    if (sound.name == context.getString(R.string._default)) {
        playSystemSound(context) {
            event(SoundsScreenContract.Event.SetPlayingSoundIndex(-1, ""))
        }
        return
    }
    try {
        if (mediaPlayer.isPlaying) {
            mediaPlayer.stop()
        }
        mediaPlayer.reset()
        if (sound.resId != null) {
            val afd = context.resources.openRawResourceFd(sound.resId)
            mediaPlayer.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
        } else if (sound.uri != null) {
            mediaPlayer.setDataSource(context, Uri.parse(sound.uri))
        }

        mediaPlayer.prepare()
        mediaPlayer.start()
        event(SoundsScreenContract.Event.SetPlayingSoundIndex(index, sound.name))

        mediaPlayer.setOnCompletionListener {
            event(SoundsScreenContract.Event.SetPlayingSoundIndex(-1, ""))
        }
    } catch (e: Exception) {
        Log.e("MediaPlayerError", "Error: ${e.message}")
    }
}

fun uploadSound(launcher: ManagedActivityResultLauncher<Intent, ActivityResult>) {
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "audio/*"
        flags =
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
    }
    launcher.launch(intent)

}

fun playSystemSound(context: Context, onCompletion: () -> Unit) {
    try {
        val uri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val ringtone: Ringtone = RingtoneManager.getRingtone(context, uri)
        ringtone.play()
        val handler = Handler(Looper.getMainLooper())
        val duration = 1000

        handler.postDelayed({
            onCompletion()
        }, duration.toLong())

    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@Composable
private fun SoundRow(
    name: String,
    isSelected: Boolean,
    isPlaying: Boolean,
    onPlay: (Context) -> Unit,
    onSelect: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedMain))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val context = LocalContext.current
        Icon(
            painter = painterResource(if (isPlaying) R.drawable.ic_pause_rounded_blue else R.drawable.ic_play_rounded_blue),
            contentDescription = "play",
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .clickable { onPlay(context) },
            tint = Color.Unspecified
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontSize = 16.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(colorResource(if (isSelected) R.color.PrimaryColorPrimaryBG else R.color.ThemeRelatedMain))
                .size(32.dp)
                .clickable { onSelect() }
                .border(
                    width = 1.dp,
                    shape = CircleShape,
                    color = colorResource(if (isSelected) R.color.PrimaryColorPrimary else R.color.ThemeRelatedLines)
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .size(20.dp)
                    .background(colorResource(if (isSelected) R.color.PrimaryColorPrimary else R.color.ThemeRelatedMain))
            )

        }
    }
}
