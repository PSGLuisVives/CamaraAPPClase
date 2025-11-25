package com.example.animaciones

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.animaciones.core.navigation.NavigationWrapper
import com.example.animaciones.ui.theme.AnimacionesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnimacionesTheme {
                NavigationWrapper()
            }
        }
    }
}


@Composable
fun SimpleCameraScreen() {
// Obtenemos el contexto de la app (necesario para operaciones del sistema)
    val context = LocalContext.current
// Variable para guardar la URI de la imagen capturada
    var imageUri by remember { mutableStateOf<Uri?>(null) }
// Variable temporal para guardar dónde se guardará la foto
    var photoUri by remember { mutableStateOf<Uri?>(null) }
// Configuramos el launcher que abrirá la cámara, el launcher lanza una actividad, espera por el resultado, y luego lo procesa
// Este launcher espera un resultado: true si se tomó la foto, false si se canceló
    val takePictureLauncher = rememberLauncherForActivityResult(
//el contract es qué voy a hacer y qué resultado espero, podríamos usar CaptureVideo() para grabar un video
                contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
// Si se tomó la foto exitosamente, guardamos la URI para mostrarla en la variable de estado
                    imageUri = photoUri
            Toast.makeText(context, "Foto capturada!",
                Toast.LENGTH_SHORT).show()
        }
    }
// Configuramos el launcher que pide permisos al usuario
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
// Si el usuario dio permiso, creamos una URI para guardar la foto
            photoUri = createImageUri(context)
// Lanzamos la cámara con la URI donde se guardará
            if (photoUri != null) {
                takePictureLauncher.launch(photoUri)
            }
        } else {
// Si el usuario negó el permiso
            Toast.makeText(context, "Permiso denegado",
                Toast.LENGTH_SHORT).show()
        }
    }
// Interfaz de usuario
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
// Botón para tomar foto
        Button(
            onClick = {
// Al hacer clic, pedimos permiso de cámara
                permissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        ) {
            Text("Tomar Foto")
        }
        Spacer(modifier = Modifier.height(16.dp))
// Si tenemos una imagen capturada, la mostramos
        if (imageUri != null) {
            AsyncImage(
                model = imageUri,
                contentDescription = "Foto capturada",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )
        }
    }
}
// Función que crea una URI temporal para guardar la foto
fun createImageUri(context: Context): Uri {
// Creamos un nombre único con la fecha y hora actual
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss",
        Locale.getDefault()).format(Date())
// Obtenemos el directorio de archivos externos, privado de la app que se borra cuando desinstalas la app, pasamos null para obtener la raíz
    val storageDir = context.getExternalFilesDir(null)
// Creamos un archivo temporal con nombre único, que podemos borrar si no lo queremos,
//pero no se borra solo
    val imageFile = File.createTempFile(
        "JPEG_${timeStamp}_", // Prefijo del nombre
        ".jpg", // Extensión
        storageDir // Dónde se guarda
    )
// Convertimos el archivo en una URI segura usando FileProvider, no podemos pasar directamente la ruta por seguridad, FileProvider da acceso temporal y seguro al archivo
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider", //id único del manifest
        imageFile
    )
}
