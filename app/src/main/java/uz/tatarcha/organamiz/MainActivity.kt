package uz.tatarcha.organamiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import uz.tatarcha.organamiz.ui.App
import uz.tatarcha.organamiz.ui.theme.TatarchaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TatarchaTheme {
                App()
            }
        }
    }
}
