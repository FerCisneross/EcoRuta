package com.example.ecoruta.core.di

import android.content.Context
import com.example.ecoruta.core.data.EstacionRepository
import com.example.ecoruta.core.data.ReporteRepository
import com.example.ecoruta.core.data.RutaRepository
import com.example.ecoruta.core.database.EcoRutaDatabase
import com.example.ecoruta.core.datastore.UserPreferencesRepository
import com.example.ecoruta.feature.auth.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: EcoRutaDatabase by lazy {
        EcoRutaDatabase.getInstance(appContext)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val firebaseAuth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    val firebaseFirestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance()
    }

    val firebaseStorage: FirebaseStorage by lazy {
        FirebaseStorage.getInstance()
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(
            firebaseAuth = firebaseAuth,
            prefsRepo = userPreferencesRepository
        )
    }

    val estacionRepository: EstacionRepository by lazy {
        EstacionRepository(
            estacionDao = database.estacionDao(),
            firestore = firebaseFirestore
        )
    }

    val rutaRepository: RutaRepository by lazy {
        RutaRepository(
            rutaDao = database.rutaDao(),
            firestore = firebaseFirestore
        )
    }

    val reporteRepository: ReporteRepository by lazy {
        ReporteRepository(
            reporteDao = database.reporteDao(),
            estacionDao = database.estacionDao(),
            prefsRepo = userPreferencesRepository,
            firestore = firebaseFirestore,
            storage = firebaseStorage
        )
    }
}
