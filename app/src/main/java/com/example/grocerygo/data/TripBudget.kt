package com.example.grocerygo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trip_budget")
data class TripBudget(val cents: Long, @PrimaryKey val id: Int = 1)
