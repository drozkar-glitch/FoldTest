package cz.mares.foldtest

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "FoldTest_Light",
    showBackground = true,
    widthDp = 412,
    heightDp = 915
)
@Composable
fun FoldTestLightPreview() {
    App()
}

@Preview(
    name = "FoldTest_Dark",
    showBackground = true,
    widthDp = 412,
    heightDp = 915,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun FoldTestDarkPreview() {
    App()
}
