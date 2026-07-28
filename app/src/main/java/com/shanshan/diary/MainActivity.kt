package com.shanshan.diary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shanshan.diary.ui.AppViewModel
import com.shanshan.diary.ui.ShanshanApp
import com.shanshan.diary.ui.components.AppGradient
import com.shanshan.diary.ui.theme.Pink
import com.shanshan.diary.ui.theme.ShanshanTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShanshanTheme {
                val snackbar = remember { SnackbarHostState() }
                val message by viewModel.message.collectAsStateWithLifecycle()
                val preview by viewModel.importPreview.collectAsStateWithLifecycle()
                val busy by viewModel.busy.collectAsStateWithLifecycle()
                LaunchedEffect(message?.id) {
                    message?.let {
                        snackbar.showSnackbar(it.text)
                        viewModel.clearMessage()
                    }
                }

                Box(
                    Modifier
                        .fillMaxSize()
                        .background(AppGradient),
                ) {
                    ShanshanApp(viewModel)
                    SnackbarHost(
                        hostState = snackbar,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    ) { data ->
                        Snackbar(containerColor = Pink) {
                            Text(data.visuals.message, color = Color.White)
                        }
                    }
                    if (busy) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = .18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = Pink)
                        }
                    }
                }

                preview?.let {
                    AlertDialog(
                        onDismissRequest = viewModel::clearImportPreview,
                        title = { Text("导入备份") },
                        text = {
                            Text(
                                "备份时间：${it.exportedAt}\n" +
                                    "包含 ${it.records} 条记录、${it.supplements} 个补剂、${it.photos} 张照片。\n\n" +
                                    "请选择导入方式：",
                            )
                        },
                        confirmButton = {
                            Button(onClick = { viewModel.confirmImport(overwrite = false) }) {
                                Text("合并")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { viewModel.confirmImport(overwrite = true) }) {
                                Text("覆盖全部")
                            }
                        },
                    )
                }
            }
        }
    }
}
