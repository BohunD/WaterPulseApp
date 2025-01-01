package com.waterpulse.app.presentation.reminderScreen.soundsScreen

import android.content.Context
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    var mediaPlayer: MediaPlayer? = null
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedBG))
            .padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 68.dp)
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
                modifier = Modifier.size(20.dp)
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
                    isPlaying = state.playingSoundIndex == index,
                    onPlay = {
                        if (sound.name == "Default") {
                            playSystemSound(context) {
                                event(SoundsScreenContract.Event.SetPlayingSoundIndex(-1))
                            }
                        }
                        if(state.playingSoundIndex==-1) {
                            mediaPlayer?.stop()
                            mediaPlayer?.release()

                            mediaPlayer = if (sound.resId != null) {
                                MediaPlayer.create(context, sound.resId)
                            } else if (sound.uri != null) {
                                MediaPlayer.create(context, Uri.parse(sound.uri))
                            } else null

                            mediaPlayer?.start()
                            event(SoundsScreenContract.Event.SetPlayingSoundIndex(index))

                            mediaPlayer?.setOnCompletionListener {
                                event(SoundsScreenContract.Event.SetPlayingSoundIndex(-1))
                            }
                        }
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
    }
    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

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
            )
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
