package com.example.carparkingsystem.data

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.carparkingsystem.models.CarModel
import com.example.carparkingsystem.navigation.ROUTE_DASHBOARD
import com.example.carparkingsystem.navigation.ROUTE_VIEWCAR
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.io.InputStream

class CarViewModel : ViewModel() {
    val cloudinaryUrl = "https://api.cloudinary.com/v1_1/dyep9p4fc/image/upload"
    val uploadPreset = "algreat_images"

    private val _cars = mutableStateListOf<CarModel>()
    val cars: List<CarModel> = _cars

    fun uploadCar(
        imageUri: Uri?,
        carOwnerName: String,
        plateNumber: String,
        vehicleModel: String,
        phoneNumber: String,
        carColor: String,
        parkingDateTime: String,
        context: Context,
        navController: NavController
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
                val ref = FirebaseDatabase.getInstance().getReference("Cars").push()
                val carData = mapOf(
                    "id" to ref.key,
                    "carOwnerName" to carOwnerName,
                    "plateNumber" to plateNumber,
                    "vehicleModel" to vehicleModel,
                    "phoneNumber" to phoneNumber,
                    "carColor" to carColor,
                    "parkingDateTime" to parkingDateTime,
                    "imageUrl" to imageUrl
                )
                ref.setValue(carData).await()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Car saved successfully", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_DASHBOARD)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun uploadToCloudinary(context: Context, uri: Uri): String {
        val contentResolver = context.contentResolver
        val inputStream: InputStream? = contentResolver.openInputStream(uri)
        val fileBytes = inputStream?.readBytes() ?: throw Exception("Image read failed")
        val requestBody = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart(
                "file", "image.jpg",
                RequestBody.create("image/*".toMediaTypeOrNull(), fileBytes)
            )
            .addFormDataPart("upload_preset", uploadPreset).build()
        val request = Request.Builder().url(cloudinaryUrl).post(requestBody).build()
        val response = OkHttpClient().newCall(request).execute()
        if (!response.isSuccessful) throw Exception("Upload failed")
        val responseBody = response.body?.string()
        val secureUrl = Regex("\"secure_url\":\"(.*?)\"")
            .find(responseBody ?: "")?.groupValues?.get(1)
        return secureUrl ?: throw Exception("Failed to get image URL")
    }

    fun fetchCars(context: Context) {
        val ref = FirebaseDatabase.getInstance().getReference("Cars")
        ref.get().addOnSuccessListener { snapshot ->
            _cars.clear()
            for (child in snapshot.children) {
                val car = child.getValue(CarModel::class.java)
                car?.let {
                    it.id = child.key
                    _cars.add(it)
                }
            }
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to load cars", Toast.LENGTH_LONG).show()
        }
    }

    fun updateCar(
        carId: String,
        imageUri: Uri?,
        carOwnerName: String,
        plateNumber: String,
        vehicleModel: String,
        phoneNumber: String,
        carColor: String,
        parkingDateTime: String,
        context: Context,
        navController: NavController
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val imageUrl = imageUri?.let { uploadToCloudinary(context, it) }
                val ref = FirebaseDatabase.getInstance().getReference("Cars/$carId") // ✅ only one ref
                val updatedCar = mapOf(
                    "carOwnerName" to carOwnerName,
                    "plateNumber" to plateNumber,
                    "vehicleModel" to vehicleModel,
                    "phoneNumber" to phoneNumber,
                    "carColor" to carColor,
                    "parkingDateTime" to parkingDateTime,
                    "imageUrl" to imageUrl
                )
                ref.updateChildren(updatedCar).await() // ✅ correctly calls updateChildren
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Car updated successfully", Toast.LENGTH_LONG).show()
                    navController.navigate(ROUTE_VIEWCAR) // ✅ goes back to car list
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Car Update Failed", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun deleteCar(id: String, context: Context) {
        val ref = FirebaseDatabase.getInstance().getReference("Cars/$id")
        ref.removeValue().addOnSuccessListener {
            Toast.makeText(context, "Car deleted successfully", Toast.LENGTH_LONG).show()
        }.addOnFailureListener {
            Toast.makeText(context, "Failed to delete car", Toast.LENGTH_LONG).show()
        }
    }

}