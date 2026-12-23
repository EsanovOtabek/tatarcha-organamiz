package uz.tatarcha.organamiz.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import uz.tatarcha.organamiz.R

@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painterResource(R.drawable.author),
            contentDescription = stringResource(R.string.author_name),
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.size(120.dp).clip(CircleShape),
        )
        Text(
            stringResource(R.string.author_name),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 12.dp),
        )
        Text(
            stringResource(R.string.program_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            stringResource(R.string.biography),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        ContactButton(R.drawable.ic_telegram, R.string.contact_telegram, Intent.ACTION_VIEW, R.string.telegram_url)
        Spacer(Modifier.height(8.dp))
        ContactButton(R.drawable.ic_call, R.string.contact_call, Intent.ACTION_DIAL, R.string.phone_uri)
    }
}

@Composable
private fun ContactButton(@DrawableRes icon: Int, @StringRes label: Int, action: String, @StringRes uri: Int) {
    val context = LocalContext.current
    val target = stringResource(uri)
    Button(onClick = { context.open(action, target) }, modifier = Modifier.fillMaxWidth()) {
        Icon(painterResource(icon), contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(label))
    }
}

private fun Context.open(action: String, uri: String) {
    try {
        startActivity(Intent(action, uri.toUri()))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app_for_action, Toast.LENGTH_SHORT).show()
    }
}
