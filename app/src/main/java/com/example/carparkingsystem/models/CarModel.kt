package com.example.carparkingsystem.models

data class CarModel(
    var id: String? = null,
    var imageUrl: String? = null,
    var carOwnerName: String? = null,
    var plateNumber: String? = null,
    var vehicleModel: String? = null,
    var phoneNumber: String? = null,
    var carColor: String? = null,
    var parkingDateTime: String? = null
)
