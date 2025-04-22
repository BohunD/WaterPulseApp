package com.waterpulse.app.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.waterpulse.app.domain.models.AppSettings
import com.waterpulse.app.domain.models.User
import com.waterpulse.app.domain.models.Record
import com.waterpulse.app.domain.models.toMap
import com.waterpulse.app.domain.repository.FirebaseDatabaseRepository
import kotlinx.coroutines.tasks.await

class FirebaseDatabaseRepositoryImpl : FirebaseDatabaseRepository {
    private val database = FirebaseDatabase.getInstance().reference
    private val auth = FirebaseAuth.getInstance()

    companion object{
        private const val USERS = "users"
        private const val INFO = "info"
        private const val RECORDS = "records"
    }

    override suspend fun saveUserInfo(userInfo: User) {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val userRef = database.child(USERS).child(uid)

                userRef.child(INFO).setValue(userInfo.copy(id = uid)).await()
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to save user info: ${e.message}")
        }
    }

    override suspend fun updateUser(user: User) {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                if (uid == user.id) {
                    val userRef = database.child(USERS).child(uid).child(INFO)
                    Log.d("FIREBASE_UPDATE_USER", user.toString())
                    userRef.setValue(user).await()
                } else {
                    throw Exception("Provided user ID does not match the current user ID")
                }
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to update user: ${e.message}")
        }
    }



    override suspend fun saveRecord(record: Record) {
        Log.d("FIREBASE_SAVE_RECORD", "")
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val recordsRef = database.child(USERS).child(uid).child(RECORDS)

                val recordId = recordsRef.push().key
                if (recordId != null) {
                    recordsRef.child(recordId).setValue(record).await()
                } else {
                    throw Exception("Failed to generate record ID")
                }
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to save record: ${e.message}")
        }
    }

    override suspend fun getUserInfo(): User? {
        return try {
            val userSnapshot = database.child(USERS).child(auth.uid.toString()).child(INFO).get().await()
            userSnapshot.getValue(User::class.java)
        } catch (e: Exception) {
            throw Exception("Failed to retrieve user info: ${e.message}")
        }
    }

    override suspend fun getRecords(): List<Record> {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val recordsRef = database.child(USERS).child(uid).child(RECORDS)

                val recordsSnapshot = recordsRef.get().await()
                return recordsSnapshot.children.mapNotNull { it.getValue(Record::class.java) }
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to retrieve records: ${e.message}")
        }
    }

    override suspend fun deleteLastRecord() {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val recordsRef = database.child(USERS).child(uid).child(RECORDS)

                val recordsSnapshot = recordsRef.get().await()
                val lastRecordKey = recordsSnapshot.children.lastOrNull()?.key

                if (lastRecordKey != null) {
                    recordsRef.child(lastRecordKey).removeValue().await()
                } else {
                    throw Exception("No records found to delete")
                }
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete the last record: ${e.message}")
        }
    }



    override suspend fun deleteRecord(record: Record) {
        Log.d("FIREBASE_DELETE_RECORD", "Attempting to delete record: $record")
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val recordsRef = database.child(USERS).child(uid).child(RECORDS)

                val recordsSnapshot = recordsRef.get().await()
                val recordToDelete = recordsSnapshot.children.firstOrNull { snapshot ->
                    val fetchedRecord = snapshot.getValue(Record::class.java)
                    fetchedRecord != null && fetchedRecord.id == record.id
                }

                if (recordToDelete != null) {
                    val recordKey = recordToDelete.key
                    recordsRef.child(recordKey!!).removeValue().await()
                    Log.d("FIREBASE_DELETE_RECORD", "Record deleted successfully")
                } else {
                    throw Exception("Record not found in the database")
                }
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete record: $record \n${e.message}")
        }
    }

    override suspend fun deleteAllRecords() {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val recordsRef = database.child(USERS).child(uid).child(RECORDS)

                recordsRef.removeValue().await()
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete all records: ${e.message}")
        }
    }

    override suspend fun deleteAllUserData() {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val userRef = database.child(USERS).child(uid)

                userRef.removeValue().await()
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to delete user data: ${e.message}")
        }
    }


    override suspend fun getAppSettings(): AppSettings? {
        return try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val appSettingsRef = database.child(USERS).child(uid).child("appSettings")
                val settingsSnapshot = appSettingsRef.get().await()
                settingsSnapshot.getValue(AppSettings::class.java)
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to retrieve app settings: ${e.message}")
        }
    }

    override suspend fun saveAppSettings(appSettings: AppSettings) {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val appSettingsRef = database.child(USERS).child(uid).child("appSettings")
                appSettingsRef.setValue(appSettings).await()
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to save app settings: ${e.message}")
        }
    }

    override suspend fun updateAppSettings(appSettings: AppSettings) {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                val uid = currentUser.uid
                val appSettingsRef = database.child(USERS).child(uid).child("appSettings")
                appSettingsRef.updateChildren(appSettings.toMap()).await()
            } else {
                throw Exception("User is not authenticated")
            }
        } catch (e: Exception) {
            throw Exception("Failed to update app settings: ${e.message}")
        }
    }



    override fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }


}
